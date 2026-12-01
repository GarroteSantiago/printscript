package org.printscript.core;

import java.util.List;
import org.printscript.source.SourceSpan;

/**
 * The typed core of PrintScript 1.1, extending the 1.0 core (paper §5.2) with booleans, {@code
 * if}/{@code else} and the two builtins whose result type comes from context. Those take the target
 * type as a third sort {@code K}, built through {@link ValueTypeAlg11}.
 */
public interface CoreAlg11<K, X, Y> extends CoreAlg10<X, Y>, ValueTypeAlg11<K> {
  X bool(boolean value);

  /** Prompts with the text of {@code prompt} and converts the answer to {@code target}. */
  X readInput(X prompt, K target, SourceSpan span);

  /** Reads the environment variable named by {@code name} and converts it to {@code target}. */
  X readEnv(X name, K target, SourceSpan span);

  /** Runs one branch; declarations inside a branch don't outlive it. */
  Y ifElse(X condition, List<Y> thenBranch, List<Y> elseBranch);
}
