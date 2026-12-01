package org.printscript.testkit;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import org.printscript.ast.LegacyAst;
import org.printscript.ast.StatementSource;
import org.printscript.ast.nodes.statements.StatementSyntax;
import org.printscript.lexer.Lexer;
import org.printscript.parser.Parser10;
import org.printscript.parser.Parser11;
import org.printscript.syntax.StatementStream;

/**
 * Test-only helper that centralizes "turn this string into pipeline data" — the {@code new
 * StatementSyntaxReader(new Lexer(new StringReader(source), KeywordTable.v1()))} wiring every test
 * fixture across the repo otherwise needs. This is the one place outside the {@code toolchain}
 * composition root allowed to construct a concrete {@code Lexer}; keep it that way rather than
 * letting a production module depend on {@code lexer} just to build test data.
 */
public final class TestSources {
  private TestSources() {}

  public static StatementSource statementsOf(String source) {
    return adapt(Parser10.v1_0(alg -> Lexer.v1_0(new StringReader(source), alg), new LegacyAst()));
  }

  public static StatementSource statementsOf11(String source) {
    return adapt(Parser11.v1_1(alg -> Lexer.v1_1(new StringReader(source), alg), new LegacyAst()));
  }

  private static StatementSource adapt(StatementStream<StatementSyntax> statements) {
    return new StatementSource() {
      @Override
      public boolean hasNext() {
        return statements.hasNext();
      }

      @Override
      public StatementSyntax next() {
        return statements.next();
      }
    };
  }

  public static List<StatementSyntax> statementListOf(String source) {
    return drain(statementsOf(source));
  }

  public static List<StatementSyntax> statementListOf11(String source) {
    return drain(statementsOf11(source));
  }

  private static List<StatementSyntax> drain(StatementSource statements) {
    List<StatementSyntax> result = new ArrayList<>();
    while (statements.hasNext()) {
      result.add(statements.next());
    }
    return List.copyOf(result);
  }
}
