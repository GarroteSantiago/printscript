# Interpreter Module

Evaluation as an algebra over the typed core (`core.CoreAlg`), with an `Evaluator` per expression
and an `Executor` per statement, like the paper's statement factory (§6.2, Fig. 9).

- `Eval10<V extends Value10, F extends ValueAlg10<V>> implements CoreAlg10<Evaluator<V>,
  Executor<V>>` and `Eval11<V extends Value11, F extends ValueAlg11<V>> extends Eval10<V, F>`:
  the paper's `Eval<A extends IntValue, V extends IntVal<A>>` (§7.4). The evaluator is generic in
  the value representation, bounded by what it needs to ask (`Value10`: `show`, `number`;
  `Value11` adds `bool`), and builds values only through the factory `F`. A new kind of value is a
  new view and factory that extend these; the evaluators don't change. `EvalTest` runs the same
  evaluator over a second representation to show it.
- `RuntimeValue` / `RuntimeValues` are the representation PrintScript ships;
  `Eval10.standard(...)` and `Eval11.standard(...)` build evaluators over it.
- `Environment<V>` is immutable; `ifElse` keeps updates to outer variables and drops the
  block's own declarations.
- Side effects go through `OutputPort`, `InputPort` and `EnvironmentPort`. The one-argument
  `Eval11` constructor wires ports that refuse `readInput`/`readEnv`, which then fail at run time.
- `Interpreter.executeAll` runs a `StatementStream<Executor<V>>`. The facade reports the final
  state as the non-generic `RuntimeEnvironment`.

Numbers are `BigDecimal`; division uses `DECIMAL128`. Division by zero, a variable without a value,
an unset environment variable and text that doesn't convert are RUNTIME diagnostics.

Tests: `EvalTest` builds programs by calling the algebra directly, as the checker does.
