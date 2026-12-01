package org.printscript.toolchain;

import java.io.IOException;
import java.io.Reader;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import org.printscript.analyzer.Analysis;
import org.printscript.analyzer.Analyzer10;
import org.printscript.analyzer.Analyzer11;
import org.printscript.analyzer.AnalyzerConfig;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.DiagnosticException;
import org.printscript.diagnostics.Severity;
import org.printscript.formatter.FormatToken;
import org.printscript.formatter.FormatTokens10;
import org.printscript.formatter.FormatTokens11;
import org.printscript.formatter.FormatterConfigProvider;
import org.printscript.formatter.PrintScriptFormatter;
import org.printscript.interpreter.Environment;
import org.printscript.interpreter.EnvironmentPort;
import org.printscript.interpreter.Eval10;
import org.printscript.interpreter.Eval11;
import org.printscript.interpreter.Executor;
import org.printscript.interpreter.InputPort;
import org.printscript.interpreter.Interpreter;
import org.printscript.interpreter.OutputPort;
import org.printscript.interpreter.RuntimeEnvironment;
import org.printscript.interpreter.RuntimeValue;
import org.printscript.lexer.Lexer;
import org.printscript.parser.Parser10;
import org.printscript.parser.Parser11;
import org.printscript.syntax.Combine10;
import org.printscript.syntax.Combine11;
import org.printscript.syntax.Pair;
import org.printscript.syntax.StatementStream;
import org.printscript.tokens.TokenStream;
import org.printscript.typechecker.CheckableStatement;
import org.printscript.typechecker.CheckableStatement.Elaborated;
import org.printscript.typechecker.CheckedStatements;
import org.printscript.typechecker.Checker10;
import org.printscript.typechecker.Checker11;
import org.printscript.typechecker.Scope;

/**
 * The use-case facade and composition root for PrintScript: {@link #execute}, {@link #format},
 * {@link #analyze} and {@link #validate}. Every method returns a {@link CommandResult} and never
 * lets a {@link DiagnosticException} escape.
 *
 * <p>Each stage is an object algebra or the producer of one (Oliveira &amp; Cook, ECOOP 2012), and
 * this is the one place that connects them. The language version picks which algebras: a 1.1
 * program is lexed into a {@code TokenAlg11}, parsed into a {@code StmtAlg11}, checked by a {@code
 * Checker11} that elaborates into a {@code CoreAlg11}, and run by {@code Eval11}. The types make a
 * mismatched pipeline (a 1.1 parser feeding a 1.0 checker) impossible to write.
 */
public final class PrintScript {
  private static final String READING_STATEMENTS = "Reading statements";

  /** One language version's pipelines, built from that version's algebras. */
  private interface Language {
    TokenStream<FormatToken> formatTokens(Reader source);

    StatementStream<Executor<RuntimeValue>> program(
        Reader source, OutputPort output, InputPort input, EnvironmentPort env);

    /** Statements to check and run one by one, for an interactive session. */
    StatementStream<CheckableStatement<Executor<RuntimeValue>>> interactive(
        Reader source, OutputPort output);

    /** Each statement checked and analyzed from one parse (paper §7.3, {@code Combine}). */
    StatementStream<Pair<CheckableStatement<Executor<RuntimeValue>>, Analysis>> analysis(
        Reader source);
  }

  private static final Language V1_0 =
      new Language() {
        @Override
        public TokenStream<FormatToken> formatTokens(Reader source) {
          return Lexer.v1_0(source, new FormatTokens10());
        }

        @Override
        public StatementStream<Executor<RuntimeValue>> program(
            Reader source, OutputPort output, InputPort input, EnvironmentPort env) {
          return new CheckedStatements<>(
              Parser10.v1_0(
                  alg -> Lexer.v1_0(source, alg), new Checker10<>(Eval10.standard(output))),
              Scope.empty());
        }

        @Override
        public StatementStream<CheckableStatement<Executor<RuntimeValue>>> interactive(
            Reader source, OutputPort output) {
          return Parser10.v1_0(
              alg -> Lexer.v1_0(source, alg), new Checker10<>(Eval10.standard(output)));
        }

        @Override
        public StatementStream<Pair<CheckableStatement<Executor<RuntimeValue>>, Analysis>> analysis(
            Reader source) {
          return Parser10.v1_0(
              alg -> Lexer.v1_0(source, alg),
              new Combine10<>(new Checker10<>(Eval10.standard(text -> {})), new Analyzer10()));
        }
      };

  private static final Language V1_1 =
      new Language() {
        @Override
        public TokenStream<FormatToken> formatTokens(Reader source) {
          return Lexer.v1_1(source, new FormatTokens11());
        }

        @Override
        public StatementStream<Executor<RuntimeValue>> program(
            Reader source, OutputPort output, InputPort input, EnvironmentPort env) {
          return new CheckedStatements<>(
              Parser11.v1_1(
                  alg -> Lexer.v1_1(source, alg),
                  new Checker11<>(Eval11.standard(output, input, env))),
              Scope.empty());
        }

        @Override
        public StatementStream<CheckableStatement<Executor<RuntimeValue>>> interactive(
            Reader source, OutputPort output) {
          return Parser11.v1_1(
              alg -> Lexer.v1_1(source, alg), new Checker11<>(Eval11.standard(output)));
        }

        @Override
        public StatementStream<Pair<CheckableStatement<Executor<RuntimeValue>>, Analysis>> analysis(
            Reader source) {
          return Parser11.v1_1(
              alg -> Lexer.v1_1(source, alg),
              new Combine11<>(new Checker11<>(Eval11.standard(text -> {})), new Analyzer11()));
        }
      };

  private static Language languageFor(LanguageVersion version) {
    return version.accept(
        new LanguageVersionVisitor<>() {
          @Override
          public Language visitV1_0() {
            return V1_0;
          }

          @Override
          public Language visitV1_1() {
            return V1_1;
          }
        });
  }

  /**
   * A session that checks and runs a program typed in piece by piece, keeping its state between
   * submissions. {@code readInput} and {@code readEnv} are not available in it.
   */
  public InteractiveSession interactive(LanguageVersion version, Consumer<String> output) {
    Language language = languageFor(version);
    return new InteractiveSession(
        source -> language.interactive(new java.io.StringReader(source), output::accept));
  }

  public CommandResult<RuntimeEnvironment> execute(
      Reader source,
      LanguageVersion version,
      Consumer<String> output,
      InputSource input,
      EnvironmentSource env,
      ProgressReporter progress) {
    try {
      progress.report(READING_STATEMENTS);
      StatementStream<Executor<RuntimeValue>> program =
          languageFor(version).program(source, output::accept, input::readLine, env::get);
      progress.report("Executing statements");
      return CommandResult.success(
          RuntimeEnvironment.of(Interpreter.executeAll(program, Environment.empty())));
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
    try {
      progress.report("Formatting source");
      new PrintScriptFormatter()
          .formatAll(languageFor(version).formatTokens(source), config, output);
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
    AtomicInteger diagnosticCount = new AtomicInteger();
    AtomicInteger errorCount = new AtomicInteger();
    Consumer<Diagnostic> counted =
        diagnostic -> {
          diagnosticSink.accept(diagnostic);
          diagnosticCount.incrementAndGet();
          if (diagnostic.severity() == Severity.ERROR) {
            errorCount.incrementAndGet();
          }
        };
    try {
      progress.report(READING_STATEMENTS);
      StatementStream<Pair<CheckableStatement<Executor<RuntimeValue>>, Analysis>> statements =
          languageFor(version).analysis(source);
      progress.report("Analyzing statements");
      Scope scope = Scope.empty();
      while (statements.hasNext()) {
        Pair<CheckableStatement<Executor<RuntimeValue>>, Analysis> statement = statements.next();
        Elaborated<Executor<RuntimeValue>> checked = statement.first().check(scope);
        scope = checked.scope();
        statement.second().report(config, counted);
      }
      return CommandResult.success(new AnalysisResult(diagnosticCount.get(), errorCount.get()));
    } catch (DiagnosticException exception) {
      return CommandResult.failure(exception.diagnostics());
    }
  }

  public CommandResult<Void> validate(
      Reader source, LanguageVersion version, ProgressReporter progress) {
    try {
      progress.report(READING_STATEMENTS);
      StatementStream<Executor<RuntimeValue>> program =
          languageFor(version)
              .program(source, text -> {}, prompt -> "", name -> java.util.Optional.empty());
      while (program.hasNext()) {
        program.next();
      }
      return CommandResult.success(null);
    } catch (DiagnosticException exception) {
      return CommandResult.failure(exception.diagnostics());
    }
  }
}
