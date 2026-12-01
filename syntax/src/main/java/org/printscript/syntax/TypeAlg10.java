package org.printscript.syntax;

import org.printscript.source.SourceSpan;

/**
 * The type annotations of PrintScript 1.0 as an object algebra interface. A sort of its own in the
 * multi-sorted statement algebra (Oliveira &amp; Cook, ECOOP 2012, §6.1): the parser builds
 * annotations through it, and each operation decides what a type is for it.
 */
public interface TypeAlg10<T> {
  T numberType(SourceSpan span);

  T stringType(SourceSpan span);
}
