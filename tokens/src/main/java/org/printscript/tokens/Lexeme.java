package org.printscript.tokens;

import org.printscript.source.SourceSpan;

/**
 * What the lexer knows about one token, whatever its kind: the exact source spelling ({@code text},
 * quotes included), the value it denotes ({@code value}, e.g. a string literal without its quotes),
 * the whitespace and comments right before it ({@code trivia}) and where it is.
 *
 * <p>The kind is not a field. It is which {@link TokenAlg10} method the lexer calls with this
 * lexeme, so every consumer decides per kind by implementing that method.
 */
public record Lexeme(String text, String value, String trivia, SourceSpan span) {}
