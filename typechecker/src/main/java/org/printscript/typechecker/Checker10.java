package org.printscript.typechecker;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.printscript.core.CoreAlg10;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.DiagnosticException;
import org.printscript.diagnostics.Phase;
import org.printscript.source.SourceSpan;
import org.printscript.syntax.Name;
import org.printscript.syntax.StmtAlg10;
import org.printscript.typechecker.Checkable.Typed;
import org.printscript.typechecker.CheckableStatement.Elaborated;
import org.printscript.typechecker.Scope.Symbol;

/**
 * Type checking for PrintScript 1.0 as an algebra over the surface language. Each method returns a
 * {@link Checkable} or {@link CheckableStatement} that, given a scope, checks its construct and
 * elaborates it into the typed core language by calling {@code core}. So the checker is an algebra
 * for the parser and, at the same time, the producer for whatever implements the core (the
 * interpreter, or nothing at all for {@code validate}).
 *
 * <p>Every type rule is the method of the construct it governs. {@code +} is checked in {@link
 * #add}: text on either side joins, two numbers add, anything else is an error. A new operator is a
 * new method in the syntax algebra, and this class stops compiling until it has a rule.
 *
 * <p>The first error throws a SEMANTIC {@link DiagnosticException} and stops the statement.
 */
public class Checker10<X, Y> implements StmtAlg10<Type, Checkable<X>, CheckableStatement<Y>> {
  private static final int BUILTIN_ARITY = 1;

  private final CoreAlg10<X, Y> core;
  private final Types types = new Types();
  private final Map<String, Builtin<X>> builtins = new HashMap<>();

  public Checker10(CoreAlg10<X, Y> core) {
    this.core = core;
    builtins.put(
        "println",
        (name, arguments, scope, expected, span) -> {
          requireArity(name, arguments, span);
          Typed<X> argument = arguments.getFirst().check(scope, Optional.of(Types.STRING));
          return typed(Types.UNIT, core.println(argument.core()));
        });
  }

  /** A builtin's type rule; it elaborates the call or throws. */
  @FunctionalInterface
  protected interface Builtin<X> {
    Typed<X> check(
        String name,
        List<Checkable<X>> arguments,
        Scope scope,
        Optional<Type> expected,
        SourceSpan span);
  }

  /** Makes {@code name} callable; versions add their builtins this way. */
  protected final void builtin(String name, Builtin<X> rule) {
    builtins.put(name, rule);
  }

  // ── types

  @Override
  public Type numberType(SourceSpan span) {
    return types.numberType(span);
  }

  @Override
  public Type stringType(SourceSpan span) {
    return types.stringType(span);
  }

  // ── expressions

  @Override
  public Checkable<X> numberLiteral(String digits, SourceSpan span) {
    return checkable(
        span, (scope, expected) -> typed(Types.NUMBER, core.number(new BigDecimal(digits))));
  }

  @Override
  public Checkable<X> stringLiteral(String value, SourceSpan span) {
    return checkable(span, (scope, expected) -> typed(Types.STRING, core.string(value)));
  }

  @Override
  public Checkable<X> identifier(String name, SourceSpan span) {
    return checkable(
        span,
        (scope, expected) -> {
          Symbol symbol =
              scope
                  .find(name)
                  .orElseThrow(() -> error("Variable '" + name + "' is not declared", span));
          return typed(symbol.type(), core.variable(name, span));
        });
  }

  @Override
  public Checkable<X> add(Checkable<X> left, Checkable<X> right, SourceSpan span) {
    return checkable(
        span,
        (scope, expected) -> {
          Typed<X> l = left.check(scope, Optional.empty());
          Typed<X> r = right.check(scope, Optional.empty());
          if (l.type().equals(Types.STRING) || r.type().equals(Types.STRING)) {
            return typed(Types.STRING, core.concatenate(l.core(), r.core()));
          }
          if (l.type().equals(Types.NUMBER) && r.type().equals(Types.NUMBER)) {
            return typed(Types.NUMBER, core.add(l.core(), r.core(), span));
          }
          throw operatorError("+", l, r, span);
        });
  }

  @Override
  public Checkable<X> subtract(Checkable<X> left, Checkable<X> right, SourceSpan span) {
    return arithmetic("-", left, right, span, core::subtract);
  }

  @Override
  public Checkable<X> multiply(Checkable<X> left, Checkable<X> right, SourceSpan span) {
    return arithmetic("*", left, right, span, core::multiply);
  }

  @Override
  public Checkable<X> divide(Checkable<X> left, Checkable<X> right, SourceSpan span) {
    return arithmetic("/", left, right, span, core::divide);
  }

  /** The core variant an arithmetic operator elaborates to. */
  @FunctionalInterface
  private interface Arithmetic<X> {
    X apply(X left, X right, SourceSpan span);
  }

  private Checkable<X> arithmetic(
      String symbol,
      Checkable<X> left,
      Checkable<X> right,
      SourceSpan span,
      Arithmetic<X> operation) {
    return checkable(
        span,
        (scope, expected) -> {
          Typed<X> l = left.check(scope, Optional.empty());
          Typed<X> r = right.check(scope, Optional.empty());
          if (l.type().equals(Types.NUMBER) && r.type().equals(Types.NUMBER)) {
            return typed(Types.NUMBER, operation.apply(l.core(), r.core(), span));
          }
          throw operatorError(symbol, l, r, span);
        });
  }

  @Override
  public Checkable<X> call(String callee, List<Checkable<X>> arguments, SourceSpan span) {
    return checkable(
        span,
        (scope, expected) -> {
          Builtin<X> rule = builtins.get(callee);
          if (rule == null) {
            throw error("Unknown callable '" + callee + "'", span);
          }
          return rule.check(callee, arguments, scope, expected, span);
        });
  }

  /** Every PrintScript builtin takes exactly one argument. */
  protected static <X> void requireArity(
      String name, List<Checkable<X>> arguments, SourceSpan span) {
    if (arguments.size() != BUILTIN_ARITY) {
      throw error("Callable '" + name + "' expects 1 argument(s)", span);
    }
  }

  // ── statements

  @Override
  public CheckableStatement<Y> letDeclaration(
      Name name, Type type, Optional<Checkable<X>> initializer, SourceSpan span) {
    return declaration(false, name, type, initializer, span);
  }

  protected CheckableStatement<Y> declaration(
      boolean isConst, Name name, Type type, Optional<Checkable<X>> initializer, SourceSpan span) {
    String variable = name.value();
    return scope -> {
      if (scope.find(variable).isPresent()) {
        throw error("Variable '" + variable + "' is already declared", span);
      }
      Scope next = scope.declare(variable, new Symbol(type, !isConst));
      if (initializer.isEmpty()) {
        if (isConst) {
          throw error("const variable '" + variable + "' requires an initializer", span);
        }
        return new Elaborated<>(next, core.define(variable, Optional.empty()));
      }
      Typed<X> value = initializer.get().check(scope, Optional.of(type));
      requireSame(type, value, initializer.get());
      return new Elaborated<>(next, core.define(variable, Optional.of(value.core())));
    };
  }

  @Override
  public CheckableStatement<Y> assignment(Name name, Checkable<X> value, SourceSpan span) {
    String variable = name.value();
    return scope -> {
      Symbol symbol =
          scope
              .find(variable)
              .orElseThrow(() -> error("Variable '" + variable + "' is not declared", span));
      if (!symbol.mutable()) {
        throw error("Cannot assign to const variable '" + variable + "'", span);
      }
      Typed<X> typed = value.check(scope, Optional.of(symbol.type()));
      requireSame(symbol.type(), typed, value);
      return new Elaborated<>(scope, core.assign(variable, typed.core()));
    };
  }

  @Override
  public CheckableStatement<Y> expressionStatement(Checkable<X> expression, SourceSpan span) {
    return scope ->
        new Elaborated<>(scope, core.evaluate(expression.check(scope, Optional.empty()).core()));
  }

  /** Checks a block's statements in a scope of their own and returns their elaborations. */
  protected static <Y> List<Y> block(List<CheckableStatement<Y>> statements, Scope outer) {
    Scope inner = outer;
    List<Y> elaborated = new ArrayList<>();
    for (CheckableStatement<Y> statement : statements) {
      Elaborated<Y> result = statement.check(inner);
      inner = result.scope();
      elaborated.add(result.core());
    }
    return List.copyOf(elaborated);
  }

  // ── helpers

  /** The pieces of a {@link Checkable}: how to check it, and where it is. */
  @FunctionalInterface
  protected interface Check<X> {
    Typed<X> check(Scope scope, Optional<Type> expected);
  }

  protected static <X> Checkable<X> checkable(SourceSpan span, Check<X> check) {
    return new Checkable<>() {
      @Override
      public Typed<X> check(Scope scope, Optional<Type> expected) {
        return check.check(scope, expected);
      }

      @Override
      public SourceSpan span() {
        return span;
      }
    };
  }

  protected static <X> Typed<X> typed(Type type, X core) {
    return new Typed<>(type, core);
  }

  private static <X> void requireSame(Type expected, Typed<X> actual, Checkable<X> where) {
    if (!actual.type().equals(expected)) {
      throw error("Cannot assign " + actual.type() + " to " + expected, where.span());
    }
  }

  private static <X> DiagnosticException operatorError(
      String symbol, Typed<X> left, Typed<X> right, SourceSpan span) {
    return error(
        "Operator '" + symbol + "' cannot be applied to " + left.type() + " and " + right.type(),
        span);
  }

  protected static DiagnosticException error(String message, SourceSpan span) {
    return new DiagnosticException(Diagnostic.error(Phase.SEMANTIC, message, span));
  }
}
