package org.printscript.interpreter;

import java.math.BigDecimal;

/** The run-time values of PrintScript 1.0 as an object algebra interface (paper §7.4). */
public interface ValueAlg10<V> {
  V number(BigDecimal value);

  V string(String value);

  V unit();
}
