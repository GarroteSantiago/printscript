package org.printscript.interpreter;

import java.math.BigDecimal;

/**
 * A run-time value. Values are stored in the environment, so the interpreter needs one concrete
 * representation; it is built only through a {@link ValueAlg10} factory, never with constructors,
 * which is how the paper makes values extensible (Oliveira &amp; Cook, ECOOP 2012, §7.4).
 *
 * <p>Like the paper's {@code IntValue.getInt()}, the accessors assume the caller knows the type.
 * Here that knowledge comes from the type checker: the core language only asks a value for a number
 * where the checker proved it is one, so the default accessors are unreachable.
 */
public interface RuntimeValue {
  /** The text {@code println} prints and {@code +} joins. */
  String show();

  default BigDecimal number() {
    throw new IllegalStateException("not a number: " + show());
  }

  default boolean bool() {
    throw new IllegalStateException("not a boolean: " + show());
  }
}
