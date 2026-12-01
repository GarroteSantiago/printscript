module org.printscript.cli {
  requires org.printscript.toolchain;
  requires org.printscript.diagnostics;
  requires info.picocli;

  opens org.printscript.cli to
      info.picocli;
}
