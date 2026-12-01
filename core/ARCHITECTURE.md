# Core Module

The typed core of PrintScript as an object algebra: what the type checker produces and the
interpreter implements.

- `CoreAlg10<X, Y>`: expressions `X` and statements `Y` of the checked 1.0 language. `+` has two
  variants, `add` for numbers and `concatenate` for text, because the checker has already decided
  which one applies.
- `CoreAlg11<K, X, Y>`: 1.1 adds `bool`, `ifElse`, and `readInput`/`readEnv`, which take the target
  type as a third sort `K`.
- `ValueTypeAlg10<K>` / `ValueTypeAlg11<K>`: value types as an algebra; the interpreter's `K` is a
  `ValueReader` that converts text to a value of that type.

This module is the answer to the paper's "dependent operations" (§4, §7.3): evaluation depends on
type checking, so the checker elaborates into an algebra whose variants carry its results instead
of the interpreter reading a separate semantic model.
