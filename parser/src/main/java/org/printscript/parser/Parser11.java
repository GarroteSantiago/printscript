package org.printscript.parser;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.printscript.parser.Terminal.Kind;
import org.printscript.source.SourceSpan;
import org.printscript.syntax.StmtAlg11;
import org.printscript.tokens.TokenAlg11;
import org.printscript.tokens.TokenStream;

/**
 * The PrintScript 1.1 parser: the 1.0 grammar plus {@code const}, {@code if}/{@code else}, the
 * {@code boolean} type and boolean literals. It extends the 1.0 parser and demands a {@link
 * StmtAlg11}, so the new constructs can only be built by an algebra that knows them.
 */
public class Parser11<T, E, S> extends Parser10<T, E, S> {
  private final StmtAlg11<T, E, S> alg;

  protected Parser11(TokenStream<Terminal> tokens, StmtAlg11<T, E, S> alg) {
    super(tokens, alg);
    this.alg = alg;
  }

  /** A 1.1 parser; see {@link Parser10#v1_0} for the role of {@code lexer}. */
  public static <T, E, S> Parser11<T, E, S> v1_1(
      Function<TokenAlg11<Terminal>, TokenStream<Terminal>> lexer, StmtAlg11<T, E, S> alg) {
    return new Parser11<>(lexer.apply(new Terminals11()), alg);
  }

  @Override
  protected Parsed<S> statement() {
    if (match(Kind.CONST)) {
      return declaration(previous(), alg::constDeclaration);
    }
    if (match(Kind.IF)) {
      return ifStatement(previous());
    }
    return super.statement();
  }

  private Parsed<S> ifStatement(Terminal ifKeyword) {
    consume(Kind.LEFT_PAREN, "Expected '(' after 'if'");
    E condition = expression().value();
    consume(Kind.RIGHT_PAREN, "Expected ')' after if condition");
    Parsed<List<S>> thenBranch = block();
    Optional<Parsed<List<S>>> elseBranch = Optional.empty();
    if (match(Kind.ELSE)) {
      elseBranch = Optional.of(block());
    }
    SourceSpan last = elseBranch.orElse(thenBranch).span();
    SourceSpan span = new SourceSpan(ifKeyword.span().start(), last.end());
    return new Parsed<>(
        alg.ifElse(condition, thenBranch.value(), elseBranch.map(Parsed::value), span), span);
  }

  @Override
  protected E call(Terminal callee, List<E> arguments, SourceSpan span) {
    return switch (callee.builtin) {
      case READ_INPUT -> alg.readInput(arguments, span);
      case READ_ENV -> alg.readEnv(arguments, span);
      default -> super.call(callee, arguments, span);
    };
  }

  @Override
  protected T typeAnnotation() {
    if (match(Kind.BOOLEAN_TYPE)) {
      return alg.booleanType(previous().span());
    }
    return super.typeAnnotation();
  }

  @Override
  protected Parsed<E> primary() {
    if (match(Kind.BOOLEAN_LITERAL)) {
      Terminal literal = previous();
      return new Parsed<>(
          alg.booleanLiteral("true".equals(literal.value()), literal.span()), literal.span());
    }
    return super.primary();
  }
}
