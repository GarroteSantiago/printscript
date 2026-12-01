package org.printscript.syntax;

import org.printscript.source.SourceSpan;

/** A declared or assigned variable name and where it is written. */
public record Name(String value, SourceSpan span) {}
