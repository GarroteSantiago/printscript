package org.printscript.interpreter;

import java.math.BigDecimal;

/**
 * The concrete value representation PrintScript ships, built only by {@link RuntimeValues}. Each
 * kind answers for its own type; asking a string for a number is a type-checker bug, which the
 * paper's single value interface (§7.4) leaves unreachable in the same way.
 */
public interface RuntimeValue extends Value11 {
  @Override
  default BigDecimal number() {
    throw new IllegalStateException("not a number: " + show());
  }

  @Override
  default boolean bool() {
    throw new IllegalStateException("not a boolean: " + show());
  }
}
