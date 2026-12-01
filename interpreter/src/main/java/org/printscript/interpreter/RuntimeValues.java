package org.printscript.interpreter;

import java.math.BigDecimal;

/** The value factory: builds each kind of {@link RuntimeValue}. */
public final class RuntimeValues implements ValueAlg11<RuntimeValue> {
  private static final RuntimeValue UNIT = () -> "";
  private static final RuntimeValue TRUE = bool("true", true);
  private static final RuntimeValue FALSE = bool("false", false);

  @Override
  public RuntimeValue number(BigDecimal value) {
    return new RuntimeValue() {
      @Override
      public String show() {
        return value.stripTrailingZeros().toPlainString();
      }

      @Override
      public BigDecimal number() {
        return value;
      }
    };
  }

  @Override
  public RuntimeValue string(String value) {
    return () -> value;
  }

  @Override
  public RuntimeValue unit() {
    return UNIT;
  }

  @Override
  public RuntimeValue bool(boolean value) {
    return value ? TRUE : FALSE;
  }

  private static RuntimeValue bool(String text, boolean value) {
    return new RuntimeValue() {
      @Override
      public String show() {
        return text;
      }

      @Override
      public boolean bool() {
        return value;
      }
    };
  }
}
