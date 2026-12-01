# PrintScript Architecture

This document is the entrypoint for the architecture notes. Start at the [root README](../README.md)
for build/run instructions; come here for the design and the module graph.

PrintScript is a small language core surrounded by replaceable adapters (the CLI and the REPL). The
core is built on **object algebras** (Oliveira & Cook, *Extensibility for the Masses: Practical
Extensibility with Object Algebras*, ECOOP 2012). Every place where a closed set of kinds meets
several operations (token kinds × parsing and formatting, statements × checking and analysis,
core constructs × evaluation) is an algebra interface, and each operation is a class implementing
it. Section and figure numbers below refer to that paper.

## Architecture notes

- [Source](../source/ARCHITECTURE.md) and [Diagnostics](../diagnostics/ARCHITECTURE.md): vocabulary
- [Tokens](../tokens/ARCHITECTURE.md): the token algebra
- [Lexer](../lexer/ARCHITECTURE.md): producer of the token algebra
- [Syntax](../syntax/ARCHITECTURE.md): the language algebra and `Combine`
- [Parser](../parser/ARCHITECTURE.md): producer of the language algebra
- [Core](../core/ARCHITECTURE.md): the typed core algebra
- [Typechecker](../typechecker/ARCHITECTURE.md): language algebra that produces the core
- [Interpreter](../interpreter/ARCHITECTURE.md): core algebra that runs programs
- [Formatter](../formatter/ARCHITECTURE.md): token algebra that formats
- [Analyzer](../analyzer/ARCHITECTURE.md): language algebra that lints
- [Toolchain](../toolchain/ARCHITECTURE.md): composition root and facade
- [CLI](../cli/ARCHITECTURE.md) and [REPL](../repl/ARCHITECTURE.md): adapters
- [Testkit](../testkit/ARCHITECTURE.md): test algebras and fixtures

## Diagrams

Rendered SVGs in [`docs/diagrams`](diagrams), from the outside in:

| | |
|---|---|
| [L0 Context](diagrams/01-l0-context.svg) | who uses PrintScript |
| [L1 Layers](diagrams/02-l1-layers.svg) | the 15 modules in six layers |
| [L2 Modules](diagrams/03-l2-modules.svg) | stages meet only at `tokens`, `syntax` and `core` |
| [L3 Pipeline](diagrams/04-l3-pipeline.svg) | each arrow is an algebra being called |
| [L4 The pattern](diagrams/05-l4-algebras.svg) | interfaces, extension and implementations |
| [L5 One statement](diagrams/06-l5-statement.svg) | `println("n=" + x)`, call by call |
| [Build logic](diagrams/07-build-logic.svg) | the convention plugins in `buildSrc` |
| [Dependencies](diagrams/08-module-deps.svg) | `module-info.java` is the dependency list |
| [Build & ship](diagrams/09-ship.svg) | from commit to release |

## The pattern

An algebra interface has one factory method per kind and a generic result type (§3):

```java
interface ExprAlg10<E> { E numberLiteral(String digits, SourceSpan span); E add(E l, E r, SourceSpan span); … }
```

- A **producer** calls the factory methods instead of constructors: the lexer for tokens, the
  parser for the language, the type checker for the core.
- An **operation** is a class implementing the interface for its own result type: the formatter's
  `FormatTokens11 implements TokenAlg11<FormatToken>`, the checker's `Checker11 implements
  StmtAlg11<Type, Checkable<X>, CheckableStatement<Y>>`.
- A **new operation** is a new class; nothing existing changes (§4, §5.1).
- A **new kind** is a new interface extending the old one (§5.2, Fig. 6): `StmtAlg11 extends
  StmtAlg10`. Old operations keep compiling; operations for the new version must implement the new
  methods, and the compiler lists every one that hasn't.
- **Language versions are interface extension.** A 1.1 parser demands a `StmtAlg11`, so a 1.0
  checker can't be handed a 1.1 program (§5.3). There is no version flag anywhere in the core; the
  only version switch is `LanguageVersion` → pipeline in `toolchain`.

## Pipeline

```text
source ──Lexer──▶ TokenAlg ─┬─▶ Parser ──▶ StmtAlg ──▶ Checker ──▶ CoreAlg ──▶ Eval      (execute)
                            │                    └──▶ Combine(Checker, Analyzer)          (analyze)
                            └─▶ FormatTokens ──▶ PrintScriptFormatter                    (format)
```

Each arrow is "calls the methods of". Everything is pulled one statement at a time: the consumer
calls `next()` on a `StatementStream`, which parses one statement, which pulls tokens from the
lexer. No stage holds the whole program, and the first error stops the stream.

### Dependent operations

Evaluation depends on type checking: `+` joins text or adds numbers depending on types, and
`readInput` converts its answer to the type its context expects. The paper notes that simple
algebras can't express such dependencies (§4) and combines operations with `Combine` (§7.3). Here
the checker is the producer of a second algebra instead: it elaborates the untyped surface language
(`syntax.StmtAlg`) into a typed core (`core.CoreAlg`) whose variants already encode its decisions
(`concatenate` vs `add`, `readInput(prompt, target)`). The interpreter implements the core and
never inspects a type.

### Stored data

Algebras describe construction. Wherever data has to be kept and compared, an operation picks one
concrete representation built through an algebra, as the paper's evaluator does with `Value` (§6.2,
§7.4): the checker's `Type` (built by `Types`), the interpreter's values (any `V` bounded by
`Value11` and built by a `ValueAlg11`; PrintScript ships `RuntimeValue` / `RuntimeValues`), the parser's `Terminal` (built by its own token algebra), the
analyzer's `NamingStyle` (built by `NamingStyles`).

## Module dependency graph

```mermaid
graph TD
    cli --> toolchain
    repl --> toolchain
    toolchain --> lexer & parser & typechecker & interpreter & formatter & analyzer
    lexer --> tokens
    formatter --> tokens
    parser --> tokens & syntax
    typechecker --> syntax & core
    analyzer --> syntax
    interpreter --> core & syntax
    tokens --> source
    syntax --> source
    core --> source
    lexer & parser & typechecker & interpreter & analyzer --> diagnostics
```

Stages never depend on each other: they meet at the algebra interfaces in `tokens`, `syntax` and
`core`. Only `toolchain` connects a producer to an operation.

## Main direction

- Keep the language core independent from interaction layers.
- Process source code statement by statement.
- Use immutable values wherever practical (`Scope`, `RuntimeEnvironment`).
- Surface user-code problems as structured diagnostics.
- Keep side effects behind ports (`OutputPort`, `InputPort`, `EnvironmentPort`).
- A closed set of kinds is an algebra interface; versions extend it.

## Design rules

- The formatter works on tokens and never builds a tree.
- Parser recovery is not part of the design; commands stop at the first syntax error.
- Runtime errors stop execution immediately.
- Variables require explicit type annotations. Numbers use decimal semantics.
- Config files are JSON, read in `toolchain`; `FormatterConfig` and `AnalyzerConfig` are not
  coupled to a file format.
- Builtins are kinds like any other: `println` is a token kind and a method of `ExprAlg10`,
  `readInput` and `readEnv` of `ExprAlg11`. The lexer's keyword table is the one place their
  names are matched, so no operation compares names.
- Equality on kinds is used in one place, by nature: the parser matches grammar terminals (as
  the paper's own `parseExp` does, §3).
