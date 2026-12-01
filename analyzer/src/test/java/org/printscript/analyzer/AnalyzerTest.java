package org.printscript.analyzer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.printscript.testkit.TestSources.statements10;
import static org.printscript.testkit.TestSources.statements11;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.Phase;
import org.printscript.source.SourcePosition;

class AnalyzerTest {
  private static final NamingStyles STYLES = new NamingStyles();
  private static final AnalyzerConfig EVERYTHING =
      new AnalyzerConfig(STYLES.camelCase(), true, true, true);
  private static final AnalyzerConfig NOTHING =
      new AnalyzerConfig(STYLES.snakeCase(), false, false, false);

  private static List<Diagnostic> findings(List<Analysis> program, AnalyzerConfig config) {
    List<Diagnostic> findings = new ArrayList<>();
    program.forEach(statement -> statement.report(config, findings::add));
    return findings;
  }

  private static List<String> messages10(String source, AnalyzerConfig config) {
    return findings(statements10(source, new Analyzer10()), config).stream()
        .map(Diagnostic::message)
        .toList();
  }

  private static List<String> messages11(String source, AnalyzerConfig config) {
    return findings(statements11(source, new Analyzer11()), config).stream()
        .map(Diagnostic::message)
        .toList();
  }

  @Test
  public void namesMustMatchCamelCase() {
    assertEquals(
        List.of("Identifier 'my_var' does not match CAMEL_CASE"),
        messages10("let myVar: number = 1; let my_var: number = 2;", EVERYTHING),
        "camel case rejects underscores");
  }

  @Test
  public void namesMustMatchSnakeCase() {
    assertEquals(
        List.of("Identifier 'myVar' does not match SNAKE_CASE"),
        messages10(
            "let myVar: number = 1; let my_var: number = 2;",
            new AnalyzerConfig(STYLES.snakeCase(), true, false, false)),
        "snake case rejects capitals");
  }

  @Test
  public void aNamingFindingIsAnAnalyzerErrorAtTheName() {
    Diagnostic finding =
        findings(statements10("let my_var: number = 1;", new Analyzer10()), EVERYTHING).getFirst();
    assertEquals(
        List.of(Phase.ANALYZER, new SourcePosition(1, 5, 4)),
        List.of(finding.phase(), finding.span().start()),
        "the finding points at the name");
  }

  @Test
  public void printlnArgumentsMayBeRestrictedToIdentifiersAndLiterals() {
    assertEquals(
        List.of("println argument must be an identifier or literal"),
        messages10("println(1); println(x); println(1 + 2); x = 3 * 4;", EVERYTHING),
        "only the compound argument is reported");
  }

  @Test
  public void everyRestrictedCallInsideAnExpressionIsFoundInSourceOrder() {
    assertEquals(
        List.of(
            "println argument must be an identifier or literal",
            "readInput argument must be an identifier or literal"),
        messages11("let x: string = 'a' + println(readInput('a' + 'b'));", EVERYTHING),
        "the outer call comes first");
  }

  @Test
  public void ifStatementsAreAnalyzedInsideBothBranches() {
    assertEquals(
        List.of(
            "readInput argument must be an identifier or literal",
            "Identifier 'in_then' does not match CAMEL_CASE",
            "println argument must be an identifier or literal"),
        messages11(
            "if (readInput('a' + 'b')) { let in_then: boolean = true; }"
                + " else { println(1 + 1); }",
            EVERYTHING),
        "condition, then branch, else branch");
  }

  @Test
  public void constDeclarationsAreCheckedToo() {
    assertEquals(
        List.of("Identifier 'BAD' does not match CAMEL_CASE"),
        messages11("const BAD: number = 1;", EVERYTHING),
        "const names follow the same style");
  }

  @Test
  public void disabledRulesReportNothing() {
    assertEquals(
        List.of(),
        messages11("let MyVar: number = 1; println(1 + 2); if (true) {}", NOTHING),
        "every rule is off");
  }
}
