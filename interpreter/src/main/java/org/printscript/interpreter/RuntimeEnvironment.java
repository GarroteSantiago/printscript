package org.printscript.interpreter;

import java.util.Map;
import java.util.Optional;

/**
 * The variables a finished program left behind, as the facade reports them. The evaluator itself
 * works on the generic {@link Environment}; this is that environment fixed to {@link RuntimeValue}.
 */
public record RuntimeEnvironment(Map<String, RuntimeValue> values) {
  public RuntimeEnvironment {
    values = Map.copyOf(values);
  }

  public static RuntimeEnvironment of(Environment<RuntimeValue> environment) {
    return new RuntimeEnvironment(environment.values());
  }

  public Optional<RuntimeValue> find(String name) {
    return Optional.ofNullable(values.get(name));
  }
}
