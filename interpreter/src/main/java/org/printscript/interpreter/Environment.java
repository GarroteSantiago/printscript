package org.printscript.interpreter;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The variables of a running program, as an immutable value: {@link #put} returns a new
 * environment. Generic in the value representation, like the evaluator that uses it.
 */
public final class Environment<V> {
  private final Map<String, V> values;

  private Environment(Map<String, V> values) {
    this.values = values;
  }

  public static <V> Environment<V> empty() {
    return new Environment<>(Map.of());
  }

  public Map<String, V> values() {
    return values;
  }

  public Optional<V> find(String name) {
    return Optional.ofNullable(values.get(name));
  }

  public Environment<V> put(String name, V value) {
    Map<String, V> next = new HashMap<>(values);
    next.put(name, value);
    return new Environment<>(Map.copyOf(next));
  }

  /**
   * This environment with the values {@code inner} holds for the names already here, which is how a
   * block ends: assignments to outer variables survive, declarations made inside don't.
   */
  public Environment<V> keepUpdatesFrom(Environment<V> inner) {
    Map<String, V> next = new HashMap<>(values);
    next.replaceAll((name, value) -> inner.find(name).orElse(value));
    return new Environment<>(Map.copyOf(next));
  }
}
