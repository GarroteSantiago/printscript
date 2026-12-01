package org.printscript.interpreter;

/** The interpreter's carrier for statements: runs in an environment and returns the next one. */
@FunctionalInterface
public interface Executor<V> {
  Environment<V> run(Environment<V> environment);
}
