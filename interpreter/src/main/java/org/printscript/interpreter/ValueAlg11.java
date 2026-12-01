package org.printscript.interpreter;

/** PrintScript 1.1 adds boolean values. */
public interface ValueAlg11<V> extends ValueAlg10<V> {
  V bool(boolean value);
}
