package org.printscript.analyzer;

import java.util.List;
import java.util.function.Predicate;
import org.printscript.source.SourceSpan;

/**
 * The analyzer's carrier for expressions, computed bottom-up like the paper's internal visitors
 * (Oliveira &amp; Cook, §5.1): whether the expression is a plain identifier or literal, where it
 * is, and every call inside it in source order.
 */
public record Shape(boolean simple, SourceSpan span, List<Call> calls) {

  /**
   * A call found in an expression: its name for messages, the shapes of its arguments, and whether
   * the config restricts its argument to an identifier or literal. The builtin's own algebra method
   * decides that, so the analyzer never looks at names.
   */
  public record Call(String callee, List<Shape> arguments, Predicate<AnalyzerConfig> restricted) {}
}
