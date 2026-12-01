package org.printscript.analyzer;

import java.util.List;
import org.printscript.source.SourceSpan;

/**
 * The analyzer's carrier for expressions, computed bottom-up like the paper's internal visitors
 * (Oliveira &amp; Cook, §5.1): whether the expression is a plain identifier or literal, where it
 * is, and every call inside it in source order.
 */
public record Shape(boolean simple, SourceSpan span, List<Call> calls) {

  /** A call found in an expression: who is called and the shape of its argument, if any. */
  public record Call(String callee, List<Shape> arguments) {}
}
