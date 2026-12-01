package org.printscript.toolchain;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.DiagnosticCode;
import org.printscript.diagnostics.DiagnosticException;
import org.printscript.interpreter.Environment;
import org.printscript.interpreter.Executor;
import org.printscript.interpreter.RuntimeValue;
import org.printscript.syntax.StatementStream;
import org.printscript.typechecker.CheckableStatement;
import org.printscript.typechecker.CheckableStatement.Elaborated;
import org.printscript.typechecker.Scope;

/**
 * A program typed in piece by piece, as the REPL does. It keeps the checker's {@link Scope} and the
 * interpreter's {@link Environment} between submissions; both are immutable values, and a statement
 * replaces them only when it both checks and runs, so a failing statement leaves the session as it
 * was.
 *
 * <p>Each submission is the whole text typed since the last complete one. Whether that text is
 * finished is the parser's call: a syntax error at the end of input ({@link
 * DiagnosticCode#UNEXPECTED_END_OF_INPUT}) means "needs more", unless the caller says the input is
 * complete.
 */
public final class InteractiveSession {
  private final Function<String, StatementStream<CheckableStatement<Executor<RuntimeValue>>>> parse;
  private Scope scope = Scope.empty();
  private Environment<RuntimeValue> environment = Environment.empty();

  InteractiveSession(
      Function<String, StatementStream<CheckableStatement<Executor<RuntimeValue>>>> parse) {
    this.parse = parse;
  }

  /** What became of a submission. */
  public enum Outcome {
    /** The text ends in the middle of a statement; nothing ran. */
    NEEDS_MORE_INPUT,
    /** Every statement that parsed ran, and every problem was reported. */
    DONE
  }

  /**
   * Parses {@code source} and, unless it needs more input, checks and runs each statement in order,
   * then reports the syntax error that stopped parsing, if any.
   *
   * @param complete true to run what parsed even if the text ends mid-statement
   * @param diagnostics receives each problem as soon as it happens
   */
  public Outcome submit(String source, boolean complete, Consumer<Diagnostic> diagnostics) {
    List<CheckableStatement<Executor<RuntimeValue>>> statements = new ArrayList<>();
    List<Diagnostic> syntaxError = List.of();
    try {
      StatementStream<CheckableStatement<Executor<RuntimeValue>>> parser = parse.apply(source);
      while (parser.hasNext()) {
        statements.add(parser.next());
      }
    } catch (DiagnosticException exception) {
      syntaxError = exception.diagnostics();
    }
    boolean endedTooEarly =
        syntaxError.stream()
            .anyMatch(diagnostic -> diagnostic.code() == DiagnosticCode.UNEXPECTED_END_OF_INPUT);
    if (endedTooEarly && !complete) {
      return Outcome.NEEDS_MORE_INPUT;
    }
    for (CheckableStatement<Executor<RuntimeValue>> statement : statements) {
      step(statement).forEach(diagnostics);
    }
    syntaxError.forEach(diagnostics);
    return Outcome.DONE;
  }

  private List<Diagnostic> step(CheckableStatement<Executor<RuntimeValue>> statement) {
    try {
      Elaborated<Executor<RuntimeValue>> checked = statement.check(scope);
      environment = checked.core().run(environment);
      scope = checked.scope();
      return List.of();
    } catch (DiagnosticException failure) {
      return failure.diagnostics();
    }
  }

  /** Submits {@code source} as one complete piece of input. */
  public List<Diagnostic> run(String source) {
    List<Diagnostic> diagnostics = new ArrayList<>();
    submit(source, true, diagnostics::add);
    return List.copyOf(diagnostics);
  }
}
