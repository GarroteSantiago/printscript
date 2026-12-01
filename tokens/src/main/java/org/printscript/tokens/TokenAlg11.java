package org.printscript.tokens;

/**
 * The token kinds PrintScript 1.1 adds, as an extension of {@link TokenAlg10} (paper §5.2: new
 * variants are an extended algebra interface). A 1.0 algebra is not a {@code TokenAlg11}, so a 1.1
 * lexer cannot be given one: the type checker rejects it.
 */
public interface TokenAlg11<T> extends TokenAlg10<T> {
  T constKeyword(Lexeme lexeme);

  T ifKeyword(Lexeme lexeme);

  T elseKeyword(Lexeme lexeme);

  T booleanType(Lexeme lexeme);

  T booleanLiteral(Lexeme lexeme);

  /** The names of the builtins 1.1 adds. */
  T readInputName(Lexeme lexeme);

  T readEnvName(Lexeme lexeme);
}
