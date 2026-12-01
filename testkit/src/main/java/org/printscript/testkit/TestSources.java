package org.printscript.testkit;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import org.printscript.lexer.Lexer;
import org.printscript.parser.Parser10;
import org.printscript.parser.Parser11;
import org.printscript.syntax.StatementStream;
import org.printscript.syntax.StmtAlg10;
import org.printscript.syntax.StmtAlg11;
import org.printscript.tokens.TokenAlg10;
import org.printscript.tokens.TokenAlg11;

/**
 * Turns source text into pipeline input for tests: tokens built by any token algebra, or statements
 * built by any statement algebra. Every stage under test is an algebra, so a test picks the algebra
 * it is testing and reads the results directly.
 */
public final class TestSources {
  private TestSources() {}

  /** Every token of a 1.0 program, end-of-input included, built by {@code alg}. */
  public static <T> List<T> tokens10(String source, TokenAlg10<T> alg) {
    Lexer<T> lexer = Lexer.v1_0(new StringReader(source), alg);
    return drainTokens(lexer::next, source);
  }

  /** Every token of a 1.1 program, end-of-input included, built by {@code alg}. */
  public static <T> List<T> tokens11(String source, TokenAlg11<T> alg) {
    Lexer<T> lexer = Lexer.v1_1(new StringReader(source), alg);
    return drainTokens(lexer::next, source);
  }

  /** Every statement of a 1.0 program, built by {@code alg}. */
  public static <T, E, S> List<S> statements10(String source, StmtAlg10<T, E, S> alg) {
    return drain(Parser10.v1_0(tokens -> Lexer.v1_0(new StringReader(source), tokens), alg));
  }

  /** Every statement of a 1.1 program, built by {@code alg}. */
  public static <T, E, S> List<S> statements11(String source, StmtAlg11<T, E, S> alg) {
    return drain(Parser11.v1_1(tokens -> Lexer.v1_1(new StringReader(source), tokens), alg));
  }

  private static <T> List<T> drainTokens(java.util.function.Supplier<T> next, String source) {
    // A program of n characters has at most n tokens plus the end of input.
    List<T> tokens = new ArrayList<>();
    for (int i = 0; i <= source.length(); i++) {
      tokens.add(next.get());
    }
    return List.copyOf(tokens);
  }

  private static <S> List<S> drain(StatementStream<S> statements) {
    List<S> result = new ArrayList<>();
    while (statements.hasNext()) {
      result.add(statements.next());
    }
    return List.copyOf(result);
  }
}
