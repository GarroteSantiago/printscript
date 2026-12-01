package org.printscript.formatter;

import java.util.Optional;

/** The whitespace strings the formatting rules are made of, each read from the config. */
final class Spacing {
  private Spacing() {}

  static Optional<String> spaces(Optional<Integer> count) {
    return count.map(" "::repeat);
  }

  /** The specific setting if present, else a single space when every token must be separated. */
  static Optional<String> spacesOrSingle(
      Optional<Integer> specific, FormatterConfigProvider config) {
    return specific.isPresent() ? spaces(specific) : singleSpaceOnly(config);
  }

  static Optional<String> singleSpaceOnly(FormatterConfigProvider config) {
    return Boolean.TRUE.equals(config.mandatorySingleSpaceSeparation().orElse(false))
        ? Optional.of(" ")
        : Optional.empty();
  }

  static Optional<String> lineBreakAfterSemicolon(FormatterConfigProvider config) {
    if (config.spacesAfterSemicolon().isPresent()) {
      return spaces(config.spacesAfterSemicolon()).map(spaces -> "\n" + spaces);
    }
    return Boolean.TRUE.equals(config.mandatoryLineBreakAfterStatement().orElse(false))
        ? Optional.of("\n")
        : Optional.empty();
  }

  static Optional<String> braceOwnLine(FormatterConfigProvider config) {
    return config.ifBraceOnSameLine().map(sameLine -> sameLine ? " " : "\n");
  }

  static Optional<String> blockContentLine(FormatterConfigProvider config) {
    return config.blockIndentSpaces().isPresent() ? Optional.of("\n") : Optional.empty();
  }

  static boolean hasLineBreak(String trivia) {
    return trivia.indexOf('\n') >= 0;
  }
}
