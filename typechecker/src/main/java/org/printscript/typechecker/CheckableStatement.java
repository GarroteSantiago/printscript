package org.printscript.typechecker;

/**
 * The checker's carrier for statements: given the scope before the statement, it returns the scope
 * after it and the statement's elaboration into the core language, or throws a SEMANTIC {@code
 * DiagnosticException}.
 *
 * @param <Y> the core-language statement it elaborates to
 */
@FunctionalInterface
public interface CheckableStatement<Y> {
  Elaborated<Y> check(Scope scope);

  /** The scope after a statement and its core-language form. */
  record Elaborated<Y>(Scope scope, Y core) {}
}
