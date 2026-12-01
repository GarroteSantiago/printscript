package org.printscript.interpreter;

import java.math.BigDecimal;
import java.util.List;
import org.printscript.core.CoreAlg11;
import org.printscript.source.SourceSpan;

/**
 * Evaluation of the PrintScript 1.1 core, extending the 1.0 evaluator (paper §5.2) with booleans,
 * {@code if}/{@code else}, {@code readInput} and {@code readEnv}. Its value types are {@link
 * ValueReader}s: the checker passes the type a contextual builtin must produce, and this algebra
 * turns it into the conversion from text.
 */
public class Eval11 extends Eval10 implements CoreAlg11<ValueReader, Evaluator, Executor> {
  private final ValueAlg11<RuntimeValue> values;
  private final InputPort input;
  private final EnvironmentPort env;

  public Eval11(
      OutputPort output, InputPort input, EnvironmentPort env, ValueAlg11<RuntimeValue> values) {
    super(output, values);
    this.values = values;
    this.input = input;
    this.env = env;
  }

  public Eval11(OutputPort output, InputPort input, EnvironmentPort env) {
    this(output, input, env, new RuntimeValues());
  }

  /** An evaluator with no input or environment: {@code readInput}/{@code readEnv} fail. */
  public Eval11(OutputPort output) {
    this(output, Eval11::noInput, Eval11::noEnvironment);
  }

  private static String noInput(String prompt) {
    throw new UnsupportedOperationException("readInput is not available in this context");
  }

  private static java.util.Optional<String> noEnvironment(String name) {
    throw new UnsupportedOperationException("readEnv is not available in this context");
  }

  // ── value types: how to read each one from text

  @Override
  public ValueReader numberType() {
    return (text, span) -> {
      try {
        return values.number(new BigDecimal(text));
      } catch (NumberFormatException exception) {
        throw runtime("Expected a number but got '" + text + "'", span);
      }
    };
  }

  @Override
  public ValueReader stringType() {
    return (text, span) -> values.string(text);
  }

  @Override
  public ValueReader booleanType() {
    return (text, span) -> {
      if ("true".equals(text) || "false".equals(text)) {
        return values.bool("true".equals(text));
      }
      throw runtime("Expected a boolean but got '" + text + "'", span);
    };
  }

  // ── expressions

  @Override
  public Evaluator bool(boolean value) {
    RuntimeValue bool = values.bool(value);
    return environment -> bool;
  }

  @Override
  public Evaluator readInput(Evaluator prompt, ValueReader target, SourceSpan span) {
    return environment -> {
      String text;
      try {
        text = input.readLine(prompt.evaluate(environment).show());
      } catch (UnsupportedOperationException unsupported) {
        throw runtime(unsupported.getMessage(), span);
      }
      return target.read(text, span);
    };
  }

  @Override
  public Evaluator readEnv(Evaluator name, ValueReader target, SourceSpan span) {
    return environment -> {
      String variable = name.evaluate(environment).show();
      String text;
      try {
        text =
            env.get(variable)
                .orElseThrow(
                    () -> runtime("Environment variable '" + variable + "' is not set", span));
      } catch (UnsupportedOperationException unsupported) {
        throw runtime(unsupported.getMessage(), span);
      }
      return target.read(text, span);
    };
  }

  // ── statements

  @Override
  public Executor ifElse(
      Evaluator condition, List<Executor> thenBranch, List<Executor> elseBranch) {
    return environment -> {
      List<Executor> branch = condition.evaluate(environment).bool() ? thenBranch : elseBranch;
      RuntimeEnvironment inner = environment;
      for (Executor statement : branch) {
        inner = statement.run(inner);
      }
      return environment.keepUpdatesFrom(inner);
    };
  }
}
