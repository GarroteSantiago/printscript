package org.printscript.interpreter;

import org.printscript.syntax.StatementStream;

/** Runs a stream of core-language statements, one at a time, threading the environment. */
public final class Interpreter {
  private Interpreter() {}

  /** Runs every statement in order, starting from {@code initial}, and returns the last state. */
  public static <V> Environment<V> executeAll(
      StatementStream<Executor<V>> statements, Environment<V> initial) {
    Environment<V> environment = initial;
    while (statements.hasNext()) {
      environment = statements.next().run(environment);
    }
    return environment;
  }
}
