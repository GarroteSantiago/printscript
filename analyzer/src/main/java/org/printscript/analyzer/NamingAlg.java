package org.printscript.analyzer;

/**
 * The identifier naming styles as an object algebra interface. The config reader is the producer
 * (it reads {@code identifier_format} and calls one method), and a new style is a new method every
 * algebra must handle.
 */
public interface NamingAlg<N> {
  N camelCase();

  N snakeCase();
}
