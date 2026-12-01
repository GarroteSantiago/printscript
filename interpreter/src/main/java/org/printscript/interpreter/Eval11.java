package org.printscript.interpreter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.printscript.core.CoreAlg11;
import org.printscript.source.SourceSpan;

/**
 * Evaluation of the PrintScript 1.1 core, extending the 1.0 evaluator (paper §5.2) with booleans,
 * {@code if}/{@code else}, {@code readInput} and {@code readEnv}. It refines both bounds of the 1.0
 * evaluator (paper §7.4): values must also answer {@link Value11}, and the factory must also build
 * booleans ({@link ValueAlg11}). Its value types are {@link ValueReader}s: the checker passes the
 * type a contextual builtin must produce, and this algebra turns it into the conversion.
 */
public class Eval11<V extends Value11, F extends ValueAlg11<V>> extends Eval10<V, F>
    implements CoreAlg11<ValueReader<V>, Evaluator<V>, Executor<V>> {
  private final InputPort input;
  private final EnvironmentPort env;

  public Eval11(OutputPort output, InputPort input, EnvironmentPort env, F values) {
    super(output, values);
    this.input = input;
    this.env = env;
  }

  /** A 1.1 evaluator over the shipped {@link RuntimeValue} representation. */
  public static Eval11<RuntimeValue, RuntimeValues> standard(
      OutputPort output, InputPort input, EnvironmentPort env) {
    return new Eval11<>(output, input, env, new RuntimeValues());
  }

  /** A standard evaluator with no input or environment: {@code readInput}/{@code readEnv} fail. */
  public static Eval11<RuntimeValue, RuntimeValues> standard(OutputPort output) {
    return standard(
        output,
        prompt -> {
          throw new UnsupportedOperationException("readInput is not available in this context");
        },
        name -> {
          throw new UnsupportedOperationException("readEnv is not available in this context");
        });
  }

  // ── value types: how to read each one from text

  @Override
  public ValueReader<V> numberType() {
    return (text, span) -> {
      try {
        return values.number(new BigDecimal(text));
      } catch (NumberFormatException exception) {
        throw runtime("Expected a number but got '" + text + "'", span, exception);
      }
    };
  }

  @Override
  public ValueReader<V> stringType() {
    return (text, span) -> values.string(text);
  }

  @Override
  public ValueReader<V> booleanType() {
    return (text, span) -> {
      if ("true".equals(text) || "false".equals(text)) {
        return values.bool("true".equals(text));
      }
      throw runtime("Expected a boolean but got '" + text + "'", span);
    };
  }

  // ── expressions

  @Override
  public Evaluator<V> bool(boolean value) {
    V bool = values.bool(value);
    return environment -> bool;
  }

  @Override
  public Evaluator<V> readInput(Evaluator<V> prompt, ValueReader<V> target, SourceSpan span) {
    return environment -> {
      String text;
      try {
        text = input.readLine(prompt.evaluate(environment).show());
      } catch (UnsupportedOperationException unsupported) {
        throw runtime(unsupported.getMessage(), span, unsupported);
      }
      return target.read(text, span);
    };
  }

  @Override
  public Evaluator<V> readEnv(Evaluator<V> name, ValueReader<V> target, SourceSpan span) {
    return environment -> {
      String variable = name.evaluate(environment).show();
      Optional<String> text;
      try {
        text = env.get(variable);
      } catch (UnsupportedOperationException unsupported) {
        throw runtime(unsupported.getMessage(), span, unsupported);
      }
      return target.read(
          text.orElseThrow(
              () -> runtime("Environment variable '" + variable + "' is not set", span)),
          span);
    };
  }

  // ── statements

  @Override
  public Executor<V> ifElse(
      Evaluator<V> condition, List<Executor<V>> thenBranch, List<Executor<V>> elseBranch) {
    return environment -> {
      List<Executor<V>> branch = condition.evaluate(environment).bool() ? thenBranch : elseBranch;
      Environment<V> inner = environment;
      for (Executor<V> statement : branch) {
        inner = statement.run(inner);
      }
      return environment.keepUpdatesFrom(inner);
    };
  }
}
