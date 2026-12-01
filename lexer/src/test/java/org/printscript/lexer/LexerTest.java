package org.printscript.lexer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.printscript.testkit.TestSources.tokenNames10;
import static org.printscript.testkit.TestSources.tokenNames11;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.DiagnosticException;
import org.printscript.diagnostics.Phase;
import org.printscript.source.SourcePosition;
import org.printscript.source.SourceSpan;
import org.printscript.testkit.TokenNames;
import org.printscript.tokens.Lexeme;

class LexerTest {
  private static final String END = "EOF";

  private static Diagnostic failure(String source) {
    try {
      tokenNames10(source);
    } catch (DiagnosticException exception) {
      return exception.diagnostics().getFirst();
    }
    throw new AssertionError("expected a syntax error for " + source);
  }

  @Test
  public void scansADeclarationIntoOneTokenPerKind() {
    assertEquals(
        List.of(
            "LET:let",
            "IDENTIFIER:x",
            "COLON::",
            "NUMBER_TYPE:number",
            "EQUAL:=",
            "NUMBER:1.5",
            "PLUS:+",
            "IDENTIFIER:y",
            "SEMICOLON:;",
            END),
        tokenNames10("let x: number = 1.5 + y;"),
        "each token is one call to the algebra");
  }

  @Test
  public void scansEveryPunctuationSymbol() {
    assertEquals(
        List.of(
            "COLON::",
            "SEMICOLON:;",
            "EQUAL:=",
            "PLUS:+",
            "MINUS:-",
            "STAR:*",
            "SLASH:/",
            "LEFT_PAREN:(",
            "RIGHT_PAREN:)",
            "LEFT_BRACE:{",
            "RIGHT_BRACE:}",
            END),
        tokenNames10(":;=+-*/(){}"),
        "every symbol maps to its own algebra method");
  }

  @Test
  public void stringsMayUseEitherQuoteAndKeepThemInTheirText() {
    assertEquals(
        List.of("STRING:\"a b\"", "STRING:'c'", "STRING_TYPE:string", END),
        tokenNames10("\"a b\" 'c' string"),
        "string literals keep their quotes in the text");
  }

  @Test
  public void version10TreatsTheVersion11KeywordsAsIdentifiers() {
    assertEquals(
        List.of(
            "IDENTIFIER:const",
            "IDENTIFIER:if",
            "IDENTIFIER:else",
            "IDENTIFIER:boolean",
            "IDENTIFIER:true",
            END),
        tokenNames10("const if else boolean true"),
        "a 1.0 lexer only knows let, number and string");
  }

  @Test
  public void version11RecognizesItsKeywordsTypesAndLiterals() {
    assertEquals(
        List.of(
            "CONST:const",
            "IF:if",
            "ELSE:else",
            "BOOLEAN_TYPE:boolean",
            "BOOLEAN:true",
            "BOOLEAN:false",
            "LET:let",
            END),
        tokenNames11("const if else boolean true false let"),
        "a 1.1 lexer adds the 1.1 words");
  }

  @Test
  public void builtinNamesAreKindsOfTheirOwnPerVersion() {
    assertEquals(
        List.of(
            List.of("PRINTLN:println", "IDENTIFIER:readInput", "IDENTIFIER:readEnv", END),
            List.of("PRINTLN:println", "READ_INPUT:readInput", "READ_ENV:readEnv", END)),
        List.of(
            tokenNames10("println readInput readEnv"), tokenNames11("println readInput readEnv")),
        "1.0 knows println; 1.1 adds readInput and readEnv");
  }

  @Test
  public void whitespaceAndCommentsBecomeTheNextTokensTrivia() {
    Lexer<Lexeme> lexer = Lexer.v1_0(new StringReader("  # note\nx\n"), new Lexemes());
    assertEquals(
        List.of("  # note\n", "\n"),
        List.of(lexer.next().trivia(), lexer.next().trivia()),
        "trivia goes to the next token; the end of input carries the trailing trivia");
  }

  @Test
  public void theEndOfInputRepeats() {
    Lexer<String> lexer = Lexer.v1_0(new StringReader("x"), new TokenNames());
    assertEquals(
        List.of("IDENTIFIER:x", END, END),
        List.of(lexer.next(), lexer.next(), lexer.next()),
        "pulling past the end keeps returning the end");
  }

  @Test
  public void stringValuesDropTheQuotes() {
    Lexer<Lexeme> lexer = Lexer.v1_0(new StringReader("'hi'"), new Lexemes());
    assertEquals("hi", lexer.next().value(), "the value is the text without its quotes");
  }

  @Test
  public void spansCoverTheTokenFromFirstToLastCharacter() {
    Lexer<Lexeme> lexer = Lexer.v1_0(new StringReader("let\n  abc"), new Lexemes());
    lexer.next();
    assertEquals(
        new SourceSpan(new SourcePosition(2, 3, 6), new SourcePosition(2, 5, 8)),
        lexer.next().span(),
        "abc starts at row 2 column 3");
  }

  @Test
  public void anUnknownCharacterIsASyntaxError() {
    Diagnostic error = failure("x @");
    assertEquals(
        List.of(Phase.SYNTAX, "Unexpected character '@'"),
        List.of(error.phase(), error.message()),
        "an unknown character stops lexing");
  }

  @Test
  public void anUnterminatedStringIsASyntaxError() {
    assertEquals(
        "Unterminated string literal", failure("'abc").message(), "the string never closes");
  }

  @Test
  public void aDecimalPointNeedsADigitAfterIt() {
    assertEquals(
        "Expected digit after decimal point", failure("1.").message(), "1. is not a number");
  }

  @Test
  public void aReaderFailureIsReportedAsAnIllegalState() throws IOException {
    try (Reader broken =
        new Reader() {
          @Override
          public int read(char[] buffer, int offset, int length) throws IOException {
            throw new IOException("disk gone");
          }

          @Override
          public void close() {}
        }) {
      assertThrows(
          IllegalStateException.class,
          () -> Lexer.v1_0(broken, new TokenNames()),
          "an I/O failure is not a diagnostic about the program");
    }
  }
}
