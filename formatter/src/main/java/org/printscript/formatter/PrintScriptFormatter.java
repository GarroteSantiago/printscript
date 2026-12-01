package org.printscript.formatter;

import java.io.IOException;
import java.util.Optional;
import org.printscript.tokens.TokenStream;

/**
 * Re-emits every token's text byte for byte and rewrites only the whitespace before it, and only
 * where the config has an opinion. It reads tokens built by a formatting token algebra ({@link
 * FormatTokens10} or {@link FormatTokens11}), so the per-kind spacing decisions live in the algebra
 * and this class only tracks statements, blocks and parentheses. It never builds a tree and never
 * validates, which is why a program with syntax errors can still be formatted.
 */
public final class PrintScriptFormatter {

  public void formatAll(
      TokenStream<FormatToken> tokens, FormatterConfigProvider config, Appendable out)
      throws IOException {
    Session session = new Session(config);
    FormatToken token = tokens.next();
    while (!token.isEnd()) {
      session.format(token, out);
      token = tokens.next();
    }
    out.append(rewriteTrailingTrivia(session.previous, token, config));
  }

  private final class Session {
    private static final int NOT_CLOSED = -1;

    private final FormatterConfigProvider config;
    private FormatToken previous;
    private int depth;
    private boolean inStatement;
    private boolean blockMayEndStatement;
    private boolean lastStatementWasPrintln;
    private boolean currentStatementFollowsPrintln;
    private int statementTokens;
    private boolean expectingPrintlnParen;
    private boolean startsWithPrintlnCall;
    private int parenDepth;
    private int firstCallClosedAt = NOT_CLOSED;

    private Session(FormatterConfigProvider config) {
      this.config = config;
    }

    void format(FormatToken token, Appendable out) throws IOException {
      if (blockMayEndStatement) {
        blockMayEndStatement = false;
        if (!token.isElseKeyword()) {
          endStatement(false);
        }
      }
      if (!inStatement) {
        startStatement();
      }
      if (token.closesBlock()) {
        depth = Math.max(0, depth - 1);
      }
      write(token, out);
      if (token.opensBlock()) {
        depth++;
      }
      trackStatement(token);
      previous = token;
    }

    private void write(FormatToken token, Appendable out) throws IOException {
      String leadingTrivia =
          rewriteLeadingTrivia(previous, token, config, currentStatementFollowsPrintln);
      String trivia = leadingTrivia;
      if (depth > 0 && Spacing.hasLineBreak(trivia)) {
        int indentDepth = depth;
        trivia =
            config
                .blockIndentSpaces()
                .map(spaces -> reindent(leadingTrivia, indentDepth, spaces))
                .orElse(trivia);
      }
      out.append(trivia);
      out.append(token.text());
    }

    private void trackStatement(FormatToken token) {
      if (statementTokens == 0) {
        expectingPrintlnParen = token.isPrintlnName();
      } else if (expectingPrintlnParen) {
        startsWithPrintlnCall = token.opensParen();
        expectingPrintlnParen = false;
      }
      statementTokens++;
      if (token.opensParen()) {
        parenDepth++;
      } else if (token.closesParen()) {
        parenDepth = Math.max(0, parenDepth - 1);
        if (parenDepth == 0 && firstCallClosedAt == NOT_CLOSED) {
          firstCallClosedAt = statementTokens;
        }
      }
      if (depth == 0 && token.isSemicolon()) {
        endStatement(startsWithPrintlnCall && firstCallClosedAt == statementTokens - 1);
      } else if (depth == 0 && token.closesBlock()) {
        blockMayEndStatement = true;
      }
    }

    private void startStatement() {
      inStatement = true;
      currentStatementFollowsPrintln = lastStatementWasPrintln;
    }

    private void endStatement(boolean wasPrintln) {
      lastStatementWasPrintln = wasPrintln;
      inStatement = false;
      statementTokens = 0;
      expectingPrintlnParen = false;
      startsWithPrintlnCall = false;
      parenDepth = 0;
      firstCallClosedAt = NOT_CLOSED;
    }
  }

  private String reindent(String trivia, int depth, int blockIndentSpaces) {
    int lastNewline = trivia.lastIndexOf('\n');
    return trivia.substring(0, lastNewline + 1) + " ".repeat(depth * blockIndentSpaces);
  }

  private String rewriteLeadingTrivia(
      FormatToken previous,
      FormatToken token,
      FormatterConfigProvider config,
      boolean previousStatementIsPrintln) {
    if (previous == null) {
      return token.trivia();
    }
    if (containsComment(token.trivia())) {
      if (previous.isSemicolon()) {
        return config
            .spacesAfterSemicolon()
            .map(spaces -> rewriteWhitespaceBeforeFirstComment(token.trivia(), " ".repeat(spaces)))
            .orElse(token.trivia());
      }
      return token.trivia();
    }
    if (previousStatementIsPrintln && previous.isSemicolon()) {
      Optional<String> blankLines = config.blankLinesAfterPrintln().map(n -> "\n".repeat(n + 1));
      if (blankLines.isPresent()) {
        return blankLines.get();
      }
    }
    return token.ownSpacing(previous, config).orElse(token.trivia());
  }

  private String rewriteTrailingTrivia(
      FormatToken previous, FormatToken eof, FormatterConfigProvider config) {
    if (previous == null || containsComment(eof.trivia())) {
      return eof.trivia();
    }
    if (previous.isSemicolon() && !Spacing.hasLineBreak(eof.trivia())) {
      return config
          .spacesAfterSemicolon()
          .map(spaces -> "\n" + " ".repeat(spaces))
          .orElse(eof.trivia());
    }
    return eof.trivia();
  }

  private boolean containsComment(String trivia) {
    return trivia.indexOf('#') >= 0;
  }

  private String rewriteWhitespaceBeforeFirstComment(String trivia, String replacement) {
    int comment = trivia.indexOf('#');
    if (comment < 0) {
      return trivia;
    }
    return replacement + trivia.substring(comment);
  }
}
