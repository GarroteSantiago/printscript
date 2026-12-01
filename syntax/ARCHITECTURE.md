# Syntax Module

The PrintScript language as a multi-sorted object algebra (§6.1, Fig. 8), plus the combinator
that runs two operations over one parse.

- `TypeAlg10<T>`, `ExprAlg10<E>`, `StmtAlg10<T, E, S>`: type annotations, expressions and
  statements of 1.0. Literal kinds and each binary operator are expression variants of their own
  (`add`, `subtract`, …), and so is each builtin (`println`; `readInput` and `readEnv` in 1.1), so
  an operation decides per operator and per builtin what it means. `call` is left for names that
  aren't builtins of the version.
- `TypeAlg11`, `ExprAlg11`, `StmtAlg11`: 1.1 by extension: `booleanType`, `booleanLiteral`,
  `constDeclaration`, `ifElse`.
- `StatementStream<S>`: the pull port for statements of any representation.
- `Name`: a declared or assigned name and its span.
- `Combine10` / `Combine11` and `Pair`: the paper's `Combine` (§7.3, Fig. 12) for this
  signature. The algebra fields are bounded type parameters, the paper's `GCombine` (§7.4), so the
  1.1 combinator extends the 1.0 one.

The sorts keep the grammar in the types: a statement can't be passed where an expression is
expected. A 1.1 operation accepts 1.0 programs (§5.3); a 1.0 operation can't be given a 1.1
parser.

Implementations: `typechecker.Checker10/11`, `analyzer.Analyzer10/11`, `testkit.Show`.
