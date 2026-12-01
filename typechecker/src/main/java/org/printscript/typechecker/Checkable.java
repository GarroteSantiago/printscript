package org.printscript.typechecker;

import java.util.Optional;
import org.printscript.source.SourceSpan;

/**
 * The checker's carrier for expressions. Checking is not bottom-up (a variable's type comes from
 * the scope, and {@code readInput} takes its type from the context it is used in), so instead of a
 * result the carrier is an object that checks when given that context. This is the factory-oriented
 * style the paper recommends for such operations (Oliveira &amp; Cook, §5.1).
 *
 * @param <X> the core-language expression it elaborates to
 */
public interface Checkable<X> {
  /**
   * Checks the expression and elaborates it, or throws a SEMANTIC {@code DiagnosticException}.
   *
   * @param expected the type the context requires, if any
   */
  Typed<X> check(Scope scope, Optional<Type> expected);

  /** Where the expression is, for diagnostics that point at it. */
  SourceSpan span();

  /** An expression's type together with its elaboration into the core language. */
  record Typed<X>(Type type, X core) {}
}
