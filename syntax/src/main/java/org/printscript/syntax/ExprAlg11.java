package org.printscript.syntax;

import org.printscript.source.SourceSpan;

/** PrintScript 1.1 adds boolean literals. */
public interface ExprAlg11<E> extends ExprAlg10<E> {
  E booleanLiteral(boolean value, SourceSpan span);
}
