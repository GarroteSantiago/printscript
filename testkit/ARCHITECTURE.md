# Testkit Module

Test fixtures, used only as `testImplementation`.

- `TestSources`: runs the lexer and parsers over a string with any algebra: `statements10/11(source,
  alg)`, plus `tokenNames10/11` and `shown10/11` for the two test algebras below.
- `Show`: prints a parse in a canonical, fully parenthesized form. It is the paper's printing
  operation (§5.1, Fig. 5): a new operation written without touching the language, and open for
  extension (tests subclass it to record spans).
- `TokenNames`: names each token by kind and text.
- `TestConfigs`: ready-made formatter and analyzer configs.

Because every stage is an algebra, a test picks the algebra it is testing and reads its results
directly; no stage needs test-only hooks.
