package org.printscript.interpreter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.DiagnosticException;
import org.printscript.diagnostics.Phase;
import org.printscript.source.SourcePosition;
import org.printscript.source.SourceSpan;
import org.printscript.syntax.StatementStream;

/**
 * Builds core programs by calling the evaluator algebra directly, the way the type checker does,
 * and runs them.
 */
class EvalTest {
  private static final SourceSpan SPAN = SourceSpan.at(new SourcePosition(1, 1, 0));
  private static final String ELSE = "else";

  private final List<String> output = new ArrayList<>();
  private final List<String> prompts = new ArrayList<>();
  private final Eval11 eval =
      new Eval11(
          output::add,
          prompt -> {
            prompts.add(prompt);
            return "42";
          },
          name -> Optional.ofNullable(Map.of("HOME", "/root", "FLAG", "true").get(name)));

  private static RuntimeEnvironment run(Executor... statements) {
    Iterator<Executor> remaining = List.of(statements).iterator();
    return Interpreter.executeAll(
        new StatementStream<>() {
          @Override
          public boolean hasNext() {
            return remaining.hasNext();
          }

          @Override
          public Executor next() {
            return remaining.next();
          }
        },
        RuntimeEnvironment.empty());
  }

  private static Diagnostic failure(Executor... statements) {
    try {
      run(statements);
    } catch (DiagnosticException exception) {
      return exception.diagnostics().getFirst();
    }
    throw new AssertionError("expected a run-time error");
  }

  private Evaluator number(String digits) {
    return eval.number(new BigDecimal(digits));
  }

  private Executor print(Evaluator value) {
    return eval.evaluate(eval.println(value));
  }

  @Test
  public void arithmeticUsesDecimalsAndPrintsWithoutTrailingZeros() {
    run(
        print(eval.add(number("1.50"), number("2"), SPAN)),
        print(eval.subtract(number("1"), number("3"), SPAN)),
        print(eval.multiply(number("2.5"), number("4"), SPAN)),
        print(eval.divide(number("1"), number("3"), SPAN)));
    assertEquals(
        List.of("3.5", "-2", "10", "0.3333333333333333333333333333333333"),
        output,
        "BigDecimal arithmetic, shown in plain notation");
  }

  @Test
  public void divisionByZeroIsARuntimeError() {
    Diagnostic error = failure(eval.evaluate(eval.divide(number("1"), number("0"), SPAN)));
    assertEquals(
        List.of(Phase.RUNTIME, "Division by zero"),
        List.of(error.phase(), error.message()),
        "dividing by zero fails at run time");
  }

  @Test
  public void concatenationJoinsTheTextOfAnyValues() {
    run(
        print(
            eval.concatenate(eval.concatenate(eval.string("n="), number("2.0")), eval.bool(true))));
    assertEquals(List.of("n=2true"), output, "numbers and booleans join as text");
  }

  @Test
  public void variablesAreDefinedAssignedAndRead() {
    RuntimeEnvironment environment =
        run(
            eval.define("x", Optional.of(number("1"))),
            eval.assign("x", eval.add(eval.variable("x", SPAN), number("1"), SPAN)));
    assertEquals("2", environment.find("x").orElseThrow().show(), "x was 1, then x + 1");
  }

  @Test
  public void readingADeclaredButUnsetVariableFails() {
    assertEquals(
        "Variable 'x' is not declared",
        failure(eval.define("x", Optional.empty()), eval.evaluate(eval.variable("x", SPAN)))
            .message(),
        "a declaration without initializer gives no value");
  }

  @Test
  public void ifKeepsUpdatesToOuterVariablesButNotItsOwnDeclarations() {
    RuntimeEnvironment environment =
        run(
            eval.define("x", Optional.of(number("1"))),
            eval.ifElse(
                eval.bool(true),
                List.of(
                    eval.assign("x", number("2")), eval.define("inner", Optional.of(number("3")))),
                List.of()));
    assertEquals(
        List.of(Optional.of("2"), Optional.empty()),
        List.of(
            environment.find("x").map(RuntimeValue::show),
            environment.find("inner").map(RuntimeValue::show)),
        "x was updated; inner ended with its block");
  }

  @Test
  public void ifRunsTheElseBranchWhenTheConditionIsFalse() {
    run(
        eval.ifElse(
            eval.bool(false),
            List.of(print(eval.string("then"))),
            List.of(print(eval.string(ELSE)))),
        eval.ifElse(eval.bool(false), List.of(), List.of()));
    assertEquals(List.of(ELSE), output, "only the else branch ran");
  }

  @Test
  public void readInputPromptsAndConvertsToTheTargetType() {
    run(print(eval.readInput(eval.string("age? "), eval.numberType(), SPAN)));
    assertEquals(
        List.of("age? ", "42"),
        List.of(prompts.getFirst(), output.getFirst()),
        "the prompt is shown and the answer converted to a number");
  }

  @Test
  public void readEnvReadsAndConverts() {
    run(
        print(eval.readEnv(eval.string("HOME"), eval.stringType(), SPAN)),
        print(eval.readEnv(eval.string("FLAG"), eval.booleanType(), SPAN)));
    assertEquals(List.of("/root", "true"), output, "environment variables as string and boolean");
  }

  @Test
  public void conversionsFailOnTextOfTheWrongShape() {
    assertEquals(
        List.of(
            "Expected a boolean but got '42'",
            "Expected a number but got '/root'",
            "Environment variable 'NOPE' is not set"),
        List.of(
            failure(eval.evaluate(eval.readInput(eval.string(""), eval.booleanType(), SPAN)))
                .message(),
            failure(eval.evaluate(eval.readEnv(eval.string("HOME"), eval.numberType(), SPAN)))
                .message(),
            failure(eval.evaluate(eval.readEnv(eval.string("NOPE"), eval.stringType(), SPAN)))
                .message()),
        "conversion and lookup failures are run-time errors");
  }

  @Test
  public void withoutInputOrEnvironmentTheBuiltinsFail() {
    Eval11 noPorts = new Eval11(output::add);
    assertEquals(
        List.of(
            "readInput is not available in this context",
            "readEnv is not available in this context"),
        List.of(
            failure(
                    noPorts.evaluate(
                        noPorts.readInput(noPorts.string("a"), noPorts.stringType(), SPAN)))
                .message(),
            failure(
                    noPorts.evaluate(
                        noPorts.readEnv(noPorts.string("A"), noPorts.stringType(), SPAN)))
                .message()),
        "the default ports refuse");
  }

  @Test
  public void printlnEvaluatesToTheUnitValueWhichPrintsAsNothing() {
    run(print(eval.println(eval.string("a"))));
    assertEquals(List.of("a", ""), output, "println(println(\"a\")) prints a, then nothing");
  }

  @Test
  public void aValueOnlyAnswersForItsOwnType() {
    RuntimeValues values = new RuntimeValues();
    List<String> refused = new ArrayList<>();
    try {
      values.string("a").number();
    } catch (IllegalStateException expected) {
      refused.add(expected.getMessage());
    }
    try {
      values.unit().bool();
    } catch (IllegalStateException expected) {
      refused.add(expected.getMessage());
    }
    assertEquals(
        List.of("not a number: a", "not a boolean: "), refused, "the checker prevents these");
  }

  @Test
  public void the10EvaluatorRunsWithTheDefaultValues() {
    Eval10 eval10 = new Eval10(output::add);
    run(eval10.evaluate(eval10.println(eval10.string("hi"))));
    assertEquals(List.of("hi"), output, "a 1.0 program prints");
  }
}
