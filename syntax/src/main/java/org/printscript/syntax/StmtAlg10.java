package org.printscript.syntax;

import java.util.Optional;
import org.printscript.source.SourceSpan;

/**
 * The whole PrintScript 1.0 language as a multi-sorted object algebra interface (paper §6.1, Fig.
 * 8): type annotations {@code T}, expressions {@code E} and statements {@code S}. The parser is the
 * producer and every operation (type checking, analysis, …) is an algebra implementing this.
 *
 * <p>The sorts keep the grammar's restrictions in the types: a statement can't be passed where an
 * expression is expected, which the paper calls out as a benefit of multi-sorted algebras.
 */
public interface StmtAlg10<T, E, S> extends TypeAlg10<T>, ExprAlg10<E> {
  S letDeclaration(Name name, T type, Optional<E> initializer, SourceSpan span);

  S assignment(Name name, E value, SourceSpan span);

  S expressionStatement(E expression, SourceSpan span);
}
