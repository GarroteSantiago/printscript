package org.printscript.parser;

import org.printscript.source.SourceSpan;
import org.printscript.tokens.Lexeme;

/**
 * A token as the grammar sees it: which terminal it is and its lexeme. Built only by the parser's
 * own token algebra ({@code Terminals10}, {@code Terminals11}), so the lexer hands the parser
 * exactly the representation it needs (paper §4, a retroactive implementation of the token kinds).
 */
public final class Terminal {
  final Kind kind;
  final Lexeme lexeme;

  Terminal(Kind kind, Lexeme lexeme) {
    this.kind = kind;
    this.lexeme = lexeme;
  }

  SourceSpan span() {
    return lexeme.span();
  }

  String value() {
    return lexeme.value();
  }

  /** The terminals of the grammar; matching them is what a recursive-descent parser does. */
  enum Kind {
    LET,
    CONST,
    IF,
    ELSE,
    NUMBER_TYPE,
    STRING_TYPE,
    BOOLEAN_TYPE,
    IDENTIFIER,
    NUMBER_LITERAL,
    STRING_LITERAL,
    BOOLEAN_LITERAL,
    COLON,
    SEMICOLON,
    EQUAL,
    PLUS,
    MINUS,
    STAR,
    SLASH,
    LEFT_PAREN,
    RIGHT_PAREN,
    LEFT_BRACE,
    RIGHT_BRACE,
    EOF
  }
}
