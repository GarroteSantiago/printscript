package org.printscript.interpreter;

/** The interpreter's carrier for statements: runs in an environment and returns the next one. */
@FunctionalInterface
public interface Executor {
  RuntimeEnvironment run(RuntimeEnvironment environment);
}
