package org.printscript.syntax;

/**
 * Pull-based port for statements built by any statement algebra: the parser implements it and hands
 * out one {@code S} per {@link #next()}, so no stage ever holds the whole program.
 */
public interface StatementStream<S> {
  boolean hasNext();

  S next();
}
