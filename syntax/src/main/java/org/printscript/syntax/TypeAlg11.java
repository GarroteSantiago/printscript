package org.printscript.syntax;

import org.printscript.source.SourceSpan;

/** PrintScript 1.1 adds the {@code boolean} type annotation. */
public interface TypeAlg11<T> extends TypeAlg10<T> {
  T booleanType(SourceSpan span);
}
