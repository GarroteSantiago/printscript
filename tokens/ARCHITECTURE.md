# Tokens Module

The token kinds of PrintScript as an object algebra interface (Oliveira & Cook, ECOOP 2012, §3).

- `TokenAlg10<T>`: one method per 1.0 token kind (`letKeyword`, `identifier`, `printlnName`,
  `plus`, …, `eof`),
  each taking a `Lexeme` and returning whatever the algebra builds.
- `TokenAlg11<T> extends TokenAlg10<T>`: the 1.1 kinds (`constKeyword`, `ifKeyword`,
  `elseKeyword`, `booleanType`, `booleanLiteral`, `readInputName`, `readEnvName`), added by
  extension (§5.2). Builtin names are kinds of their own, so no consumer compares their text.
- `Lexeme`: what every token has regardless of kind: exact text, value, leading trivia, span.
- `TokenStream<T>`: the pull port; `next()` returns one more token in the algebra's representation.

There is no `TokenType`. The kind of a token is which method the lexer called, so each consumer
decides per kind by implementing that method: the parser builds grammar terminals
(`parser.Terminals11`), the formatter builds tokens that carry their own spacing rules
(`formatter.FormatTokens11`), tests name them (`testkit.TokenNames`).

Adding a token kind means a new method in a new extension interface. Every algebra for the new
version stops compiling until it handles it.
