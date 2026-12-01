package org.printscript.typechecker;

import java.util.List;
import java.util.Optional;
import org.printscript.core.CoreAlg11;
import org.printscript.source.SourceSpan;
import org.printscript.syntax.Name;
import org.printscript.syntax.StmtAlg11;
import org.printscript.typechecker.Checkable.Typed;
import org.printscript.typechecker.CheckableStatement.Elaborated;

/**
 * Type checking for PrintScript 1.1, extending the 1.0 checker (paper §5.2, Fig. 7) with booleans,
 * {@code const}, {@code if}/{@code else} and the builtins {@code readInput} and {@code readEnv},
 * each a method of its own. It elaborates into the 1.1 core, so it demands a {@link CoreAlg11}.
 */
public class Checker11<K, X, Y> extends Checker10<X, Y>
    implements StmtAlg11<Type, Checkable<X>, CheckableStatement<Y>> {
  private final CoreAlg11<K, X, Y> core;

  public Checker11(CoreAlg11<K, X, Y> core) {
    super(core);
    this.core = core;
  }

  @Override
  public Checkable<X> readInput(List<Checkable<X>> arguments, SourceSpan span) {
    return checkable(
        span,
        (scope, expected) ->
            contextual("readInput", arguments, scope, expected, span, core::readInput));
  }

  @Override
  public Checkable<X> readEnv(List<Checkable<X>> arguments, SourceSpan span) {
    return checkable(
        span,
        (scope, expected) ->
            contextual("readEnv", arguments, scope, expected, span, core::readEnv));
  }

  @Override
  public Type booleanType(SourceSpan span) {
    return Types.BOOLEAN;
  }

  @Override
  public Checkable<X> booleanLiteral(boolean value, SourceSpan span) {
    return checkable(span, (scope, expected) -> typed(Types.BOOLEAN, core.bool(value)));
  }

  @Override
  public CheckableStatement<Y> constDeclaration(
      Name name, Type type, Optional<Checkable<X>> initializer, SourceSpan span) {
    return declaration(true, name, type, initializer, span);
  }

  @Override
  public CheckableStatement<Y> ifElse(
      Checkable<X> condition,
      List<CheckableStatement<Y>> thenBranch,
      Optional<List<CheckableStatement<Y>>> elseBranch,
      SourceSpan span) {
    return scope -> {
      Typed<X> test = condition.check(scope, Optional.empty());
      if (!test.type().equals(Types.BOOLEAN)) {
        throw error("if condition must be boolean, got " + test.type(), condition.span());
      }
      List<Y> thenCore = block(thenBranch, scope);
      List<Y> elseCore = elseBranch.map(statements -> block(statements, scope)).orElse(List.of());
      return new Elaborated<>(scope, core.ifElse(test.core(), thenCore, elseCore));
    };
  }

  /**
   * {@code readInput} and {@code readEnv}: one string argument, and a result whose type is the one
   * the context expects, so they may only be used where the context has one.
   */
  private Typed<X> contextual(
      String name,
      List<Checkable<X>> arguments,
      Scope scope,
      Optional<Type> expected,
      SourceSpan span,
      Reader<K, X> reader) {
    requireArity(name, arguments, span);
    Checkable<X> argument = arguments.getFirst();
    Typed<X> text = argument.check(scope, Optional.of(Types.STRING));
    if (!text.type().equals(Types.STRING)) {
      throw error(
          "Callable '" + name + "' expects string but received " + text.type(), argument.span());
    }
    Type target =
        expected.orElseThrow(
            () ->
                error(
                    "'" + name + "' can only be used as a variable initializer or println argument",
                    span));
    return typed(target, reader.read(text.core(), target.in(core), span));
  }

  /** The core variant a contextual builtin elaborates to. */
  @FunctionalInterface
  private interface Reader<K, X> {
    X read(X text, K target, SourceSpan span);
  }
}
