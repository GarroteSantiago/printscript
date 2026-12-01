package org.printscript.tokens;

/**
 * The token kinds of PrintScript 1.0 as an object algebra interface (Oliveira &amp; Cook, ECOOP
 * 2012, §3): one factory method per kind, generic in the result type {@code T}.
 *
 * <p>The lexer is the producer: it scans characters and calls one of these methods per token. Each
 * consumer is an algebra, a class implementing this interface for its own {@code T}: the parser
 * builds grammar terminals, the formatter builds tokens that know their own spacing rules. A new
 * kind is added by extending the interface ({@link TokenAlg11}), never by editing this one, so
 * every existing algebra keeps compiling and every algebra for the new version must handle it.
 */
public interface TokenAlg10<T> {
  T letKeyword(Lexeme lexeme);

  T numberType(Lexeme lexeme);

  T stringType(Lexeme lexeme);

  T identifier(Lexeme lexeme);

  /** The name of the {@code println} builtin, a kind of its own so no consumer compares text. */
  T printlnName(Lexeme lexeme);

  T numberLiteral(Lexeme lexeme);

  T stringLiteral(Lexeme lexeme);

  T colon(Lexeme lexeme);

  T semicolon(Lexeme lexeme);

  T equal(Lexeme lexeme);

  T plus(Lexeme lexeme);

  T minus(Lexeme lexeme);

  T star(Lexeme lexeme);

  T slash(Lexeme lexeme);

  T leftParen(Lexeme lexeme);

  T rightParen(Lexeme lexeme);

  T leftBrace(Lexeme lexeme);

  T rightBrace(Lexeme lexeme);

  /** End of input; its lexeme carries the trailing trivia. Repeats if pulled again. */
  T eof(Lexeme lexeme);
}
