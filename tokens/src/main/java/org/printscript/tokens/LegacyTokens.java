package org.printscript.tokens;

/**
 * Transitional algebra that builds the old {@link Token} records, so the not-yet-migrated parser
 * can keep reading from the algebra-based lexer. It is the paper's retroactive implementation (§4):
 * the old representation is obtained by instantiating the algebra, with no change to the lexer.
 */
public final class LegacyTokens implements TokenAlg11<Token> {
  private static Token token(TokenType type, Lexeme lexeme) {
    return new Token(type, lexeme.value(), lexeme.text(), lexeme.trivia(), lexeme.span());
  }

  @Override
  public Token letKeyword(Lexeme lexeme) {
    return token(TokenType.LET, lexeme);
  }

  @Override
  public Token numberType(Lexeme lexeme) {
    return token(TokenType.TYPE, lexeme);
  }

  @Override
  public Token stringType(Lexeme lexeme) {
    return token(TokenType.TYPE, lexeme);
  }

  @Override
  public Token identifier(Lexeme lexeme) {
    return token(TokenType.IDENTIFIER, lexeme);
  }

  @Override
  public Token numberLiteral(Lexeme lexeme) {
    return token(TokenType.NUMBER, lexeme);
  }

  @Override
  public Token stringLiteral(Lexeme lexeme) {
    return token(TokenType.STRING, lexeme);
  }

  @Override
  public Token colon(Lexeme lexeme) {
    return token(TokenType.COLON, lexeme);
  }

  @Override
  public Token semicolon(Lexeme lexeme) {
    return token(TokenType.SEMICOLON, lexeme);
  }

  @Override
  public Token equal(Lexeme lexeme) {
    return token(TokenType.EQUAL, lexeme);
  }

  @Override
  public Token plus(Lexeme lexeme) {
    return token(TokenType.PLUS, lexeme);
  }

  @Override
  public Token minus(Lexeme lexeme) {
    return token(TokenType.MINUS, lexeme);
  }

  @Override
  public Token star(Lexeme lexeme) {
    return token(TokenType.STAR, lexeme);
  }

  @Override
  public Token slash(Lexeme lexeme) {
    return token(TokenType.SLASH, lexeme);
  }

  @Override
  public Token leftParen(Lexeme lexeme) {
    return token(TokenType.LEFT_PAREN, lexeme);
  }

  @Override
  public Token rightParen(Lexeme lexeme) {
    return token(TokenType.RIGHT_PAREN, lexeme);
  }

  @Override
  public Token leftBrace(Lexeme lexeme) {
    return token(TokenType.LEFT_BRACE, lexeme);
  }

  @Override
  public Token rightBrace(Lexeme lexeme) {
    return token(TokenType.RIGHT_BRACE, lexeme);
  }

  @Override
  public Token eof(Lexeme lexeme) {
    return token(TokenType.EOF, lexeme);
  }

  @Override
  public Token constKeyword(Lexeme lexeme) {
    return token(TokenType.CONST, lexeme);
  }

  @Override
  public Token ifKeyword(Lexeme lexeme) {
    return token(TokenType.IF, lexeme);
  }

  @Override
  public Token elseKeyword(Lexeme lexeme) {
    return token(TokenType.ELSE, lexeme);
  }

  @Override
  public Token booleanType(Lexeme lexeme) {
    return token(TokenType.TYPE, lexeme);
  }

  @Override
  public Token booleanLiteral(Lexeme lexeme) {
    return token(TokenType.BOOLEAN, lexeme);
  }
}
