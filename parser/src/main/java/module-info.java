module org.printscript.parser {
  requires org.printscript.diagnostics;
  requires org.printscript.source;
  requires transitive org.printscript.syntax;
  requires transitive org.printscript.tokens;

  exports org.printscript.parser;
}
