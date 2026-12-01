package org.printscript.interpreter;

/**
 * PrintScript 1.1 also asks values for booleans. A new kind of value extends the view instead of
 * editing the 1.0 one, and the 1.1 evaluator refines its bound to it (paper §7.4).
 */
public interface Value11 extends Value10 {
  boolean bool();
}
