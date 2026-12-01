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
  final Builtin builtin;

  Terminal(Kind kind, Lexeme lexeme) {
    this(kind, lexeme, Builtin.NONE);
  }

  Terminal(Kind kind, Lexeme lexeme, Builtin builtin) {
    this.kind = kind;
    this.lexeme = lexeme;
    this.builtin = builtin;
  }

  SourceSpan span() {
    return lexeme.span();
  }

  String value() {
    return lexeme.value();
  }

  /**
   * Which builtin an identifier names. A builtin's name is an identifier to the grammar (it can
   * appear wherever a name can), but the token algebra already told the parser which builtin it is,
   * so a call to it is built with that builtin's own algebra method.
   */
  enum Builtin {
    NONE,
    PRINTLN,
    READ_INPUT,
    READ_ENV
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
