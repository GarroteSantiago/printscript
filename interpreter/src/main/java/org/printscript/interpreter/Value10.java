package org.printscript.interpreter;

import java.math.BigDecimal;

/**
 * What evaluating PrintScript 1.0 needs to ask of a value, like the paper's {@code IntValue}
 * (Oliveira &amp; Cook, ECOOP 2012, §7.4). The evaluator is generic in its value type and bounded
 * by this view, so it never names a concrete value class. The type checker only lets the core ask a
 * value for a number where it proved there is one.
 */
public interface Value10 {
  /** The text {@code println} prints and {@code +} joins. */
  String show();

  BigDecimal number();
}
