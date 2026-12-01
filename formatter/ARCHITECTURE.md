# Formatter Module

The formatter is a token algebra: `FormatTokens10 implements TokenAlg10<FormatToken>` and
`FormatTokens11 extends FormatTokens10 implements TokenAlg11<FormatToken>`. Each method returns a
`FormatToken` that carries its kind's spacing rules, the paper's retroactive implementation (§4,
Fig. 4): the lexer never learns about formatting.

Two rules decide the whitespace before a token. The token's own rule speaks first (a semicolon's
"spaces before semicolon"); by default it defers to the previous token's rule for what follows it
(an operator's "spaces around operators"). An empty result means no opinion, and the original
trivia is kept. 1.1 refines three kinds: braces get line and indentation rules, and `(` after `if`
always gets one space.

`PrintScriptFormatter.formatAll(TokenStream<FormatToken>, config, out)` re-emits every token's text
byte for byte and tracks statements, block depth and parentheses through the tokens' roles. It
never builds a tree and never validates, so a program with syntax errors still formats.

`FormatterConfig` keeps every rule as an `Optional`: a missing key leaves that whitespace as written.

Tests: `PrintScriptFormatterTest`, `PrintScriptFormatterV11Test`.
