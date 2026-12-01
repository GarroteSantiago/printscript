package org.printscript.testkit;

import org.printscript.tokens.Lexeme;
import org.printscript.tokens.TokenAlg11;

/**
 * Names each token by its kind and text, as {@code KIND:text}, with {@code EOF} for the end of
 * input. A token algebra for tests that want to see what the lexer recognized.
 */
public final class TokenNames implements TokenAlg11<String> {
  private static String name(String kind, Lexeme lexeme) {
    return kind + ":" + lexeme.text();
  }

  @Override
  public String letKeyword(Lexeme lexeme) {
    return name("LET", lexeme);
  }

  @Override
  public String numberType(Lexeme lexeme) {
    return name("NUMBER_TYPE", lexeme);
  }

  @Override
  public String stringType(Lexeme lexeme) {
    return name("STRING_TYPE", lexeme);
  }

  @Override
  public String identifier(Lexeme lexeme) {
    return name("IDENTIFIER", lexeme);
  }

  @Override
  public String printlnName(Lexeme lexeme) {
    return name("PRINTLN", lexeme);
  }

  @Override
  public String numberLiteral(Lexeme lexeme) {
    return name("NUMBER", lexeme);
  }

  @Override
  public String stringLiteral(Lexeme lexeme) {
    return name("STRING", lexeme);
  }

  @Override
  public String colon(Lexeme lexeme) {
    return name("COLON", lexeme);
  }

  @Override
  public String semicolon(Lexeme lexeme) {
    return name("SEMICOLON", lexeme);
  }

  @Override
  public String equal(Lexeme lexeme) {
    return name("EQUAL", lexeme);
  }

  @Override
  public String plus(Lexeme lexeme) {
    return name("PLUS", lexeme);
  }

  @Override
  public String minus(Lexeme lexeme) {
    return name("MINUS", lexeme);
  }

  @Override
  public String star(Lexeme lexeme) {
    return name("STAR", lexeme);
  }

  @Override
  public String slash(Lexeme lexeme) {
    return name("SLASH", lexeme);
  }

  @Override
  public String leftParen(Lexeme lexeme) {
    return name("LEFT_PAREN", lexeme);
  }

  @Override
  public String rightParen(Lexeme lexeme) {
    return name("RIGHT_PAREN", lexeme);
  }

  @Override
  public String leftBrace(Lexeme lexeme) {
    return name("LEFT_BRACE", lexeme);
  }

  @Override
  public String rightBrace(Lexeme lexeme) {
    return name("RIGHT_BRACE", lexeme);
  }

  @Override
  public String eof(Lexeme lexeme) {
    return "EOF";
  }

  @Override
  public String constKeyword(Lexeme lexeme) {
    return name("CONST", lexeme);
  }

  @Override
  public String ifKeyword(Lexeme lexeme) {
    return name("IF", lexeme);
  }

  @Override
  public String elseKeyword(Lexeme lexeme) {
    return name("ELSE", lexeme);
  }

  @Override
  public String booleanType(Lexeme lexeme) {
    return name("BOOLEAN_TYPE", lexeme);
  }

  @Override
  public String readInputName(Lexeme lexeme) {
    return name("READ_INPUT", lexeme);
  }

  @Override
  public String readEnvName(Lexeme lexeme) {
    return name("READ_ENV", lexeme);
  }

  @Override
  public String booleanLiteral(Lexeme lexeme) {
    return name("BOOLEAN", lexeme);
  }
}
