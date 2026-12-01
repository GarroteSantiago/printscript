package org.printscript.parser;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.printscript.diagnostics.Diagnostic;
import org.printscript.diagnostics.DiagnosticCode;
import org.printscript.diagnostics.DiagnosticException;
import org.printscript.diagnostics.Phase;
import org.printscript.parser.Terminal.Kind;
import org.printscript.source.SourceSpan;
import org.printscript.syntax.Name;
import org.printscript.syntax.StatementStream;
import org.printscript.syntax.StmtAlg10;
import org.printscript.tokens.TokenAlg10;
import org.printscript.tokens.TokenStream;

/**
 * Recursive-descent parser for PrintScript 1.0 and the producer of the statement algebra: instead
 * of building a tree it calls {@link StmtAlg10} methods, so the same parse can type-check, analyze
 * or build anything else an algebra describes (Oliveira &amp; Cook, ECOOP 2012, §3: "a similar
 * function could be written to parse expressions"). One statement per {@link #next()}, one token of
 * lookahead, no error recovery: the first syntax error throws a {@link DiagnosticException}.
 *
 * <p>Matching grammar terminals is the one place kinds are compared by equality, because that is
 * what parsing is. Every decision about what a construct means is the algebra's.
 */
public class Parser10<T, E, S> implements StatementStream<S> {
  private final StmtAlg10<T, E, S> alg;
  private final TokenStream<Terminal> tokens;
  private Terminal current;
  private Terminal next;
  private Terminal previous;

  protected Parser10(TokenStream<Terminal> tokens, StmtAlg10<T, E, S> alg) {
    this.alg = alg;
    this.tokens = tokens;
    this.current = tokens.next();
    this.next = tokens.next();
  }

  /**
   * A 1.0 parser. {@code lexer} builds the token stream from the parser's token algebra, which
   * keeps this module independent of the lexer: only the composition root knows both.
   */
  public static <T, E, S> Parser10<T, E, S> v1_0(
      Function<TokenAlg10<Terminal>, TokenStream<Terminal>> lexer, StmtAlg10<T, E, S> alg) {
    return new Parser10<>(lexer.apply(new Terminals10()), alg);
  }

  @Override
  public boolean hasNext() {
    return !check(Kind.EOF);
  }

  @Override
  public S next() {
    if (!hasNext()) {
      throw error(current, "Expected statement");
    }
    return statement().value();
  }

  /** A parsed piece and where it is; the parser tracks spans itself since carriers are opaque. */
  protected record Parsed<X>(X value, SourceSpan span) {}

  /** The shape shared by {@code let} and {@code const} declarations. */
  @FunctionalInterface
  protected interface Declaration<T, E, S> {
    S declare(Name name, T type, Optional<E> initializer, SourceSpan span);
  }

  protected Parsed<S> statement() {
    if (match(Kind.LET)) {
      return declaration(previous, alg::letDeclaration);
    }
    if (check(Kind.IDENTIFIER) && checkNext(Kind.EQUAL)) {
      return assignment();
    }
    Parsed<E> expression = expression();
    Terminal semicolon = consume(Kind.SEMICOLON, "Expected ';' after statement");
    SourceSpan span = spanning(expression.span(), semicolon);
    return new Parsed<>(alg.expressionStatement(expression.value(), span), span);
  }

  protected Parsed<S> declaration(Terminal keyword, Declaration<T, E, S> declare) {
    Terminal name = consume(Kind.IDENTIFIER, "Expected variable name");
    consume(Kind.COLON, "Expected ':' after variable name");
    T type = typeAnnotation();
    Optional<E> initializer = Optional.empty();
    if (match(Kind.EQUAL)) {
      initializer = Optional.of(expression().value());
    }
    Terminal semicolon = consume(Kind.SEMICOLON, "Expected ';' after declaration");
    SourceSpan span = spanning(keyword.span(), semicolon);
    return new Parsed<>(
        declare.declare(new Name(name.value(), name.span()), type, initializer, span), span);
  }

  protected T typeAnnotation() {
    if (match(Kind.NUMBER_TYPE)) {
      return alg.numberType(previous.span());
    }
    if (match(Kind.STRING_TYPE)) {
      return alg.stringType(previous.span());
    }
    throw error(current, "Expected type annotation");
  }

  private Parsed<S> assignment() {
    Terminal name = consume(Kind.IDENTIFIER, "Expected variable name");
    consume(Kind.EQUAL, "Expected '=' after variable name");
    E value = expression().value();
    Terminal semicolon = consume(Kind.SEMICOLON, "Expected ';' after assignment");
    SourceSpan span = spanning(name.span(), semicolon);
    return new Parsed<>(alg.assignment(new Name(name.value(), name.span()), value, span), span);
  }

  protected Parsed<E> expression() {
    return addition();
  }

  private Parsed<E> addition() {
    Parsed<E> expression = multiplication();
    while (match(Kind.PLUS, Kind.MINUS)) {
      boolean plus = previous.kind == Kind.PLUS;
      Parsed<E> right = multiplication();
      SourceSpan span = new SourceSpan(expression.span().start(), right.span().end());
      E value =
          plus
              ? alg.add(expression.value(), right.value(), span)
              : alg.subtract(expression.value(), right.value(), span);
      expression = new Parsed<>(value, span);
    }
    return expression;
  }

  private Parsed<E> multiplication() {
    Parsed<E> expression = primary();
    while (match(Kind.STAR, Kind.SLASH)) {
      boolean star = previous.kind == Kind.STAR;
      Parsed<E> right = primary();
      SourceSpan span = new SourceSpan(expression.span().start(), right.span().end());
      E value =
          star
              ? alg.multiply(expression.value(), right.value(), span)
              : alg.divide(expression.value(), right.value(), span);
      expression = new Parsed<>(value, span);
    }
    return expression;
  }

  protected Parsed<E> primary() {
    if (match(Kind.NUMBER_LITERAL)) {
      return new Parsed<>(alg.numberLiteral(previous.value(), previous.span()), previous.span());
    }
    if (match(Kind.STRING_LITERAL)) {
      return new Parsed<>(alg.stringLiteral(previous.value(), previous.span()), previous.span());
    }
    if (match(Kind.IDENTIFIER)) {
      Terminal identifier = previous;
      if (match(Kind.LEFT_PAREN)) {
        List<E> arguments = new ArrayList<>();
        if (!check(Kind.RIGHT_PAREN)) {
          arguments.add(expression().value());
        }
        Terminal rightParen = consume(Kind.RIGHT_PAREN, "Expected ')' after call arguments");
        SourceSpan span = spanning(identifier.span(), rightParen);
        return new Parsed<>(call(identifier, List.copyOf(arguments), span), span);
      }
      return new Parsed<>(alg.identifier(identifier.value(), identifier.span()), identifier.span());
    }
    throw error(current, "Expected expression");
  }

  /**
   * A call: the callee's builtin method if the token algebra marked it as one, else a plain call.
   */
  protected E call(Terminal callee, List<E> arguments, SourceSpan span) {
    if (callee.builtin == Terminal.Builtin.PRINTLN) {
      return alg.println(arguments, span);
    }
    return alg.call(callee.value(), arguments, span);
  }

  protected Parsed<List<S>> block() {
    Terminal leftBrace = consume(Kind.LEFT_BRACE, "Expected '{' to start block");
    List<S> statements = new ArrayList<>();
    while (!check(Kind.RIGHT_BRACE)) {
      statements.add(statement().value());
    }
    Terminal rightBrace = consume(Kind.RIGHT_BRACE, "Expected '}' to close block");
    return new Parsed<>(List.copyOf(statements), spanning(leftBrace.span(), rightBrace));
  }

  protected static SourceSpan spanning(SourceSpan first, Terminal last) {
    return new SourceSpan(first.start(), last.span().end());
  }

  protected Terminal previous() {
    return previous;
  }

  protected boolean match(Kind... kinds) {
    for (Kind kind : kinds) {
      if (check(kind)) {
        advance();
        return true;
      }
    }
    return false;
  }

  protected Terminal consume(Kind kind, String message) {
    if (check(kind)) {
      return advance();
    }
    throw error(current, message);
  }

  protected boolean check(Kind kind) {
    return current.kind == kind;
  }

  private boolean checkNext(Kind kind) {
    return next.kind == kind;
  }

  private Terminal advance() {
    previous = current;
    current = next;
    next = tokens.next();
    return previous;
  }

  protected DiagnosticException error(String message) {
    return error(current, message);
  }

  private DiagnosticException error(Terminal token, String message) {
    Diagnostic diagnostic = Diagnostic.error(Phase.SYNTAX, message, token.span());
    if (token.kind == Kind.EOF) {
      diagnostic = diagnostic.withCode(DiagnosticCode.UNEXPECTED_END_OF_INPUT);
    }
    return new DiagnosticException(diagnostic);
  }
}
