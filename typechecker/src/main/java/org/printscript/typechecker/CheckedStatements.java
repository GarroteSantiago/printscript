package org.printscript.typechecker;

import org.printscript.syntax.StatementStream;
import org.printscript.typechecker.CheckableStatement.Elaborated;

/**
 * Checks a stream of parsed statements one at a time, threading the scope from each statement to
 * the next, and hands out their core-language form. The first statement that fails to check throws,
 * so nothing after it is even parsed.
 */
public final class CheckedStatements<Y> implements StatementStream<Y> {
  private final StatementStream<CheckableStatement<Y>> statements;
  private Scope scope;

  public CheckedStatements(StatementStream<CheckableStatement<Y>> statements, Scope initial) {
    this.statements = statements;
    this.scope = initial;
  }

  @Override
  public boolean hasNext() {
    return statements.hasNext();
  }

  @Override
  public Y next() {
    Elaborated<Y> result = statements.next().check(scope);
    scope = result.scope();
    return result.core();
  }

  /** Checks every remaining statement, for {@code validate}. */
  public void drain() {
    while (hasNext()) {
      next();
    }
  }
}
