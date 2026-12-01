# PrintScript

PrintScript is a small statically-typed scripting language, plus a toolchain for it: a lexer,
parser, semantic analyzer, interpreter, source formatter, and static analyzer, wired together
behind a single facade and exposed today through a command-line adapter. Two language versions
exist side by side, `1.0.0` and `1.1.0` (`1.1` adds `const`, `if`/`else`, a `boolean` type, and the
`readInput`/`readEnv` builtins on top of `1.0`) — see [`LanguageVersion`](toolchain/src/main/java/org/printscript/toolchain/LanguageVersion.java).

This is a Gradle multi-module Java project. The build enforces Checkstyle, PMD, Spotless formatting,
and 80% JaCoCo test coverage on every module (see [`justfile`](justfile) and
[`.github/workflows/ci.yml`](.github/workflows/ci.yml)).

## Where to start reading

- **The composition root**: [`toolchain/PrintScript.java`](toolchain/src/main/java/org/printscript/toolchain/PrintScript.java)
  wires a requested `LanguageVersion` into a concrete lexer/parser/semantic/interpreter/formatter/
  analyzer pipeline and exposes `execute`/`format`/`analyze`/`validate`. Nearly every other class in
  the core exists to be selected or called from here.
- **The CLI entry point**: [`cli/App.java`](cli/src/main/java/org/printscript/cli/App.java) — argument
  parsing and I/O wiring around the same four operations.
- **The full architecture write-up, with diagrams**: [`docs/architecture.md`](docs/architecture.md).

## Modules

Each module has its own `ARCHITECTURE.md` — responsibilities, dependencies, design rules, and
pointers to the classes and tests worth reading first. Arrows below are the real Gradle dependency
direction; the full graph (and why `lexer`/`parser` don't depend on each other) is in
[`docs/architecture.md`](docs/architecture.md#module-dependency-graph).

The core is built on object algebras (Oliveira & Cook, ECOOP 2012): every closed set of kinds is
an algebra interface, each operation is a class implementing it, and each language version is an
extension of the previous version's interfaces. See [`docs/architecture.md`](docs/architecture.md).

| Module | Responsibility |
|---|---|
| [`source`](source/ARCHITECTURE.md) | Source-position/span value types. Zero dependencies. |
| [`diagnostics`](diagnostics/ARCHITECTURE.md) | Shared vocabulary for reporting problems in user code (`Diagnostic`, `Severity`, `Phase`, and `DiagnosticException`, the one exception every stage throws). |
| [`tokens`](tokens/ARCHITECTURE.md) | The token algebra (`TokenAlg10`, `TokenAlg11`) and the `TokenStream` port. |
| [`lexer`](lexer/ARCHITECTURE.md) | Scans text and calls the token algebra (`Lexer.v1_0`, `Lexer.v1_1`). |
| [`syntax`](syntax/ARCHITECTURE.md) | The language as a multi-sorted algebra (`StmtAlg10`, `StmtAlg11`) and the `Combine` combinator. |
| [`parser`](parser/ARCHITECTURE.md) | Parses tokens by calling the language algebra (`Parser10`, `Parser11`). |
| [`core`](core/ARCHITECTURE.md) | The typed core algebra (`CoreAlg10`, `CoreAlg11`) the checker produces and the interpreter implements. |
| [`typechecker`](typechecker/ARCHITECTURE.md) | Type checking as a language algebra that elaborates into the core (`Checker10`, `Checker11`). |
| [`interpreter`](interpreter/ARCHITECTURE.md) | Evaluation as a core algebra (`Eval10`, `Eval11`), immutable runtime state. |
| [`formatter`](formatter/ARCHITECTURE.md) | Lossless, trivia-based formatting as a token algebra (`FormatTokens10`, `FormatTokens11`). |
| [`analyzer`](analyzer/ARCHITECTURE.md) | Style and policy checks as a language algebra (`Analyzer10`, `Analyzer11`). |
| [`toolchain`](toolchain/ARCHITECTURE.md) | The composition root and public facade (`PrintScript`), CLI-independent. |
| [`cli`](cli/ARCHITECTURE.md) | The command-line adapter (`App`). |
| [`repl`](repl/ARCHITECTURE.md) | The interactive adapter (`Repl`), over `PrintScript.interactive`. |
| [`testkit`](testkit/ARCHITECTURE.md) | Test algebras (`Show`, `TokenNames`) and fixtures (`TestSources`, `TestConfigs`). |

## Building, testing, running

**Declaring dependencies.** A module's dependencies live only in its `module-info.java`: the
[`org.gradlex.java-module-dependencies`](https://github.com/gradlex-org/java-module-dependencies)
plugin (applied in [`settings.gradle`](settings.gradle)) turns each `requires` into the matching
Gradle dependency (`requires transitive` → `api`, `requires` → `implementation`). To depend on
another module, add a `requires` line — never a `dependencies { }` entry. Versions of external
modules (Jackson, picocli) go in [`gradle/libs.versions.toml`](gradle/libs.versions.toml), keyed by
module name. Test-only dependencies (tests have no `module-info.java`) stay as `testImplementation`
in the module's `build.gradle`. New modules are registered in the `javaModules { }` block of
`settings.gradle`, not with `include(...)`.

Common tasks are wrapped as [`just`](https://github.com/casey/just) recipes (see the
[`justfile`](justfile) for the full list); each just calls `./gradlew` directly if you don't have
`just` installed.

```sh
just build            # compile everything (skip tests/analysis)
just test             # run all tests
just coverage         # run tests + JaCoCo report, enforce the 80% threshold
just lint             # Checkstyle + PMD + Spotless check
just format           # apply Spotless formatting
just check            # everything CI runs, before pushing

# Run the CLI directly:
just run "execute --source=path/to/file.pisp --version=1.0"
just run "format --source=path/to/file.pisp --version=1.0"
just run "analyze --source=path/to/file.pisp --version=1.0 --config=path/to/config.json"
just run "validate --source=path/to/file.pisp --version=1.0"

# Run the interactive REPL (pass "1.1" for v1.1, defaults to v1.0):
./gradlew :repl:run --console=plain -q
./gradlew :repl:run --console=plain -q --args="1.1"
```

`format`/`analyze` take a JSON config file — see
[`JsonPrintScriptConfigReader`](toolchain/src/main/java/org/printscript/toolchain/JsonPrintScriptConfigReader.java)'s
Javadoc for the recognized keys.

## Releasing

Releases are automatic: **merging a PR into `main` releases it**, with the version decided by the
PR title. Titles must be [Conventional Commits](https://www.conventionalcommits.org/) (the
`PR title` check enforces it before merging):

| PR title | Release | Example |
|---|---|---|
| `<type>!: …`, or a `BREAKING CHANGE:` line in the PR body | major | `1.3.0 → 2.0.0` |
| `feat: …` | minor | `1.2.0 → 1.3.0` |
| `fix: …`, `perf: …`, `refactor: …`, `revert: …` | patch | `1.3.0 → 1.3.1` |
| `docs: …`, `test: …`, `ci: …`, `build: …`, `chore: …`, `style: …` | none | — |

On each push to `main` the [release workflow](.github/workflows/release.yml) runs CI on the merge
commit, then tags that commit `vX.Y.Z`, publishes every library module to GitHub Packages, and
creates the GitHub release (notes generated from the merged PRs). The tag is pushed only after
publishing succeeds.

**The version lives only in git tags.** Nothing in the repo stores it: Gradle reads it from git
(see [`build.gradle`](build.gradle)). A commit tagged `v1.3.0` builds as `1.3.0`; any other commit
builds as the next patch snapshot (e.g. `1.3.1-SNAPSHOT`). `./gradlew printVersion` shows it. To
release by hand (normally never needed), tag a commit on `main` and publish it:

```sh
git tag -a v1.3.0 -m "Release v1.3.0" && ./gradlew publish && git push origin v1.3.0
```

## Further reading

- [`docs/architecture.md`](docs/architecture.md) — module dependency graph, pipeline data flow, and
  the recurring visitor-pattern convention used across the core, plus the project's design rules.
- [`docs/findings-review.md`](docs/findings-review.md) — known, not-yet-fixed inconsistencies
  between some modules' `build.gradle`/`module-info.java` descriptors.
