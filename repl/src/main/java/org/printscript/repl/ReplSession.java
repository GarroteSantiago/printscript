package org.printscript.repl;

import java.util.List;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.DiagnosticException;
import org.printscript.interpreter.Executor;
import org.printscript.interpreter.RuntimeEnvironment;
import org.printscript.typechecker.CheckableStatement;
import org.printscript.typechecker.CheckableStatement.Elaborated;
import org.printscript.typechecker.Scope;

/**
 * The state an interactive session keeps between statements: the checker's {@link Scope} and the
 * interpreter's {@link RuntimeEnvironment}. Both are immutable values, and a statement replaces
 * them only when it both checks and runs, so a failing statement leaves the session as it was.
 */
public final class ReplSession {
  private Scope scope = Scope.empty();
  private RuntimeEnvironment environment = RuntimeEnvironment.empty();

  /** Checks and runs one statement; returns its diagnostics, or nothing if it succeeded. */
  public List<Diagnostic> step(CheckableStatement<Executor> statement) {
    try {
      Elaborated<Executor> checked = statement.check(scope);
      environment = checked.core().run(environment);
      scope = checked.scope();
      return List.of();
    } catch (DiagnosticException failure) {
      return failure.diagnostics();
    }
  }
}
