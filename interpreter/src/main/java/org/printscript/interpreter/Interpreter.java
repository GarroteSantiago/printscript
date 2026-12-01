package org.printscript.interpreter;

import org.printscript.syntax.StatementStream;

/** Runs a stream of core-language statements, one at a time, threading the environment. */
public final class Interpreter {
  private Interpreter() {}

  public static RuntimeEnvironment executeAll(
      StatementStream<Executor> statements, RuntimeEnvironment initial) {
    RuntimeEnvironment environment = initial;
    while (statements.hasNext()) {
      environment = statements.next().run(environment);
    }
    return environment;
  }
}
