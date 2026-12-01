# REPL Module

The interactive adapter. Like `cli`, it reaches the language only through `toolchain`, here through
`PrintScript.interactive`, which returns an `InteractiveSession` holding the type checker's scope
and the interpreter's environment between lines.

`Repl.start(args, in, out, err)` reads the version from the arguments (default 1.0) and runs the
loop; `main` calls it with the standard streams. The loop reads one line at a time and submits
everything typed since the last complete statement:

- `NEEDS_MORE_INPUT`: the parser hit the end of input mid-statement; print the continuation prompt.
- A blank line while continuing forces evaluation, reporting the incomplete statement.
- Otherwise every statement that parsed runs, then any syntax error is printed.

Why not one long-lived parser: its one token of lookahead past each statement would make every
prompt and output appear one line late. Re-parsing the buffer from an in-memory reader avoids it;
`ReplTest` keeps a regression test for this.

`readInput` and `readEnv` are not available in a session.
