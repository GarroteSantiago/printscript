package org.printscript.interpreter;

/** The interpreter's carrier for expressions: evaluates in an environment. */
@FunctionalInterface
public interface Evaluator {
  RuntimeValue evaluate(RuntimeEnvironment environment);
}
