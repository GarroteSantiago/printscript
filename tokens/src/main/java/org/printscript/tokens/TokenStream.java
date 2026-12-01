package org.printscript.tokens;

/**
 * Pull-based port for tokens of any representation: each {@link #next()} scans one more token and
 * returns whatever the algebra it was built with makes of it. After the end of input it keeps
 * returning the algebra's {@code eof} result.
 */
@FunctionalInterface
public interface TokenStream<T> {
  T next();
}
