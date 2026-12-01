package org.printscript.core;

import java.math.BigDecimal;
import java.util.Optional;
import org.printscript.source.SourceSpan;

/**
 * The typed core of PrintScript 1.0 as a multi-sorted object algebra interface, with expressions
 * {@code X} and statements {@code Y}. The type checker is the producer: it reads the untyped
 * surface language ({@code syntax.StmtAlg10}) and calls this algebra only with programs that type
 * check, choosing the variant by type. That is why there is a separate {@link #concatenate} and
 * {@link #add}: whether {@code +} joins text or adds numbers is decided once, at check time, and
 * the interpreter that implements this algebra never asks.
 *
 * <p>This is the "dependent operations" case of Oliveira &amp; Cook (ECOOP 2012, §4, §7.3):
 * evaluation depends on the checker's results. Instead of pairing the two, the checker elaborates
 * into an algebra whose variants already encode those results.
 */
public interface CoreAlg10<X, Y> {
  X number(BigDecimal value);

  X string(String value);

  /** Reads a variable; fails at run time if it was declared but never given a value. */
  X variable(String name, SourceSpan span);

  X add(X left, X right, SourceSpan span);

  X subtract(X left, X right, SourceSpan span);

  X multiply(X left, X right, SourceSpan span);

  /** Fails at run time on division by zero. */
  X divide(X left, X right, SourceSpan span);

  /** Joins the text of two values of any type; the checker uses it for {@code +} on strings. */
  X concatenate(X left, X right);

  /** Prints the text of a value of any type and evaluates to the unit value. */
  X println(X argument);

  /** Declares a variable, giving it a value when there is an initializer. */
  Y define(String name, Optional<X> initializer);

  Y assign(String name, X value);

  Y evaluate(X expression);
}
