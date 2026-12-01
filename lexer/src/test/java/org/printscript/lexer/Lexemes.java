package org.printscript.lexer;

import org.printscript.tokens.Lexeme;
import org.printscript.tokens.TokenAlg10;

/** A token algebra that keeps only the lexeme, for tests about text, trivia and spans. */
final class Lexemes implements TokenAlg10<Lexeme> {
  @Override
  public Lexeme letKeyword(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme numberType(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme stringType(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme identifier(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme printlnName(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme numberLiteral(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme stringLiteral(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme colon(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme semicolon(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme equal(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme plus(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme minus(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme star(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme slash(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme leftParen(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme rightParen(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme leftBrace(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme rightBrace(Lexeme lexeme) {
    return lexeme;
  }

  @Override
  public Lexeme eof(Lexeme lexeme) {
    return lexeme;
  }
}
