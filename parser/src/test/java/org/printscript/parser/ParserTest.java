package org.printscript.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.printscript.testkit.TestSources.shown10;
import static org.printscript.testkit.TestSources.shown11;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.DiagnosticCode;
import org.printscript.diagnostics.DiagnosticException;
import org.printscript.lexer.Lexer;
import org.printscript.source.SourcePosition;
import org.printscript.source.SourceSpan;
import org.printscript.syntax.Name;
import org.printscript.testkit.Show;

class ParserTest {
  private static Diagnostic failure(Runnable parse) {
    try {
      parse.run();
    } catch (DiagnosticException exception) {
      return exception.diagnostics().getFirst();
    }
    throw new AssertionError("expected a syntax error");
  }

  private static String message10(String source) {
    return failure(() -> shown10(source)).message();
  }

  private static String message11(String source) {
    return failure(() -> shown11(source)).message();
  }

  @Test
  public void parsesEachKindOf10Statement() {
    assertEquals(
        List.of("let x: number = 1;", "let s: string;", "x = 2;", "println(\"hi\");"),
        shown10("let x: number = 1; let s: string; x = 2; println('hi');"),
        "declarations, assignments and expression statements");
  }

  @Test
  public void multiplicationBindsTighterThanAddition() {
    assertEquals(
        List.of("((1 + (2 * 3)) - (4 / 5));"),
        shown10("1 + 2 * 3 - 4 / 5;"),
        "two precedence levels");
  }

  @Test
  public void binaryOperatorsAreLeftAssociative() {
    assertEquals(List.of("((1 - 2) - 3);"), shown10("1 - 2 - 3;"), "1 - 2 - 3 is (1 - 2) - 3");
  }

  @Test
  public void aCallTakesZeroOrOneArgument() {
    assertEquals(List.of("f();", "g((x + 1));"), shown10("f(); g(x + 1);"), "calls");
  }

  @Test
  public void parses11Constructs() {
    assertEquals(
        List.of(
            "const b: boolean = true;",
            "if (b) { println(1); } else { let y: number = 2; }",
            "if (false) { }"),
        shown11(
            "const b: boolean = true; if (b) { println(1); } else { let y: number = 2; }"
                + " if (false) {}"),
        "const, booleans and if/else");
  }

  @Test
  public void parses10ProgramsWithThe11Parser() {
    assertEquals(
        shown10("let x: number = 1 + 2;"),
        shown11("let x: number = 1 + 2;"),
        "1.1 is a superset of 1.0");
  }

  @Test
  public void constMayOmitItsInitializerAtTheSyntaxLevel() {
    assertEquals(
        List.of("const c: number;"), shown11("const c: number;"), "the checker rejects it");
  }

  @Test
  public void aMissingSemicolonAtTheEndNeedsMoreInput() {
    Diagnostic error = failure(() -> shown10("let x: number = 1"));
    assertEquals(
        List.of("Expected ';' after declaration", DiagnosticCode.UNEXPECTED_END_OF_INPUT),
        List.of(error.message(), error.code()),
        "the error is at the end of input");
  }

  @Test
  public void anErrorBeforeTheEndIsNotUnexpectedEndOfInput() {
    Diagnostic error = failure(() -> shown10("let x: number = ;"));
    assertEquals(
        List.of("Expected expression", DiagnosticCode.UNSPECIFIED),
        List.of(error.message(), error.code()),
        "the error is at the semicolon");
  }

  @Test
  public void reportsEachMissingPartOfADeclaration() {
    assertEquals(
        List.of(
            "Expected variable name",
            "Expected ':' after variable name",
            "Expected type annotation",
            "Expected type annotation"),
        List.of(
            message10("let = 1;"),
            message10("let x = 1;"),
            message10("let x: y;"),
            message10("let x: boolean;")),
        "boolean is not a type in 1.0");
  }

  @Test
  public void reportsBadAssignmentsCallsAndStatements() {
    assertEquals(
        List.of(
            "Expected ';' after assignment",
            "Expected ')' after call arguments",
            "Expected ';' after statement"),
        List.of(message10("x = 1 2"), message10("f(1;"), message10("x 1")),
        "each construct names what it expected");
  }

  @Test
  public void reportsBadIfStatements() {
    assertEquals(
        List.of(
            "Expected '(' after 'if'",
            "Expected ')' after if condition",
            "Expected '{' to start block",
            "Expected expression"),
        List.of(
            message11("if x {}"),
            message11("if (x {}"),
            message11("if (x) y;"),
            message11("if (x) { y;")),
        "an unclosed block runs out of statements");
  }

  @Test
  public void askingForAStatementAtTheEndIsAnError() {
    Parser10<String, String, String> parser =
        Parser10.v1_0(tokens -> Lexer.v1_0(new StringReader(""), tokens), new Show());
    assertEquals(
        "Expected statement",
        failure(parser::next).message(),
        "there is no statement in an empty program");
  }

  @Test
  public void passesEachConstructItsSpan() {
    List<SourceSpan> spans = new ArrayList<>();
    Show recording =
        new Show() {
          @Override
          public String add(String left, String right, SourceSpan span) {
            spans.add(span);
            return super.add(left, right, span);
          }

          @Override
          public String assignment(Name name, String value, SourceSpan span) {
            spans.add(name.span());
            spans.add(span);
            return super.assignment(name, value, span);
          }
        };
    Parser10.v1_0(tokens -> Lexer.v1_0(new StringReader("x = 1 + 22;"), tokens), recording).next();
    assertEquals(
        List.of(
            new SourceSpan(new SourcePosition(1, 5, 4), new SourcePosition(1, 10, 9)),
            new SourceSpan(new SourcePosition(1, 1, 0), new SourcePosition(1, 1, 0)),
            new SourceSpan(new SourcePosition(1, 1, 0), new SourcePosition(1, 11, 10))),
        spans,
        "1 + 22, then the name, then the assignment from the name to the semicolon");
  }
}
