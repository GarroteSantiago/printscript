package org.printscript.toolchain;

import java.io.IOException;
import java.io.Reader;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import org.printscript.analyzer.AnalyzerConfig;
import org.printscript.analyzer.NamingStyleRules;
import org.printscript.analyzer.StaticAnalyzer;
import org.printscript.ast.LegacyAst;
import org.printscript.ast.StatementSource;
import org.printscript.ast.nodes.statements.StatementSyntax;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.DiagnosticException;
import org.printscript.diagnostics.Severity;
import org.printscript.formatter.FormatToken;
import org.printscript.formatter.FormatTokens10;
import org.printscript.formatter.FormatTokens11;
import org.printscript.formatter.FormatterConfigProvider;
import org.printscript.formatter.PrintScriptFormatter;
import org.printscript.interpreter.ArithmeticOperators;
import org.printscript.interpreter.Interpreter;
import org.printscript.interpreter.RuntimeEnvironment;
import org.printscript.lexer.Lexer;
import org.printscript.parser.Parser10;
import org.printscript.parser.Parser11;
import org.printscript.syntax.StatementStream;
import org.printscript.tokens.TokenStream;
import org.printscript.typechecker.SemanticContext;
import org.printscript.typechecker.ValidatingStatementSource;

/**
 * The use-case facade and composition root for PrintScript: {@link #execute}, {@link #format},
 * {@link #analyze}, and {@link #validate} are the only operations any interaction layer (currently
 * the {@code cli} module) needs. Every method returns a {@link CommandResult} and never lets a
 * {@link DiagnosticException} escape — whichever stage throws it (syntax, semantic, or runtime),
 * it's caught here and converted to a failed {@code CommandResult} carrying its {@link
 * Diagnostic}s.
 *
 * <p>This is the one place (besides {@code testkit}, for tests) allowed to construct a concrete
 * {@code lexer.Lexer}, wire it into a {@code parser.StatementSyntaxReader}, and wrap that into a
 * {@link ValidatingStatementSource} — every stage downstream of that depends only on the {@code
 * TokenSource}/{@code StatementSource}/{@code typetable.ValidatedStatementSource} ports, and
 * consumes/folds the resulting stream itself ({@code Interpreter#executeAll}, {@code
 * StaticAnalyzer#analyzeAll}) rather than being driven statement-by-statement from here. {@code
 * format} skips the parser entirely: {@code PrintScriptFormatter#formatAll} consumes the {@code
 * Lexer}'s token stream directly, since formatting rewrites trivia and never validates. {@link
 * #pipelineFor} is where every per-version strategy this class itself constructs ({@link
 * KeywordTable}, {@link ArithmeticOperators}, {@link NamingStyleRules}, {@code SpacingRules}) gets
 * selected for a requested {@link LanguageVersion}; {@code typetable.BuiltinRegistry}/{@code
 * types.TypeAnnotationTable} selection lives behind {@link SemanticContext#forVersion} instead,
 * since this class never otherwise touches that vocabulary.
 */
public final class PrintScript {
  private static final String READING_STATEMENTS = "Reading statements";

  private record LanguagePipeline(
      Function<Reader, StatementStream<StatementSyntax>> statements,
      Function<Reader, TokenStream<FormatToken>> formatTokens,
      boolean v11,
      ArithmeticOperators operators,
      StaticAnalyzer staticAnalyzer) {}

  private static StatementSource legacy(StatementStream<StatementSyntax> statements) {
    return new StatementSource() {
      @Override
      public boolean hasNext() {
        return statements.hasNext();
      }

      @Override
      public StatementSyntax next() {
        return statements.next();
      }
    };
  }

  private LanguagePipeline pipelineFor(LanguageVersion version) {
    return version.accept(
        new LanguageVersionVisitor<>() {
          @Override
          public LanguagePipeline visitV1_0() {
            return new LanguagePipeline(
                source -> Parser10.v1_0(alg -> Lexer.v1_0(source, alg), new LegacyAst()),
                source -> Lexer.v1_0(source, new FormatTokens10()),
                false,
                ArithmeticOperators.v1(),
                new StaticAnalyzer(NamingStyleRules.v1()));
          }

          @Override
          public LanguagePipeline visitV1_1() {
            return new LanguagePipeline(
                source -> Parser11.v1_1(alg -> Lexer.v1_1(source, alg), new LegacyAst()),
                source -> Lexer.v1_1(source, new FormatTokens11()),
                true,
                ArithmeticOperators.v1(),
                new StaticAnalyzer(NamingStyleRules.v1()));
          }
        });
  }

  public CommandResult<RuntimeEnvironment> execute(
      Reader source,
      LanguageVersion version,
      Consumer<String> output,
      InputSource input,
      EnvironmentSource env,
      ProgressReporter progress) {
    LanguagePipeline pipeline = pipelineFor(version);
    Interpreter interpreter =
        new Interpreter(output::accept, pipeline.operators(), input::readLine, env::get);
    return execute(source, pipeline, interpreter, progress);
  }

  private CommandResult<RuntimeEnvironment> execute(
      Reader source,
      LanguagePipeline pipeline,
      Interpreter interpreter,
      ProgressReporter progress) {
    try {
      progress.report(READING_STATEMENTS);
      var statements = legacy(pipeline.statements().apply(source));
      var validated =
          new ValidatingStatementSource(statements, SemanticContext.forVersion(pipeline.v11()));
      progress.report("Executing statements");
      return CommandResult.success(interpreter.executeAll(validated, RuntimeEnvironment.empty()));
    } catch (DiagnosticException exception) {
      return CommandResult.failure(exception.diagnostics());
    }
  }

  public CommandResult<Void> format(
      Reader source,
      LanguageVersion version,
      FormatterConfigProvider config,
      Appendable output,
      ProgressReporter progress)
      throws IOException {
    LanguagePipeline pipeline = pipelineFor(version);
    try {
      progress.report("Formatting source");
      new PrintScriptFormatter().formatAll(pipeline.formatTokens().apply(source), config, output);
      return CommandResult.success(null);
    } catch (DiagnosticException exception) {
      return CommandResult.failure(exception.diagnostics());
    }
  }

  public CommandResult<AnalysisResult> analyze(
      Reader source,
      LanguageVersion version,
      AnalyzerConfig config,
      Consumer<Diagnostic> diagnosticSink,
      ProgressReporter progress) {
    LanguagePipeline pipeline = pipelineFor(version);
    AtomicInteger diagnosticCount = new AtomicInteger();
    AtomicInteger errorCount = new AtomicInteger();
    try {
      progress.report(READING_STATEMENTS);
      var statements = legacy(pipeline.statements().apply(source));
      var validated =
          new ValidatingStatementSource(statements, SemanticContext.forVersion(pipeline.v11()));
      progress.report("Analyzing statements");
      pipeline
          .staticAnalyzer()
          .analyzeAll(
              validated,
              config,
              diagnostic -> {
                diagnosticSink.accept(diagnostic);
                diagnosticCount.incrementAndGet();
                if (diagnostic.severity() == Severity.ERROR) {
                  errorCount.incrementAndGet();
                }
              });
      return CommandResult.success(new AnalysisResult(diagnosticCount.get(), errorCount.get()));
    } catch (DiagnosticException exception) {
      return CommandResult.failure(exception.diagnostics());
    }
  }

  public CommandResult<Void> validate(
      Reader source, LanguageVersion version, ProgressReporter progress) {
    LanguagePipeline pipeline = pipelineFor(version);
    try {
      progress.report(READING_STATEMENTS);
      var statements = legacy(pipeline.statements().apply(source));
      var validated =
          new ValidatingStatementSource(statements, SemanticContext.forVersion(pipeline.v11()));
      validated.drain();
      return CommandResult.success(null);
    } catch (DiagnosticException exception) {
      return CommandResult.failure(exception.diagnostics());
    }
  }
}
