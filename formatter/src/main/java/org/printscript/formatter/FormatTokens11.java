package org.printscript.formatter;

import static org.printscript.formatter.Spacing.blockContentLine;
import static org.printscript.formatter.Spacing.braceOwnLine;
import static org.printscript.formatter.Spacing.singleSpaceOnly;

import java.util.Optional;
import org.printscript.tokens.Lexeme;
import org.printscript.tokens.TokenAlg11;

/**
 * The formatting token algebra for PrintScript 1.1. It extends the 1.0 algebra (paper §5.2, Fig. 7:
 * an extended factory extends the base one), handles the new kinds, and refines three existing
 * ones: braces get line and indentation rules, and a parenthesis right after {@code if} is always
 * preceded by one space.
 */
public class FormatTokens11 extends FormatTokens10 implements TokenAlg11<FormatToken> {

  @Override
  public FormatToken constKeyword(Lexeme lexeme) {
    return plain(lexeme);
  }

  @Override
  public FormatToken ifKeyword(Lexeme lexeme) {
    return new FormatToken(lexeme) {
      @Override
      boolean isIfKeyword() {
        return true;
      }
    };
  }

  @Override
  public FormatToken elseKeyword(Lexeme lexeme) {
    return new FormatToken(lexeme) {
      @Override
      boolean isElseKeyword() {
        return true;
      }
    };
  }

  @Override
  public FormatToken booleanType(Lexeme lexeme) {
    return plain(lexeme);
  }

  @Override
  public FormatToken booleanLiteral(Lexeme lexeme) {
    return plain(lexeme);
  }

  @Override
  public FormatToken readInputName(Lexeme lexeme) {
    return plain(lexeme);
  }

  @Override
  public FormatToken readEnvName(Lexeme lexeme) {
    return plain(lexeme);
  }

  @Override
  public FormatToken leftParen(Lexeme lexeme) {
    return new FormatToken(lexeme) {
      @Override
      Optional<String> ownSpacing(FormatToken previous, FormatterConfigProvider config) {
        return previous.isIfKeyword() ? Optional.of(" ") : singleSpaceOnly(config);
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
  public FormatToken leftBrace(Lexeme lexeme) {
    return new FormatToken(lexeme) {
      @Override
      Optional<String> ownSpacing(FormatToken previous, FormatterConfigProvider config) {
        return braceOwnLine(config);
      }

      @Override
      Optional<String> spacingAfter(FormatToken next, FormatterConfigProvider config) {
        return blockContentLine(config);
      }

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
      Optional<String> ownSpacing(FormatToken previous, FormatterConfigProvider config) {
        return Optional.of("\n");
      }

      @Override
      Optional<String> spacingAfter(FormatToken next, FormatterConfigProvider config) {
        return blockContentLine(config);
      }

      @Override
      boolean closesBlock() {
        return true;
      }
    };
  }
}
