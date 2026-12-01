module org.printscript.interpreter {
  requires org.printscript.diagnostics;
  requires transitive org.printscript.core;
  requires transitive org.printscript.syntax;

  exports org.printscript.interpreter;
}
