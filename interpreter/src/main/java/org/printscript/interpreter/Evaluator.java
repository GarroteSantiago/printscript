package org.printscript.interpreter;

/** The interpreter's carrier for expressions: evaluates in an environment. */
@FunctionalInterface
public interface Evaluator<V> {
  V evaluate(Environment<V> environment);
}
