package org.printscript.syntax;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.printscript.source.SourceSpan;

/**
 * Runs two PrintScript 1.0 operations over one parse: every construct is built in both algebras and
 * the results are paired. This is the paper's {@code Combine} combinator (Oliveira &amp; Cook,
 * ECOOP 2012, §7.3, Fig. 12), here over the multi-sorted statement algebra, so for example type
 * checking and static analysis share a single pass over the source.
 *
 * <p>The algebra fields are bounded type parameters rather than fixed interfaces, so {@link
 * Combine11} can extend this class and refine them (the paper's {@code GCombine}, §7.4).
 */
public class Combine10<
        T1, E1, S1, T2, E2, S2, V1 extends StmtAlg10<T1, E1, S1>, V2 extends StmtAlg10<T2, E2, S2>>
    implements StmtAlg10<Pair<T1, T2>, Pair<E1, E2>, Pair<S1, S2>> {
  protected final V1 first;
  protected final V2 second;

  public Combine10(V1 first, V2 second) {
    this.first = first;
    this.second = second;
  }

  @Override
  public Pair<T1, T2> numberType(SourceSpan span) {
    return new Pair<>(first.numberType(span), second.numberType(span));
  }

  @Override
  public Pair<T1, T2> stringType(SourceSpan span) {
    return new Pair<>(first.stringType(span), second.stringType(span));
  }

  @Override
  public Pair<E1, E2> numberLiteral(String digits, SourceSpan span) {
    return new Pair<>(first.numberLiteral(digits, span), second.numberLiteral(digits, span));
  }

  @Override
  public Pair<E1, E2> stringLiteral(String value, SourceSpan span) {
    return new Pair<>(first.stringLiteral(value, span), second.stringLiteral(value, span));
  }

  @Override
  public Pair<E1, E2> identifier(String name, SourceSpan span) {
    return new Pair<>(first.identifier(name, span), second.identifier(name, span));
  }

  @Override
  public Pair<E1, E2> add(Pair<E1, E2> left, Pair<E1, E2> right, SourceSpan span) {
    return new Pair<>(
        first.add(left.first(), right.first(), span),
        second.add(left.second(), right.second(), span));
  }

  @Override
  public Pair<E1, E2> subtract(Pair<E1, E2> left, Pair<E1, E2> right, SourceSpan span) {
    return new Pair<>(
        first.subtract(left.first(), right.first(), span),
        second.subtract(left.second(), right.second(), span));
  }

  @Override
  public Pair<E1, E2> multiply(Pair<E1, E2> left, Pair<E1, E2> right, SourceSpan span) {
    return new Pair<>(
        first.multiply(left.first(), right.first(), span),
        second.multiply(left.second(), right.second(), span));
  }

  @Override
  public Pair<E1, E2> divide(Pair<E1, E2> left, Pair<E1, E2> right, SourceSpan span) {
    return new Pair<>(
        first.divide(left.first(), right.first(), span),
        second.divide(left.second(), right.second(), span));
  }

  @Override
  public Pair<E1, E2> println(List<Pair<E1, E2>> arguments, SourceSpan span) {
    return new Pair<>(
        first.println(firsts(arguments), span), second.println(seconds(arguments), span));
  }

  @Override
  public Pair<E1, E2> call(String callee, List<Pair<E1, E2>> arguments, SourceSpan span) {
    return new Pair<>(
        first.call(callee, firsts(arguments), span), second.call(callee, seconds(arguments), span));
  }

  @Override
  public Pair<S1, S2> letDeclaration(
      Name name, Pair<T1, T2> type, Optional<Pair<E1, E2>> initializer, SourceSpan span) {
    return new Pair<>(
        first.letDeclaration(name, type.first(), initializer.map(Pair::first), span),
        second.letDeclaration(name, type.second(), initializer.map(Pair::second), span));
  }

  @Override
  public Pair<S1, S2> assignment(Name name, Pair<E1, E2> value, SourceSpan span) {
    return new Pair<>(
        first.assignment(name, value.first(), span), second.assignment(name, value.second(), span));
  }

  @Override
  public Pair<S1, S2> expressionStatement(Pair<E1, E2> expression, SourceSpan span) {
    return new Pair<>(
        first.expressionStatement(expression.first(), span),
        second.expressionStatement(expression.second(), span));
  }

  protected static <A, B> List<A> firsts(List<Pair<A, B>> pairs) {
    return project(pairs, Pair::first);
  }

  protected static <A, B> List<B> seconds(List<Pair<A, B>> pairs) {
    return project(pairs, Pair::second);
  }

  private static <A, B, R> List<R> project(List<Pair<A, B>> pairs, Function<Pair<A, B>, R> side) {
    List<R> result = new ArrayList<>(pairs.size());
    for (Pair<A, B> pair : pairs) {
      result.add(side.apply(pair));
    }
    return List.copyOf(result);
  }
}
