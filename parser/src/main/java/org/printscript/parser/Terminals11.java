package org.printscript.parser;

import org.printscript.parser.Terminal.Kind;
import org.printscript.tokens.Lexeme;
import org.printscript.tokens.TokenAlg11;

/** The parser's token algebra for 1.1, extending the 1.0 one with the new kinds (paper §5.2). */
class Terminals11 extends Terminals10 implements TokenAlg11<Terminal> {
  @Override
  public Terminal constKeyword(Lexeme lexeme) {
    return new Terminal(Kind.CONST, lexeme);
  }

  @Override
  public Terminal ifKeyword(Lexeme lexeme) {
    return new Terminal(Kind.IF, lexeme);
  }

  @Override
  public Terminal elseKeyword(Lexeme lexeme) {
    return new Terminal(Kind.ELSE, lexeme);
  }

  @Override
  public Terminal booleanType(Lexeme lexeme) {
    return new Terminal(Kind.BOOLEAN_TYPE, lexeme);
  }

  @Override
  public Terminal readInputName(Lexeme lexeme) {
    return new Terminal(Kind.IDENTIFIER, lexeme, Terminal.Builtin.READ_INPUT);
  }

  @Override
  public Terminal readEnvName(Lexeme lexeme) {
    return new Terminal(Kind.IDENTIFIER, lexeme, Terminal.Builtin.READ_ENV);
  }

  @Override
  public Terminal booleanLiteral(Lexeme lexeme) {
    return new Terminal(Kind.BOOLEAN_LITERAL, lexeme);
  }
}
