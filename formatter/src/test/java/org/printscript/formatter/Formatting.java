package org.printscript.formatter;

import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import org.printscript.lexer.Lexer;
import org.printscript.tokens.TokenStream;

/** Formats source text with the 1.0 or 1.1 formatting token algebra. */
final class Formatting {
  private Formatting() {}

  static TokenStream<FormatToken> tokens10(String source) {
    return Lexer.v1_0(new StringReader(source), new FormatTokens10());
  }

  static String format(String source, FormatterConfigProvider config) {
    return format(tokens10(source), config);
  }

  static String formatV11(String source, FormatterConfigProvider config) {
    return format(Lexer.v1_1(new StringReader(source), new FormatTokens11()), config);
  }

  private static String format(TokenStream<FormatToken> tokens, FormatterConfigProvider config) {
    StringBuilder out = new StringBuilder();
    try {
      new PrintScriptFormatter().formatAll(tokens, config, out);
    } catch (IOException exception) {
      throw new UncheckedIOException(exception);
    }
    return out.toString();
  }
}
