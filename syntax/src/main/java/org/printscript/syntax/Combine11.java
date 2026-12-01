package org.printscript.syntax;

import java.util.List;
import java.util.Optional;
import org.printscript.source.SourceSpan;

/**
 * {@link Combine10} for PrintScript 1.1: it inherits every 1.0 case and adds the 1.1 ones, which is
 * possible because the parent's algebra bounds can be refined (paper §7.4, {@code GCombine}).
 */
public class Combine11<
        T1, E1, S1, T2, E2, S2, V1 extends StmtAlg11<T1, E1, S1>, V2 extends StmtAlg11<T2, E2, S2>>
    extends Combine10<T1, E1, S1, T2, E2, S2, V1, V2>
    implements StmtAlg11<Pair<T1, T2>, Pair<E1, E2>, Pair<S1, S2>> {

  public Combine11(V1 first, V2 second) {
    super(first, second);
  }

  @Override
  public Pair<T1, T2> booleanType(SourceSpan span) {
    return new Pair<>(first.booleanType(span), second.booleanType(span));
  }

  @Override
  public Pair<E1, E2> booleanLiteral(boolean value, SourceSpan span) {
    return new Pair<>(first.booleanLiteral(value, span), second.booleanLiteral(value, span));
  }

  @Override
  public Pair<E1, E2> readInput(List<Pair<E1, E2>> arguments, SourceSpan span) {
    return new Pair<>(
        first.readInput(firsts(arguments), span), second.readInput(seconds(arguments), span));
  }

  @Override
  public Pair<E1, E2> readEnv(List<Pair<E1, E2>> arguments, SourceSpan span) {
    return new Pair<>(
        first.readEnv(firsts(arguments), span), second.readEnv(seconds(arguments), span));
  }

  @Override
  public Pair<S1, S2> constDeclaration(
      Name name, Pair<T1, T2> type, Optional<Pair<E1, E2>> initializer, SourceSpan span) {
    return new Pair<>(
        first.constDeclaration(name, type.first(), initializer.map(Pair::first), span),
        second.constDeclaration(name, type.second(), initializer.map(Pair::second), span));
  }

  @Override
  public Pair<S1, S2> ifElse(
      Pair<E1, E2> condition,
      List<Pair<S1, S2>> thenBranch,
      Optional<List<Pair<S1, S2>>> elseBranch,
      SourceSpan span) {
    return new Pair<>(
        first.ifElse(
            condition.first(), firsts(thenBranch), elseBranch.map(Combine10::firsts), span),
        second.ifElse(
            condition.second(), seconds(thenBranch), elseBranch.map(Combine10::seconds), span));
  }
}
