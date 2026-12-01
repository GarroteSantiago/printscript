package org.printscript.repl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.toolchain.InteractiveSession;
import org.printscript.toolchain.InteractiveSession.Outcome;
import org.printscript.toolchain.LanguageVersion;
import org.printscript.toolchain.PrintScript;

/**
 * The interactive adapter: like {@code cli}, it reaches the language only through {@code
 * toolchain}, here through {@link PrintScript#interactive}, which keeps the type and run-time state
 * between lines.
 *
 * <p>It reads one line at a time and submits everything typed since the last complete statement. A
 * single long-lived parser would need one token of lookahead past each statement, so each
 * statement's prompt and output would appear one line late; re-parsing the buffer from an in-memory
 * reader avoids that. Whether the buffer is finished is the parser's call ({@link
 * Outcome#NEEDS_MORE_INPUT}); a blank line while continuing forces evaluation.
 */
public final class Repl {
  private static final String PROMPT = "ps> ";
  private static final String CONTINUATION_PROMPT = "... ";

  private Repl() {}

  /** Starts a REPL on stdin; the optional argument is the language version (default 1.0). */
  public static void main(String[] args) {
    start(args, new InputStreamReader(System.in, StandardCharsets.UTF_8), System.out, System.err);
  }

  /** Reads the version from {@code args} and runs a session, or reports an unknown version. */
  public static void start(String[] args, Reader input, PrintStream out, PrintStream err) {
    LanguageVersion version;
    try {
      version = args.length > 0 ? LanguageVersion.parse(args[0]) : LanguageVersion.V1_0_0;
    } catch (IllegalArgumentException unsupported) {
      err.println(unsupported.getMessage());
      return;
    }
    run(input, version, out, err);
  }

  public static void run(Reader input, LanguageVersion version, PrintStream out, PrintStream err) {
    BufferedReader lineReader = new BufferedReader(input);
    InteractiveSession session = new PrintScript().interactive(version, out::println);
    StringBuilder buffer = new StringBuilder();
    out.print(PROMPT);
    out.flush();
    while (true) {
      String line = readLine(lineReader);
      if (line == null) {
        return;
      }
      boolean continuing = !buffer.isEmpty();
      buffer.append(line).append('\n');
      boolean forceEvaluation = continuing && line.isBlank();
      Outcome outcome =
          session.submit(
              buffer.toString(), forceEvaluation, diagnostic -> err.println(render(diagnostic)));
      if (outcome == Outcome.NEEDS_MORE_INPUT) {
        out.print(CONTINUATION_PROMPT);
        out.flush();
        continue;
      }
      buffer.setLength(0);
      out.print(PROMPT);
      out.flush();
    }
  }

  private static String readLine(BufferedReader reader) {
    try {
      return reader.readLine();
    } catch (IOException exception) {
      throw new UncheckedIOException(exception);
    }
  }

  private static String render(Diagnostic diagnostic) {
    var start = diagnostic.span().start();
    var end = diagnostic.span().end();
    return String.format(
        "%s %s at row %d column %d to row %d column %d: %s",
        diagnostic.severity(),
        diagnostic.phase(),
        start.row(),
        start.column(),
        end.row(),
        end.column(),
        diagnostic.message());
  }
}
