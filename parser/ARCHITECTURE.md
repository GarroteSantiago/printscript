# Parser Module

`Parser10<T, E, S>` and `Parser11<T, E, S>` are recursive-descent parsers and the producers of the
language algebra: they call `syntax.StmtAlg10`/`StmtAlg11` methods instead of building a tree, so
one parse can type-check, analyze, print, or build anything an algebra describes (§3).

- `Parser10.v1_0(lexer, StmtAlg10)` and `Parser11.v1_1(lexer, StmtAlg11)`. `Parser11` extends
  `Parser10` and overrides `statement()`, `typeAnnotation()` and `primary()` for the 1.1 grammar.
- The parser reads tokens built by its own token algebra (`Terminals10`, `Terminals11`) into
  `Terminal` values. The `lexer` argument is a function the composition root supplies, from that
  token algebra to a token stream, so this module doesn't depend on `lexer`.
- Carriers are opaque, so the parser tracks spans itself and passes each construct its span.

One statement per `next()`, one token of lookahead, two precedence levels (`* /` above `+ -`),
left-associative, calls with zero or one argument. No error recovery: the first error throws a
SYNTAX `DiagnosticException`, with `UNEXPECTED_END_OF_INPUT` when it happened at the end, which is
how the REPL knows to ask for more input.

Matching grammar terminals by equality is what a parser does (the paper's `parseExp` compares
strings, §3); every decision about meaning belongs to the algebra.

Tests: `ParserTest`, written against `testkit.Show`.
