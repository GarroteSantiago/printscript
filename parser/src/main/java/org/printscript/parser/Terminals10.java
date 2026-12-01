package org.printscript.parser;

import org.printscript.parser.Terminal.Kind;
import org.printscript.tokens.Lexeme;
import org.printscript.tokens.TokenAlg10;

/** The parser's token algebra for 1.0: each token kind becomes the matching grammar terminal. */
class Terminals10 implements TokenAlg10<Terminal> {
  @Override
  public Terminal letKeyword(Lexeme lexeme) {
    return new Terminal(Kind.LET, lexeme);
  }

  @Override
  public Terminal numberType(Lexeme lexeme) {
    return new Terminal(Kind.NUMBER_TYPE, lexeme);
  }

  @Override
  public Terminal stringType(Lexeme lexeme) {
    return new Terminal(Kind.STRING_TYPE, lexeme);
  }

  @Override
  public Terminal identifier(Lexeme lexeme) {
    return new Terminal(Kind.IDENTIFIER, lexeme);
  }

  @Override
  public Terminal printlnName(Lexeme lexeme) {
    return new Terminal(Kind.IDENTIFIER, lexeme, Terminal.Builtin.PRINTLN);
  }

  @Override
  public Terminal numberLiteral(Lexeme lexeme) {
    return new Terminal(Kind.NUMBER_LITERAL, lexeme);
  }

  @Override
  public Terminal stringLiteral(Lexeme lexeme) {
    return new Terminal(Kind.STRING_LITERAL, lexeme);
  }

  @Override
  public Terminal colon(Lexeme lexeme) {
    return new Terminal(Kind.COLON, lexeme);
  }

  @Override
  public Terminal semicolon(Lexeme lexeme) {
    return new Terminal(Kind.SEMICOLON, lexeme);
  }

  @Override
  public Terminal equal(Lexeme lexeme) {
    return new Terminal(Kind.EQUAL, lexeme);
  }

  @Override
  public Terminal plus(Lexeme lexeme) {
    return new Terminal(Kind.PLUS, lexeme);
  }

  @Override
  public Terminal minus(Lexeme lexeme) {
    return new Terminal(Kind.MINUS, lexeme);
  }

  @Override
  public Terminal star(Lexeme lexeme) {
    return new Terminal(Kind.STAR, lexeme);
  }

  @Override
  public Terminal slash(Lexeme lexeme) {
    return new Terminal(Kind.SLASH, lexeme);
  }

  @Override
  public Terminal leftParen(Lexeme lexeme) {
    return new Terminal(Kind.LEFT_PAREN, lexeme);
  }

  @Override
  public Terminal rightParen(Lexeme lexeme) {
    return new Terminal(Kind.RIGHT_PAREN, lexeme);
  }

  @Override
  public Terminal leftBrace(Lexeme lexeme) {
    return new Terminal(Kind.LEFT_BRACE, lexeme);
  }

  @Override
  public Terminal rightBrace(Lexeme lexeme) {
    return new Terminal(Kind.RIGHT_BRACE, lexeme);
  }

  @Override
  public Terminal eof(Lexeme lexeme) {
    return new Terminal(Kind.EOF, lexeme);
  }
}
