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
 * <p>Values are created only through the {@link ValueAlg10} factory it is given (paper §7.4). The
 * environment is immutable: every statement returns a new one.
 */
public class Eval10 implements CoreAlg10<Evaluator, Executor> {
  private final OutputPort output;
  private final ValueAlg10<RuntimeValue> values;

  public Eval10(OutputPort output, ValueAlg10<RuntimeValue> values) {
    this.output = output;
    this.values = values;
  }

  public Eval10(OutputPort output) {
    this(output, new RuntimeValues());
  }

  @Override
  public Evaluator number(BigDecimal value) {
    RuntimeValue number = values.number(value);
    return environment -> number;
  }

  @Override
  public Evaluator string(String value) {
    RuntimeValue string = values.string(value);
    return environment -> string;
  }

  @Override
  public Evaluator variable(String name, SourceSpan span) {
    return environment ->
        environment
            .find(name)
            .orElseThrow(() -> runtime("Variable '" + name + "' is not declared", span));
  }

  @Override
  public Evaluator add(Evaluator left, Evaluator right, SourceSpan span) {
    return environment ->
        values.number(
            left.evaluate(environment).number().add(right.evaluate(environment).number()));
  }

  @Override
  public Evaluator subtract(Evaluator left, Evaluator right, SourceSpan span) {
    return environment ->
        values.number(
            left.evaluate(environment).number().subtract(right.evaluate(environment).number()));
  }

  @Override
  public Evaluator multiply(Evaluator left, Evaluator right, SourceSpan span) {
    return environment ->
        values.number(
            left.evaluate(environment).number().multiply(right.evaluate(environment).number()));
  }

  @Override
  public Evaluator divide(Evaluator left, Evaluator right, SourceSpan span) {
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
  public Evaluator concatenate(Evaluator left, Evaluator right) {
    return environment ->
        values.string(left.evaluate(environment).show() + right.evaluate(environment).show());
  }

  @Override
  public Evaluator println(Evaluator argument) {
    return environment -> {
      output.println(argument.evaluate(environment).show());
      return values.unit();
    };
  }

  @Override
  public Executor define(String name, Optional<Evaluator> initializer) {
    return environment ->
        initializer
            .map(value -> environment.put(name, value.evaluate(environment)))
            .orElse(environment);
  }

  @Override
  public Executor assign(String name, Evaluator value) {
    return environment -> environment.put(name, value.evaluate(environment));
  }

  @Override
  public Executor evaluate(Evaluator expression) {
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
