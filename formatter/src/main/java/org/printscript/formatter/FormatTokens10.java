package org.printscript.formatter;

import static org.printscript.formatter.Spacing.lineBreakAfterSemicolon;
import static org.printscript.formatter.Spacing.singleSpaceOnly;
import static org.printscript.formatter.Spacing.spaces;
import static org.printscript.formatter.Spacing.spacesOrSingle;

import java.util.Optional;
import org.printscript.tokens.Lexeme;
import org.printscript.tokens.TokenAlg10;

/**
 * The formatting token algebra for PrintScript 1.0: one method per token kind, each returning a
 * {@link FormatToken} that carries that kind's spacing rules and roles. Adding a token kind to the
 * language extends {@link TokenAlg10}, and this class (or its 1.1 subclass) stops compiling until
 * the formatter says how the new kind is spaced.
 */
public class FormatTokens10 implements TokenAlg10<FormatToken> {

  /** A kind with no spacing opinion of its own and no role. */
  static FormatToken plain(Lexeme lexeme) {
    return new FormatToken(lexeme);
  }

  /** {@code =} and the arithmetic operators: the same setting on both sides of the token. */
  static FormatToken spacedOnBothSides(
      Lexeme lexeme, java.util.function.Function<FormatterConfigProvider, Optional<Integer>> key) {
    return new FormatToken(lexeme) {
      @Override
      Optional<String> ownSpacing(FormatToken previous, FormatterConfigProvider config) {
        return spacesOrSingle(key.apply(config), config);
      }

      @Override
      Optional<String> spacingAfter(FormatToken next, FormatterConfigProvider config) {
        return spacesOrSingle(key.apply(config), config);
      }
    };
  }

  @Override
  public FormatToken letKeyword(Lexeme lexeme) {
    return plain(lexeme);
  }

  @Override
  public FormatToken numberType(Lexeme lexeme) {
    return plain(lexeme);
  }

  @Override
  public FormatToken stringType(Lexeme lexeme) {
    return plain(lexeme);
  }

  @Override
  public FormatToken identifier(Lexeme lexeme) {
    return plain(lexeme);
  }

  /** {@code println}: the formatter puts the configured blank lines after its statements. */
  @Override
  public FormatToken printlnName(Lexeme lexeme) {
    return new FormatToken(lexeme) {
      @Override
      boolean isPrintlnName() {
        return true;
      }
    };
  }

  @Override
  public FormatToken numberLiteral(Lexeme lexeme) {
    return plain(lexeme);
  }

  @Override
  public FormatToken stringLiteral(Lexeme lexeme) {
    return plain(lexeme);
  }

  @Override
  public FormatToken colon(Lexeme lexeme) {
    return new FormatToken(lexeme) {
      @Override
      Optional<String> ownSpacing(FormatToken previous, FormatterConfigProvider config) {
        return spacesOrSingle(config.spacesBeforeColon(), config);
      }

      @Override
      Optional<String> spacingAfter(FormatToken next, FormatterConfigProvider config) {
        return spacesOrSingle(config.spacesAfterColon(), config);
      }
    };
  }

  @Override
  public FormatToken semicolon(Lexeme lexeme) {
    return new FormatToken(lexeme) {
      @Override
      Optional<String> ownSpacing(FormatToken previous, FormatterConfigProvider config) {
        return spaces(config.spacesBeforeSemicolon());
      }

      @Override
      Optional<String> spacingAfter(FormatToken next, FormatterConfigProvider config) {
        return lineBreakAfterSemicolon(config);
      }

      @Override
      boolean isSemicolon() {
        return true;
      }
    };
  }

  @Override
  public FormatToken equal(Lexeme lexeme) {
    return spacedOnBothSides(lexeme, FormatterConfigProvider::spacesAroundAssignment);
  }

  @Override
  public FormatToken plus(Lexeme lexeme) {
    return spacedOnBothSides(lexeme, FormatterConfigProvider::spacesAroundOperators);
  }

  @Override
  public FormatToken minus(Lexeme lexeme) {
    return spacedOnBothSides(lexeme, FormatterConfigProvider::spacesAroundOperators);
  }

  @Override
  public FormatToken star(Lexeme lexeme) {
    return spacedOnBothSides(lexeme, FormatterConfigProvider::spacesAroundOperators);
  }

  @Override
  public FormatToken slash(Lexeme lexeme) {
    return spacedOnBothSides(lexeme, FormatterConfigProvider::spacesAroundOperators);
  }

  @Override
  public FormatToken leftParen(Lexeme lexeme) {
    return new FormatToken(lexeme) {
      @Override
      Optional<String> ownSpacing(FormatToken previous, FormatterConfigProvider config) {
        return singleSpaceOnly(config);
      }

      @Override
      Optional<String> spacingAfter(FormatToken next, FormatterConfigProvider config) {
        return singleSpaceOnly(config);
      }

      @Override
      boolean opensParen() {
        return true;
      }
    };
  }

  @Override
  public FormatToken rightParen(Lexeme lexeme) {
    return new FormatToken(lexeme) {
      @Override
      Optional<String> ownSpacing(FormatToken previous, FormatterConfigProvider config) {
        return singleSpaceOnly(config);
      }

      @Override
      boolean closesParen() {
        return true;
      }
    };
  }

  @Override
  public FormatToken leftBrace(Lexeme lexeme) {
    return new FormatToken(lexeme) {
      @Override
      boolean opensBlock() {
        return true;
      }
    };
  }

  @Override
  public FormatToken rightBrace(Lexeme lexeme) {
    return new FormatToken(lexeme) {
      @Override
      boolean closesBlock() {
        return true;
      }
    };
  }

  @Override
  public FormatToken eof(Lexeme lexeme) {
    return new FormatToken(lexeme) {
      @Override
      boolean isEnd() {
        return true;
      }
    };
  }
}
