package org.printscript.toolchain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.Phase;
import org.printscript.toolchain.InteractiveSession.Outcome;

class InteractiveSessionTest {
  private static final String UNFINISHED = "println(1);\nif (true) {\n";

  private final List<String> output = new ArrayList<>();

  private InteractiveSession session(LanguageVersion version) {
    return new PrintScript().interactive(version, output::add);
  }

  private static List<Phase> phases(List<Diagnostic> diagnostics) {
    return diagnostics.stream().map(Diagnostic::phase).toList();
  }

  @Test
  public void aVariableDeclaredInOneSubmissionIsVisibleInTheNext() {
    InteractiveSession session = session(LanguageVersion.V1_0_0);
    List<Diagnostic> diagnostics = new ArrayList<>(session.run("let x: number = 5;"));
    diagnostics.addAll(session.run("println(x + 1);"));
    assertEquals(List.of(List.of(), List.of("6")), List.of(diagnostics, output), "x persists");
  }

  @Test
  public void aStatementThatFailsToCheckLeavesTheSessionAsItWas() {
    InteractiveSession session = session(LanguageVersion.V1_0_0);
    List<Phase> phases = new ArrayList<>(phases(session.run("let x: string = 1;")));
    phases.addAll(phases(session.run("let x: number = 2;")));
    phases.addAll(phases(session.run("println(x);")));
    assertEquals(
        List.of(List.of(Phase.SEMANTIC), List.of("2")),
        List.of(phases, output),
        "the failed declaration left no x behind");
  }

  @Test
  public void aStatementThatFailsAtRunTimeLeavesEarlierVariablesInPlace() {
    InteractiveSession session = session(LanguageVersion.V1_0_0);
    List<Phase> phases = new ArrayList<>(phases(session.run("let x: number = 10;")));
    phases.addAll(phases(session.run("let y: number = 1 / 0;")));
    phases.addAll(phases(session.run("println(x);")));
    phases.addAll(phases(session.run("println(y);")));
    assertEquals(
        List.of(List.of(Phase.RUNTIME, Phase.SEMANTIC), List.of("10")),
        List.of(phases, output),
        "x survives; y was never declared");
  }

  @Test
  public void aVersion11BlockRunsItsBody() {
    List<Diagnostic> diagnostics =
        session(LanguageVersion.V1_1_0).run("if (true) { println(\"yes\"); }");
    assertEquals(List.of(List.of(), List.of("yes")), List.of(diagnostics, output), "if runs");
  }

  @Test
  public void textThatEndsMidStatementNeedsMoreInputAndRunsNothing() {
    List<Diagnostic> reported = new ArrayList<>();
    Outcome outcome = session(LanguageVersion.V1_1_0).submit(UNFINISHED, false, reported::add);
    assertEquals(
        List.of(Outcome.NEEDS_MORE_INPUT, List.of(), List.of()),
        List.of(outcome, reported, output),
        "nothing runs until the buffer parses");
  }

  @Test
  public void completeInputRunsWhatParsedThenReportsTheSyntaxError() {
    List<Diagnostic> reported = new ArrayList<>();
    Outcome outcome = session(LanguageVersion.V1_1_0).submit(UNFINISHED, true, reported::add);
    assertEquals(
        List.of(Outcome.DONE, List.of(Phase.SYNTAX), List.of("1")),
        List.of(outcome, phases(reported), output),
        "the complete statement ran, then the error was reported");
  }

  @Test
  public void readInputIsNotAvailableInASession() {
    List<Diagnostic> diagnostics =
        session(LanguageVersion.V1_1_0).run("let a: number = readInput(\"age\");");
    assertEquals(
        List.of(Phase.RUNTIME, "readInput is not available in this context"),
        List.of(diagnostics.getFirst().phase(), diagnostics.getFirst().message()),
        "a session has no input port");
  }
}
