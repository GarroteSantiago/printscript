# Analyzer Module

Static analysis as another algebra over the surface language: `Analyzer10 implements
StmtAlg10<Void, Shape, Analysis>` and `Analyzer11` extending it. Adding it touched no other module,
the cheap side of the Expression Problem.

- Each builtin method (`println`, `readInput`) decides whether the config restricts its
  argument; a plain call is never restricted. No rule looks at names.
- `Shape` (expressions) is computed bottom-up, like the paper's internal visitors (§5.1): whether
  the expression is a plain identifier or literal, its span, and every call inside it in source
  order.
- `Analysis` (statements) reports findings for an `AnalyzerConfig` to a `Consumer<Diagnostic>`.
- Naming styles are an algebra too: `NamingAlg<N>` with `NamingStyles` building the stored
  `NamingStyle` (pattern and label).

Rules: declared names must match the configured style; `println` and `readInput` may be limited to
an identifier or literal argument. Findings are ANALYZER errors and stream out without stopping the
run.

`toolchain` runs it together with the checker through `syntax.Combine11` (§7.3), so analysis shares
the checker's parse and only statements that type-check are analyzed.

Tests: `AnalyzerTest`.
