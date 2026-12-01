package org.printscript.syntax;

import java.util.List;
import org.printscript.source.SourceSpan;

/** PrintScript 1.1 adds boolean literals. */
public interface ExprAlg11<E> extends ExprAlg10<E> {
  E booleanLiteral(boolean value, SourceSpan span);

  /** {@code readInput(args)}: reads a line, typed by the context it is used in. */
  E readInput(List<E> arguments, SourceSpan span);

  /** {@code readEnv(args)}: reads an environment variable, typed by its context. */
  E readEnv(List<E> arguments, SourceSpan span);
}
