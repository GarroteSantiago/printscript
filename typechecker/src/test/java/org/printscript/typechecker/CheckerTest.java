package org.printscript.typechecker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.DiagnosticException;
import org.printscript.diagnostics.Phase;
import org.printscript.lexer.Lexer;
import org.printscript.parser.Parser10;
import org.printscript.parser.Parser11;
import org.printscript.source.SourcePosition;
import org.printscript.source.SourceSpan;
import org.printscript.syntax.Name;

class CheckerTest {
  private static final SourceSpan HERE = SourceSpan.at(new SourcePosition(1, 1, 0));

  private static List<String> elaborate10(String source) {
    return drain(
        new CheckedStatements<>(
            Parser10.v1_0(
                tokens -> Lexer.v1_0(new StringReader(source), tokens),
                new Checker10<>(new ShowCore())),
            Scope.empty()));
  }

  private static List<String> elaborate11(String source) {
    return drain(
        new CheckedStatements<>(
            Parser11.v1_1(
                tokens -> Lexer.v1_1(new StringReader(source), tokens),
                new Checker11<>(new ShowCore())),
            Scope.empty()));
  }

  private static List<String> drain(CheckedStatements<String> statements) {
    List<String> result = new ArrayList<>();
    while (statements.hasNext()) {
      result.add(statements.next());
    }
    return result;
  }

  private static Diagnostic failure(Runnable check) {
    try {
      check.run();
    } catch (DiagnosticException exception) {
      return exception.diagnostics().getFirst();
    }
    throw new AssertionError("expected a semantic error");
  }

  private static String message10(String source) {
    return failure(() -> elaborate10(source)).message();
  }

  private static String message11(String source) {
    return failure(() -> elaborate11(source)).message();
  }

  @Test
  public void plusOnTextJoinsAndOnNumbersAdds() {
    assertEquals(
        List.of(
            "define s = concatenate(\"n=\", 1)",
            "define n = add(1, 2)",
            "evaluate println(concatenate(1, s))"),
        elaborate10("let s: string = 'n=' + 1; let n: number = 1 + 2; println(1 + s);"),
        "the checker picks the core variant from the operand types");
  }

  @Test
  public void arithmeticElaboratesOperatorByOperator() {
    assertEquals(
        List.of("evaluate println(subtract(4, divide(multiply(1, 2), 3)))"),
        elaborate10("println(4 - 1 * 2 / 3);"),
        "each operator is its own core variant");
  }

  @Test
  public void arithmeticOperatorsNeedTwoNumbers() {
    assertEquals(
        List.of(
            "Operator '-' cannot be applied to string and number",
            "Operator '+' cannot be applied to unit and number"),
        List.of(message10("println('a' - 1);"), message10("println(println(1) + 1);")),
        "text and unit don't do arithmetic");
  }

  @Test
  public void aSemanticErrorPointsAtTheValue() {
    Diagnostic error = failure(() -> elaborate10("let x: number = 'one';"));
    assertEquals(
        List.of(Phase.SEMANTIC, "Cannot assign string to number", new SourcePosition(1, 17, 16)),
        List.of(error.phase(), error.message(), error.span().start()),
        "the mismatch is reported at the initializer");
  }

  @Test
  public void variablesMustBeDeclaredOnceBeforeUseAndKeepTheirType() {
    assertEquals(
        List.of(
            "Variable 'x' is not declared",
            "Variable 'x' is already declared",
            "Variable 'y' is not declared",
            "Cannot assign number to string"),
        List.of(
            message10("println(x);"),
            message10("let x: number = 1; let x: number = 2;"),
            message10("y = 1;"),
            message10("let s: string = 'a'; s = 2;")),
        "declaration and assignment rules");
  }

  @Test
  public void aDeclarationWithoutInitializerDefinesNoValue() {
    assertEquals(
        List.of("define x", "assign x = 3"),
        elaborate10("let x: number; x = 3;"),
        "the variable exists but has no value yet");
  }

  @Test
  public void printlnReturnsUnitWhichNoVariableAccepts() {
    assertEquals(
        "Cannot assign unit to number",
        message10("let x: number = println(1);"),
        "println has no value");
  }

  @Test
  public void callsMustNameABuiltinOfTheVersionWithOneArgument() {
    assertEquals(
        List.of("Unknown callable 'readInput'", "Callable 'println' expects 1 argument(s)"),
        List.of(message10("let x: number = readInput('a');"), message10("println();")),
        "readInput is new in 1.1, and every builtin takes one argument");
  }

  @Test
  public void constNeedsAnInitializerAndCantBeReassigned() {
    assertEquals(
        List.of(
            "const variable 'c' requires an initializer", "Cannot assign to const variable 'c'"),
        List.of(message11("const c: number;"), message11("const c: number = 1; c = 2;")),
        "const rules");
  }

  @Test
  public void blocksHaveTheirOwnScope() {
    assertEquals(
        List.of("if true then [define y = 1] else []", "define y = \"outer\""),
        elaborate11("if (true) { let y: number = 1; } let y: string = 'outer';"),
        "a declaration inside a block doesn't outlive it");
  }

  @Test
  public void anIfConditionMustBeBooleanAndBranchesDontShareDeclarations() {
    assertEquals(
        List.of("if condition must be boolean, got number", "Variable 'z' is not declared"),
        List.of(
            message11("if (1) { }"), message11("if (true) { let z: number = 1; } else { z = 2; }")),
        "if rules");
  }

  @Test
  public void readInputAndReadEnvTakeTheirTypeFromTheContext() {
    assertEquals(
        List.of(
            "define a = readInput(\"age\" as number)",
            "evaluate println(readEnv(\"HOME\" as string))",
            "define b = false",
            "assign b = readInput(\"ok?\" as boolean)"),
        elaborate11(
            "let a: number = readInput('age'); println(readEnv('HOME'));"
                + " let b: boolean = false; b = readInput('ok?');"),
        "the expected type becomes the conversion target");
  }

  @Test
  public void readInputNeedsAContextAndAStringArgument() {
    assertEquals(
        List.of(
            "'readInput' can only be used as a variable initializer or println argument",
            "Callable 'readEnv' expects string but received number"),
        List.of(message11("readInput('a');"), message11("let x: number = readEnv(1);")),
        "contextual builtin rules");
  }

  @Test
  public void aFailedStatementLeavesTheScopeAsItWas() {
    Checker10<String, String> checker = new Checker10<>(new ShowCore());
    Scope before = Scope.empty();
    failure(
        () ->
            checker
                .letDeclaration(
                    new Name("x", HERE),
                    Types.NUMBER,
                    Optional.of(checker.stringLiteral("a", HERE)),
                    HERE)
                .check(before));
    assertEquals(Optional.empty(), before.find("x"), "scopes are immutable values");
  }
}
