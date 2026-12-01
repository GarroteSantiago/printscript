# Interpreter Module

Evaluation as an algebra over the typed core (`core.CoreAlg`), with an `Evaluator` per expression
and an `Executor` per statement, like the paper's statement factory (§6.2, Fig. 9).

- `Eval10 implements CoreAlg10<Evaluator, Executor>` and `Eval11 extends Eval10 implements
  CoreAlg11<ValueReader, Evaluator, Executor>`.
- Values are built only through a value algebra (`ValueAlg10`/`ValueAlg11`, implemented by
  `RuntimeValues`), never with constructors, which is how the paper makes values extensible
  (§7.4). `RuntimeValue` exposes `show()`, `number()` and `bool()`; like the paper's
  `IntValue.getInt()` the accessors trust the producer, here the type checker.
- `RuntimeEnvironment` is immutable; `ifElse` keeps updates to outer variables and drops the
  block's own declarations.
- Side effects go through `OutputPort`, `InputPort` and `EnvironmentPort`. The one-argument
  `Eval11` constructor wires ports that refuse `readInput`/`readEnv`, which then fail at run time.
- `Interpreter.executeAll` runs a `StatementStream<Executor>`.

Numbers are `BigDecimal`; division uses `DECIMAL128`. Division by zero, a variable without a value,
an unset environment variable and text that doesn't convert are RUNTIME diagnostics.

Tests: `EvalTest` builds programs by calling the algebra directly, as the checker does.
