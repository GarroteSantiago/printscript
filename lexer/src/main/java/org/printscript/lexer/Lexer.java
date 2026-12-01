package org.printscript.lexer;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.DiagnosticException;
import org.printscript.diagnostics.Phase;
import org.printscript.source.SourcePosition;
import org.printscript.source.SourceSpan;
import org.printscript.tokens.Lexeme;
import org.printscript.tokens.TokenAlg10;
import org.printscript.tokens.TokenAlg11;
import org.printscript.tokens.TokenStream;

/**
 * Character-level scanner and the producer of the token algebra: instead of building token objects
 * it calls one {@link TokenAlg10} method per token, so the caller decides what a token becomes
 * (paper §3, "the object construction process may also be parameterized by the factory itself").
 *
 * <p>The language version is the algebra's type. {@link #v1_0} accepts any {@link TokenAlg10} and
 * knows only the 1.0 keywords; {@link #v1_1} demands a {@link TokenAlg11} and adds the 1.1 ones. A
 * keyword that maps to a method the algebra doesn't have can't be written down.
 *
 * <p>Scans lazily from a {@link Reader}, one token per {@link #next()}, and fails fast with a
 * SYNTAX {@link DiagnosticException} on the first character it can't start a token with.
 */
public final class Lexer<T> implements TokenStream<T> {
  private static final char NEWLINE = '\n';
  private static final char COMMENT_MARKER = '#';

  private final Reader reader;
  private final TokenAlg10<T> alg;
  private final Map<String, Function<Lexeme, T>> keywords;
  private final Map<Character, Function<Lexeme, T>> punctuation;
  private int currentChar;
  private int row = 1;
  private int column = 1;
  private int offset;
  private SourcePosition lastConsumed = new SourcePosition(1, 1, 0);

  private Lexer(Reader reader, TokenAlg10<T> alg, Map<String, Function<Lexeme, T>> keywords) {
            this.reader = reader;
    this.alg = alg;
    this.keywords = Map.copyOf(keywords);
    this.punctuation = punctuationOf(alg);
    this.currentChar = readRaw();
  }

  /** A PrintScript 1.0 lexer feeding {@code alg}. */
  public static <T> Lexer<T> v1_0(Reader reader, TokenAlg10<T> alg) {
    return new Lexer<>(reader, alg, keywords10(alg));
  }

  /** A PrintScript 1.1 lexer feeding {@code alg}: the 1.0 words plus const, if, else, boolean. */
  public static <T> Lexer<T> v1_1(Reader reader, TokenAlg11<T> alg) {
    Map<String, Function<Lexeme, T>> keywords = keywords10(alg);
    keywords.put("const", alg::constKeyword);
    keywords.put("if", alg::ifKeyword);
    keywords.put("else", alg::elseKeyword);
    keywords.put("boolean", alg::booleanType);
    keywords.put("true", alg::booleanLiteral);
    keywords.put("false", alg::booleanLiteral);
    keywords.put("readInput", alg::readInputName);
    keywords.put("readEnv", alg::readEnvName);
    return new Lexer<>(reader, alg, keywords);
  }

  private static <T> Map<String, Function<Lexeme, T>> keywords10(TokenAlg10<T> alg) {
    Map<String, Function<Lexeme, T>> keywords = new HashMap<>();
    keywords.put("let", alg::letKeyword);
    keywords.put("number", alg::numberType);
    keywords.put("string", alg::stringType);
    keywords.put("println", alg::printlnName);
    return keywords;
  }

  private static <T> Map<Character, Function<Lexeme, T>> punctuationOf(TokenAlg10<T> alg) {
    return Map.ofEntries(
        Map.entry(':', alg::colon),
        Map.entry(';', alg::semicolon),
        Map.entry('=', alg::equal),
        Map.entry('+', alg::plus),
        Map.entry('-', alg::minus),
        Map.entry('*', alg::star),
        Map.entry('/', alg::slash),
        Map.entry('(', alg::leftParen),
        Map.entry(')', alg::rightParen),
        Map.entry('{', alg::leftBrace),
        Map.entry('}', alg::rightBrace));
  }

  @Override
  public T next() {
    String trivia = consumeTrivia();
    if (isAtEnd()) {
      return alg.eof(new Lexeme("", "", trivia, SourceSpan.at(position())));
    }
    SourcePosition start = position();
    char c = advance();
    if (c == '\'' || c == '"') {
      return string(c, trivia, start);
    }
    Function<Lexeme, T> symbol = punctuation.get(c);
    if (symbol != null) {
      String text = String.valueOf(c);
      return symbol.apply(lexeme(text, text, trivia, start));
    }
    if (Character.isDigit(c)) {
      return number(c, trivia, start);
    }
    if (isIdentifierStart(c)) {
      return word(c, trivia, start);
    }
    throw syntaxError("Unexpected character '" + c + "'", start);
  }

  private String consumeTrivia() {
    StringBuilder trivia = new StringBuilder();
    while (!isAtEnd()) {
      char c = peek();
      if (c == ' ' || c == '\r' || c == '\t' || c == NEWLINE) {
        trivia.append(advance());
      } else if (c == COMMENT_MARKER) {
        while (!isAtEnd() && peek() != NEWLINE) {
          trivia.append(advance());
        }
      } else {
        break;
      }
    }
    return trivia.toString();
  }

  private T string(char quote, String trivia, SourcePosition start) {
    StringBuilder text = new StringBuilder().append(quote);
    StringBuilder value = new StringBuilder();
    while (!isAtEnd() && peek() != quote) {
      char c = advance();
      text.append(c);
      value.append(c);
    }
    if (isAtEnd()) {
      throw syntaxError("Unterminated string literal", start);
    }
    text.append(advance());
    return alg.stringLiteral(lexeme(text.toString(), value.toString(), trivia, start));
  }

  private T number(char first, String trivia, SourcePosition start) {
    StringBuilder text = new StringBuilder().append(first);
    while (!isAtEnd() && Character.isDigit(peek())) {
      text.append(advance());
    }
    if (!isAtEnd() && peek() == '.') {
      text.append(advance());
      if (isAtEnd() || !Character.isDigit(peek())) {
        throw syntaxError("Expected digit after decimal point", lastConsumed);
      }
      while (!isAtEnd() && Character.isDigit(peek())) {
        text.append(advance());
      }
    }
    return alg.numberLiteral(lexeme(text.toString(), text.toString(), trivia, start));
  }

  private T word(char first, String trivia, SourcePosition start) {
    StringBuilder text = new StringBuilder().append(first);
    while (!isAtEnd() && isIdentifierPart(peek())) {
      text.append(advance());
    }
    String word = text.toString();
    Lexeme lexeme = lexeme(word, word, trivia, start);
    return keywords.getOrDefault(word, alg::identifier).apply(lexeme);
  }

  private Lexeme lexeme(String text, String value, String trivia, SourcePosition start) {
    return new Lexeme(text, value, trivia, new SourceSpan(start, lastConsumed));
  }

  private char peek() {
    return (char) currentChar;
  }

  private boolean isAtEnd() {
    return currentChar == -1;
  }

  private char advance() {
    SourcePosition before = position();
    char c = (char) currentChar;
    currentChar = readRaw();
    lastConsumed = before;
    offset++;
    if (c == NEWLINE) {
      row++;
      column = 1;
    } else {
      column++;
    }
    return c;
  }

  private int readRaw() {
    try {
      return reader.read();
    } catch (IOException exception) {
      throw new IllegalStateException("Could not read source", exception);
    }
  }

  private SourcePosition position() {
    return new SourcePosition(row, column, offset);
  }

  private DiagnosticException syntaxError(String message, SourcePosition position) {
    return new DiagnosticException(
        Diagnostic.error(Phase.SYNTAX, message, SourceSpan.at(position)));
  }

  private static boolean isIdentifierStart(char c) {
    return Character.isLetter(c) || c == '_';
  }

  private static boolean isIdentifierPart(char c) {
    return Character.isLetterOrDigit(c) || c == '_';
  }
}
