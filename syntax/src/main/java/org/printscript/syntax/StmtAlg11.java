package org.printscript.syntax;

import java.util.List;
import java.util.Optional;
import org.printscript.source.SourceSpan;

/**
 * PrintScript 1.1 as an extension of the 1.0 algebra (paper §5.2): {@code const} declarations,
 * {@code if}/{@code else}, plus the boolean type and literals it inherits from {@link TypeAlg11}
 * and {@link ExprAlg11}. A 1.0 operation is not a {@code StmtAlg11}, so it can't be given a 1.1
 * program; a 1.1 operation can run 1.0 programs (paper §5.3).
 */
public interface StmtAlg11<T, E, S> extends StmtAlg10<T, E, S>, TypeAlg11<T>, ExprAlg11<E> {
  /** {@code const}; the grammar allows a missing initializer and the checker rejects it. */
  S constDeclaration(Name name, T type, Optional<E> initializer, SourceSpan span);

  S ifElse(E condition, List<S> thenBranch, Optional<List<S>> elseBranch, SourceSpan span);
}
