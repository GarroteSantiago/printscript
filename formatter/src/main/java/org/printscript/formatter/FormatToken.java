package org.printscript.formatter;

import java.util.Optional;
import org.printscript.tokens.Lexeme;

/**
 * A token as the formatter sees it: its lexeme plus the spacing rules its kind contributes. Built
 * only by a formatting token algebra ({@link FormatTokens10}, {@link FormatTokens11}), one subclass
 * per kind, which is the paper's retroactive interface implementation (§4, Fig. 4): the lexer never
 * learns about formatting.
 *
 * <p>Two rules decide the whitespace before a token. A token's {@link #ownSpacing} speaks first
 * (for example a semicolon's "spaces before semicolon"); by default it defers to the previous
 * token's {@link #spacingAfter} (for example an operator's "spaces around operators"). An empty
 * result means "no opinion": the formatter keeps the trivia as written.
 *
 * <p>The {@code is…} and {@code opens…}/{@code closes…} roles let the formatter track statements,
 * blocks and parentheses. They default to false and each kind overrides only its own.
 */
public abstract class FormatToken {
  private final Lexeme lexeme;

  FormatToken(Lexeme lexeme) {
    this.lexeme = lexeme;
  }

  final String text() {
    return lexeme.text();
  }

  final String trivia() {
    return lexeme.trivia();
  }

  final String value() {
    return lexeme.value();
  }

  Optional<String> ownSpacing(FormatToken previous, FormatterConfigProvider config) {
    return previous.spacingAfter(this, config);
  }

  Optional<String> spacingAfter(FormatToken next, FormatterConfigProvider config) {
    return Optional.of(Spacing.hasLineBreak(next.trivia()) ? next.trivia() : " ");
  }

  boolean isSemicolon() {
    return false;
  }

  boolean isIfKeyword() {
    return false;
  }

  boolean isElseKeyword() {
    return false;
  }

  boolean isPrintlnName() {
    return false;
  }

  boolean opensBlock() {
    return false;
  }

  boolean closesBlock() {
    return false;
  }

  boolean opensParen() {
    return false;
  }

  boolean closesParen() {
    return false;
  }

  boolean isEnd() {
    return false;
  }
}
