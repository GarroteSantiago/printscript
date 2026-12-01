# Lexer Module

`Lexer<T>` is the producer of the token algebra: it scans characters and calls one `TokenAlg10`
method per token instead of building token objects (§3, "the object construction process may also
be parameterized by the factory itself").

- `Lexer.v1_0(reader, TokenAlg10<T>)` knows the 1.0 words (`let`, `number`, `string`).
- `Lexer.v1_1(reader, TokenAlg11<T>)` adds `const`, `if`, `else`, `boolean`, `true`, `false`.

The version is the type of the algebra it accepts: a keyword is a reference to an algebra method,
so a 1.0 lexer can't produce a 1.1 kind. Keyword and punctuation lookup are tables from text to
algebra methods, which is the right tool when the input is text.

Scans lazily from a `Reader`, one token per `next()`. Whitespace and `#` comments become the next
token's trivia; the end of input carries the trailing trivia and repeats if pulled again. The
first character that can't start a token throws a SYNTAX `DiagnosticException`; there is no
recovery.

Tests: `LexerTest`, using `testkit.TokenNames` and a local `Lexemes` algebra.
