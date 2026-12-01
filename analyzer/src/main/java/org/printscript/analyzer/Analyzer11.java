package org.printscript.analyzer;

import java.util.List;
import java.util.Optional;
import org.printscript.source.SourceSpan;
import org.printscript.syntax.Name;
import org.printscript.syntax.StmtAlg11;

/** Static analysis for PrintScript 1.1, extending the 1.0 analyzer (paper §5.2). */
public class Analyzer11 extends Analyzer10 implements StmtAlg11<Void, Shape, Analysis> {
  @Override
  public Void booleanType(SourceSpan span) {
    return null;
  }

  @Override
  public Shape booleanLiteral(boolean value, SourceSpan span) {
    return simple(span);
  }

  @Override
  public Shape readInput(List<Shape> arguments, SourceSpan span) {
    return call(
        new Shape.Call("readInput", arguments, AnalyzerConfig::restrictReadInputToSimpleArguments),
        span);
  }

  @Override
  public Shape readEnv(List<Shape> arguments, SourceSpan span) {
    return call(new Shape.Call("readEnv", arguments, config -> false), span);
  }

  @Override
  public Analysis constDeclaration(
      Name name, Void type, Optional<Shape> initializer, SourceSpan span) {
    return declaration(name, initializer);
  }

  @Override
  public Analysis ifElse(
      Shape condition,
      List<Analysis> thenBranch,
      Optional<List<Analysis>> elseBranch,
      SourceSpan span) {
    return (config, findings) -> {
      reportCalls(condition, config, findings);
      thenBranch.forEach(statement -> statement.report(config, findings));
      elseBranch.ifPresent(
          statements -> statements.forEach(statement -> statement.report(config, findings)));
    };
  }
}
