# Typechecker Module

Type checking as an algebra over the surface language, and the producer of the core algebra.

- `Checker10<X, Y> implements StmtAlg10<Type, Checkable<X>, CheckableStatement<Y>>` and
  `Checker11<K, X, Y>` extending it. Each method returns an object that, given a `Scope` (and an
  expected type, for expressions), checks its construct and elaborates it by calling a
  `core.CoreAlg`. Checking needs context, so these are the paper's factory-style carriers rather
  than bottom-up folds (§5.1).
- Every type rule lives in the method of the construct it governs: `add` joins text or adds
  numbers, `subtract`/`multiply`/`divide` need two numbers, `ifElse` needs a boolean. A new
  operator is a new syntax method, and the checker stops compiling until it has a rule.
- Each builtin is a method of the syntax algebra: `println` in 1.0; `readInput` and `readEnv` in
  1.1, which take their type from the context and are elaborated with that type as a
  `ValueTypeAlg`. A plain `call` names nothing the version knows, so it is an unknown callable.
- `Type` / `Types`: the checker's stored representation of types, built by the syntax's type
  algebra and convertible to any `ValueTypeAlg11` (§7.4). `unit` is the type of `println(…)`.
- `Scope`: immutable symbol table; a failed statement never produces one.
- `CheckedStatements<Y>`: threads the scope through a statement stream and hands out core
  statements.

The first error throws a SEMANTIC `DiagnosticException`. Blocks check in a scope of their own.

Tests: `CheckerTest`, which elaborates into a printing core (`ShowCore`) to show the checker's
decisions.
