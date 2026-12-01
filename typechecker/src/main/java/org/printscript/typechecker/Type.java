package org.printscript.typechecker;

import org.printscript.core.ValueTypeAlg11;

/**
 * The checker's representation of a type. Types are stored (a variable keeps its type) and compared
 * (is the initializer's type the declared one?), so the checker needs one concrete representation,
 * as the paper's evaluator needs a concrete {@code Value} (Oliveira &amp; Cook, ECOOP 2012, §6.2
 * and §7.4). It is built only by {@link Types}, which implements the syntax's type algebra, and it
 * can rebuild itself in any {@link ValueTypeAlg11}, which is how the checker hands a type to the
 * core language.
 */
public abstract class Type {
  private final String name;

  Type(String name) {
    this.name = name;
  }

  /** This type in another type algebra, for example the interpreter's value readers. */
  abstract <K> K in(ValueTypeAlg11<K> alg);

  /** The name used in diagnostics: number, string, boolean or unit. */
  @Override
  public String toString() {
    return name;
  }
}
