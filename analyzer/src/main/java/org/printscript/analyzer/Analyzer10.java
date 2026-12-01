package org.printscript.analyzer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.Phase;
import org.printscript.source.SourceSpan;
import org.printscript.syntax.Name;
import org.printscript.syntax.StmtAlg10;

/**
 * Static analysis of PrintScript 1.0 as an algebra over the surface language: another operation
 * over the same syntax, added without touching the parser or any other operation (the cheap side of
 * the Expression Problem). It runs alongside the type checker through {@code Combine10}, and only
 * statements that type-check are analyzed.
 *
 * <p>Rules: declared names must match the configured naming style, and {@code println} (and in 1.1
 * {@code readInput}) may be restricted to a plain identifier or literal argument.
 */
public class Analyzer10 implements StmtAlg10<Void, Shape, Analysis> {
  private static final List<Shape.Call> NO_CALLS = List.of();

  @Override
  public Void numberType(SourceSpan span) {
    return null;
  }

  @Override
  public Void stringType(SourceSpan span) {
    return null;
  }

  @Override
  public Shape numberLiteral(String digits, SourceSpan span) {
    return simple(span);
  }

  @Override
  public Shape stringLiteral(String value, SourceSpan span) {
    return simple(span);
  }

  @Override
  public Shape identifier(String name, SourceSpan span) {
    return simple(span);
  }

  @Override
  public Shape add(Shape left, Shape right, SourceSpan span) {
    return compound(span, left, right);
  }

  @Override
  public Shape subtract(Shape left, Shape right, SourceSpan span) {
    return compound(span, left, right);
  }

  @Override
  public Shape multiply(Shape left, Shape right, SourceSpan span) {
    return compound(span, left, right);
  }

  @Override
  public Shape divide(Shape left, Shape right, SourceSpan span) {
    return compound(span, left, right);
  }

  @Override
  public Shape println(List<Shape> arguments, SourceSpan span) {
    return call(
        new Shape.Call("println", arguments, AnalyzerConfig::restrictPrintlnToSimpleArguments),
        span);
  }

  @Override
  public Shape call(String callee, List<Shape> arguments, SourceSpan span) {
    return call(new Shape.Call(callee, arguments, config -> false), span);
  }

  /** A call's shape: the call itself first, then every call inside its arguments. */
  protected static Shape call(Shape.Call call, SourceSpan span) {
    List<Shape.Call> calls = new ArrayList<>();
    calls.add(call);
    call.arguments().forEach(argument -> calls.addAll(argument.calls()));
    return new Shape(false, span, List.copyOf(calls));
  }

  @Override
  public Analysis letDeclaration(
      Name name, Void type, Optional<Shape> initializer, SourceSpan span) {
    return declaration(name, initializer);
  }

  protected Analysis declaration(Name name, Optional<Shape> initializer) {
    return (config, findings) -> {
      if (config.checkIdentifierNaming() && !config.namingStyle().matches(name.value())) {
        findings.accept(
            finding(
                "Identifier '" + name.value() + "' does not match " + config.namingStyle(),
                name.span()));
      }
      initializer.ifPresent(value -> reportCalls(value, config, findings));
    };
  }

  @Override
  public Analysis assignment(Name name, Shape value, SourceSpan span) {
    return (config, findings) -> reportCalls(value, config, findings);
  }

  @Override
  public Analysis expressionStatement(Shape expression, SourceSpan span) {
    return (config, findings) -> reportCalls(expression, config, findings);
  }

  /** Reports every restricted builtin call in {@code expression} whose argument isn't simple. */
  protected static void reportCalls(
      Shape expression, AnalyzerConfig config, Consumer<Diagnostic> findings) {
    for (Shape.Call call : expression.calls()) {
      if (call.restricted().test(config)
          && !call.arguments().isEmpty()
          && !call.arguments().getFirst().simple()) {
        findings.accept(
            finding(
                call.callee() + " argument must be an identifier or literal",
                call.arguments().getFirst().span()));
      }
    }
  }

  protected static Shape simple(SourceSpan span) {
    return new Shape(true, span, NO_CALLS);
  }

  private static Shape compound(SourceSpan span, Shape left, Shape right) {
    List<Shape.Call> calls = new ArrayList<>(left.calls());
    calls.addAll(right.calls());
    return new Shape(false, span, List.copyOf(calls));
  }

  private static Diagnostic finding(String message, SourceSpan span) {
    return Diagnostic.error(Phase.ANALYZER, message, span);
  }
}
