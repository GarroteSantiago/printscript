# Toolchain Module

The use-case facade and the composition root: the one place that connects producers to algebras.

`PrintScript` offers `execute`, `format`, `analyze`, `validate` and `interactive`. Every command
returns a `CommandResult` and never lets a `DiagnosticException` escape.

For each `LanguageVersion` (chosen once through its visitor), a private `Language` builds the
pipelines from that version's algebras:

| Command | Pipeline |
|---|---|
| `execute` | `Lexer` → `Parser` → `Checker` → `Eval`, drained by `Interpreter.executeAll` |
| `validate` | the same, without running the statements |
| `analyze` | `Lexer` → `Parser` → `Combine(Checker, Analyzer)`: each statement checked, then analyzed |
| `format` | `Lexer` → `FormatTokens` → `PrintScriptFormatter` |
| `interactive` | an `InteractiveSession` that keeps `Scope` and `RuntimeEnvironment` between submissions |

The 1.0 and 1.1 pipelines differ only in which algebras they name; the types make a mismatched
pipeline (a 1.1 parser feeding a 1.0 checker) impossible to write.

It also owns the I/O ports it exposes to adapters (`InputSource`, `EnvironmentSource`,
`ProgressReporter`) and the JSON config reader (`JsonPrintScriptConfigReader`), which builds the
analyzer's naming style through `NamingStyles`.

Tests: `PrintScriptTest`, `PrintScriptV11Test`, `PrintScriptFormatTest`, `PrintScriptValidateTest`,
`InteractiveSessionTest`, `JsonPrintScriptConfigReaderTest`, `LanguageVersionTest`.
