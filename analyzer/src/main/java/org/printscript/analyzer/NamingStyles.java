package org.printscript.analyzer;

/** The analyzer's naming algebra: each style is the pattern a name must match. */
public final class NamingStyles implements NamingAlg<NamingStyle> {
  private static final NamingStyle CAMEL_CASE = new NamingStyle("CAMEL_CASE", "[a-z][a-zA-Z0-9]*");
  private static final NamingStyle SNAKE_CASE =
      new NamingStyle("SNAKE_CASE", "[a-z][a-z0-9]*(?:_[a-z0-9]+)*");

  @Override
  public NamingStyle camelCase() {
    return CAMEL_CASE;
  }

  @Override
  public NamingStyle snakeCase() {
    return SNAKE_CASE;
  }
}
