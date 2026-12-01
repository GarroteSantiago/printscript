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
import org.printscript.tokens.TokenStream;

/**
 * Turns source text into pipeline input for tests: tokens built by any token algebra, or statements
 * built by any statement algebra. Every stage under test is an algebra, so a test picks the algebra
 * it is testing and reads the results directly.
 */
public final class TestSources {
  private TestSources() {}

  /** The tokens of a 1.0 program named by {@link TokenNames}, up to and including {@code EOF}. */
  public static List<String> tokenNames10(String source) {
    return untilEof(Lexer.v1_0(new StringReader(source), new TokenNames()));
  }

  /** The tokens of a 1.1 program named by {@link TokenNames}, up to and including {@code EOF}. */
  public static List<String> tokenNames11(String source) {
    return untilEof(Lexer.v1_1(new StringReader(source), new TokenNames()));
  }

  /** Every statement of a 1.0 program, built by {@code alg}. */
  public static <T, E, S> List<S> statements10(String source, StmtAlg10<T, E, S> alg) {
    return drain(Parser10.v1_0(tokens -> Lexer.v1_0(new StringReader(source), tokens), alg));
  }

  /** Every statement of a 1.1 program, built by {@code alg}. */
  public static <T, E, S> List<S> statements11(String source, StmtAlg11<T, E, S> alg) {
    return drain(Parser11.v1_1(tokens -> Lexer.v1_1(new StringReader(source), tokens), alg));
  }

  private static List<String> untilEof(TokenStream<String> tokens) {
    List<String> names = new ArrayList<>();
    String name;
    do {
      name = tokens.next();
      names.add(name);
    } while (!"EOF".equals(name));
    return List.copyOf(names);
  }

  /** The statements of a 1.0 program as printed by {@link Show}. */
  public static List<String> shown10(String source) {
    return statements10(source, new Show());
  }

  /** The statements of a 1.1 program as printed by {@link Show}. */
  public static List<String> shown11(String source) {
    return statements11(source, new Show());
  }

  private static <S> List<S> drain(StatementStream<S> statements) {
    List<S> result = new ArrayList<>();
    while (statements.hasNext()) {
      result.add(statements.next());
    }
    return List.copyOf(result);
  }
}
