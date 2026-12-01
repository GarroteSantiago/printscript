package org.printscript.syntax;

import java.util.List;
import org.printscript.source.SourceSpan;

/**
 * The expressions of PrintScript 1.0 as an object algebra interface (paper §3): one factory method
 * per expression kind, generic in the carrier {@code E}. Literal kinds and binary operators are
 * expression kinds in their own right, so an operation decides per operator what {@code +} means
 * and a new operator is a new method every operation must implement.
 */
public interface ExprAlg10<E> {
  E numberLiteral(String digits, SourceSpan span);

  E stringLiteral(String value, SourceSpan span);

  E identifier(String name, SourceSpan span);

  E add(E left, E right, SourceSpan span);

  E subtract(E left, E right, SourceSpan span);

  E multiply(E left, E right, SourceSpan span);

  E divide(E left, E right, SourceSpan span);

  /** A call {@code callee(args)}; the grammar allows zero or one argument. */
  E call(String callee, List<E> arguments, SourceSpan span);
}
