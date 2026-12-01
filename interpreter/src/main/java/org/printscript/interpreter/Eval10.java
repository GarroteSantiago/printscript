package org.printscript.interpreter;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Optional;
import org.printscript.core.CoreAlg10;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.DiagnosticException;
import org.printscript.diagnostics.Phase;
import org.printscript.source.SourceSpan;

/**
 * Evaluation of the PrintScript 1.0 core language, as an algebra whose carriers are an {@link
 * Evaluator} per expression and an {@link Executor} per statement (paper §6.2, Fig. 9). The type
 * checker is the producer, so every program this algebra sees already type-checks: {@link #add}
 * only ever receives numbers and {@link #concatenate} is a separate variant.
 *
 * <p>Generic in the value representation, exactly like the paper's {@code Eval<A extends IntValue,
 * V extends IntVal<A>>} (§7.4): {@code V} is any value that answers the 1.0 questions ({@link
 * Value10}) and {@code F} is the factory that builds them. Values are never constructed here, so a
 * new kind of value needs no change to this class.
 */
public class Eval10<V extends Value10, F extends ValueAlg10<V>>
    implements CoreAlg10<Evaluator<V>, Executor<V>> {
  private final OutputPort output;
  protected final F values;

  public Eval10(OutputPort output, F values) {
    this.output = output;
    this.values = values;
  }

  /** A 1.0 evaluator over the shipped {@link RuntimeValue} representation. */
  public static Eval10<RuntimeValue, RuntimeValues> standard(OutputPort output) {
    return new Eval10<>(output, new RuntimeValues());
  }

  @Override
  public Evaluator<V> number(BigDecimal value) {
    V number = values.number(value);
    return environment -> number;
  }

  @Override
  public Evaluator<V> string(String value) {
    V string = values.string(value);
    return environment -> string;
  }

  @Override
  public Evaluator<V> variable(String name, SourceSpan span) {
    return environment ->
        environment
            .find(name)
            .orElseThrow(() -> runtime("Variable '" + name + "' is not declared", span));
  }

  @Override
  public Evaluator<V> add(Evaluator<V> left, Evaluator<V> right, SourceSpan span) {
    return environment ->
        values.number(
            left.evaluate(environment).number().add(right.evaluate(environment).number()));
  }

  @Override
  public Evaluator<V> subtract(Evaluator<V> left, Evaluator<V> right, SourceSpan span) {
    return environment ->
        values.number(
            left.evaluate(environment).number().subtract(right.evaluate(environment).number()));
  }

  @Override
  public Evaluator<V> multiply(Evaluator<V> left, Evaluator<V> right, SourceSpan span) {
    return environment ->
        values.number(
            left.evaluate(environment).number().multiply(right.evaluate(environment).number()));
  }

  @Override
  public Evaluator<V> divide(Evaluator<V> left, Evaluator<V> right, SourceSpan span) {
    return environment -> {
      BigDecimal dividend = left.evaluate(environment).number();
      BigDecimal divisor = right.evaluate(environment).number();
      if (divisor.compareTo(BigDecimal.ZERO) == 0) {
        throw runtime("Division by zero", span);
      }
      return values.number(dividend.divide(divisor, MathContext.DECIMAL128).stripTrailingZeros());
    };
  }

  @Override
  public Evaluator<V> concatenate(Evaluator<V> left, Evaluator<V> right) {
    return environment ->
        values.string(left.evaluate(environment).show() + right.evaluate(environment).show());
  }

  @Override
  public Evaluator<V> println(Evaluator<V> argument) {
    return environment -> {
      output.println(argument.evaluate(environment).show());
      return values.unit();
    };
  }

  @Override
  public Executor<V> define(String name, Optional<Evaluator<V>> initializer) {
    return environment ->
        initializer
            .map(value -> environment.put(name, value.evaluate(environment)))
            .orElse(environment);
  }

  @Override
  public Executor<V> assign(String name, Evaluator<V> value) {
    return environment -> environment.put(name, value.evaluate(environment));
  }

  @Override
  public Executor<V> evaluate(Evaluator<V> expression) {
    return environment -> {
      expression.evaluate(environment);
      return environment;
    };
  }

  protected static DiagnosticException runtime(String message, SourceSpan span) {
    return new DiagnosticException(Diagnostic.error(Phase.RUNTIME, message, span));
  }

  /** A run-time failure caused by a lower-level exception, kept as its cause. */
  protected static DiagnosticException runtime(String message, SourceSpan span, Throwable cause) {
    DiagnosticException failure = runtime(message, span);
    failure.initCause(cause);
    return failure;
  }
}
