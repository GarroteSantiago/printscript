module org.printscript.testkit {
  requires transitive org.printscript.lexer;
  requires transitive org.printscript.parser;
  requires transitive org.printscript.analyzer;
  requires transitive org.printscript.formatter;

  exports org.printscript.testkit;
}
