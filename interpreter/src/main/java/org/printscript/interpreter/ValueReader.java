package org.printscript.interpreter;

import org.printscript.source.SourceSpan;

/**
 * The interpreter's carrier for value types: converts the text {@code readInput} or {@code readEnv}
 * returned into a value of the type the checker expected, or fails at run time.
 */
@FunctionalInterface
public interface ValueReader {
  RuntimeValue read(String text, SourceSpan span);
}
