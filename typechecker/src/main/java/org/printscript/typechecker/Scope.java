package org.printscript.typechecker;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The variables the checker knows at one point of the program, as an immutable value: declaring a
 * variable returns a new scope. A statement that fails to check never produces a scope, so the
 * previous one stays in place, which is what lets the REPL keep going after an error.
 */
public final class Scope {
  private static final Scope EMPTY = new Scope(Map.of());

  private final Map<String, Symbol> symbols;

  private Scope(Map<String, Symbol> symbols) {
    this.symbols = symbols;
  }

  public static Scope empty() {
    return EMPTY;
  }

  Optional<Symbol> find(String name) {
    return Optional.ofNullable(symbols.get(name));
  }

  Scope declare(String name, Symbol symbol) {
    Map<String, Symbol> next = new HashMap<>(symbols);
    next.put(name, symbol);
    return new Scope(Map.copyOf(next));
  }

  /** What the checker knows about a declared variable. */
  record Symbol(Type type, boolean mutable) {}
}
