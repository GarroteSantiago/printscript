package org.printscript.analyzer;

import java.util.function.Consumer;
import org.printscript.diagnostics.Diagnostic;

/**
 * The analyzer's carrier for statements: reports the statement's style and policy findings for a
 * config. Findings stream out one by one; analysis never stops a run.
 */
@FunctionalInterface
public interface Analysis {
  void report(AnalyzerConfig config, Consumer<Diagnostic> findings);
}
