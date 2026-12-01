package org.printscript.testkit;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.printscript.source.SourceSpan;
import org.printscript.syntax.Name;
import org.printscript.syntax.StmtAlg11;

/**
 * Prints a parse in a canonical, fully parenthesized form, so a test can see exactly what the
 * parser built. It is the paper's printing operation (Oliveira &amp; Cook, ECOOP 2012, §5.1, Fig.
 * 5): a new operation over the language, written without touching the parser or any other
 * operation. Works for 1.0 programs too, since a 1.1 algebra accepts them (§5.3).
 */
public class Show implements StmtAlg11<String, String, String> {
  @Override
  public String numberType(SourceSpan span) {
    return "number";
  }

  @Override
  public String stringType(SourceSpan span) {
    return "string";
  }

  @Override
  public String booleanType(SourceSpan span) {
    return "boolean";
  }

  @Override
  public String numberLiteral(String digits, SourceSpan span) {
    return digits;
  }

  @Override
  public String stringLiteral(String value, SourceSpan span) {
    return "\"" + value + "\"";
  }

  @Override
  public String booleanLiteral(boolean value, SourceSpan span) {
    return String.valueOf(value);
  }

  @Override
  public String identifier(String name, SourceSpan span) {
    return name;
  }

  @Override
  public String add(String left, String right, SourceSpan span) {
    return "(" + left + " + " + right + ")";
  }

  @Override
  public String subtract(String left, String right, SourceSpan span) {
    return "(" + left + " - " + right + ")";
  }

  @Override
  public String multiply(String left, String right, SourceSpan span) {
    return "(" + left + " * " + right + ")";
  }

  @Override
  public String divide(String left, String right, SourceSpan span) {
    return "(" + left + " / " + right + ")";
  }

  @Override
  public String println(List<String> arguments, SourceSpan span) {
    return call("println", arguments, span);
  }

  @Override
  public String readInput(List<String> arguments, SourceSpan span) {
    return call("readInput", arguments, span);
  }

  @Override
  public String readEnv(List<String> arguments, SourceSpan span) {
    return call("readEnv", arguments, span);
  }

  @Override
  public String call(String callee, List<String> arguments, SourceSpan span) {
    return callee + "(" + String.join(", ", arguments) + ")";
  }

  @Override
  public String letDeclaration(
      Name name, String type, Optional<String> initializer, SourceSpan span) {
    return declaration("let", name, type, initializer);
  }

  @Override
  public String constDeclaration(
      Name name, String type, Optional<String> initializer, SourceSpan span) {
    return declaration("const", name, type, initializer);
  }

  private static String declaration(
      String keyword, Name name, String type, Optional<String> initializer) {
    return keyword
        + " "
        + name.value()
        + ": "
        + type
        + initializer.map(i -> " = " + i).orElse("")
        + ";";
  }

  @Override
  public String assignment(Name name, String value, SourceSpan span) {
    return name.value() + " = " + value + ";";
  }

  @Override
  public String expressionStatement(String expression, SourceSpan span) {
    return expression + ";";
  }

  @Override
  public String ifElse(
      String condition,
      List<String> thenBranch,
      Optional<List<String>> elseBranch,
      SourceSpan span) {
    return "if ("
        + condition
        + ") "
        + block(thenBranch)
        + elseBranch.map(statements -> " else " + block(statements)).orElse("");
  }

  private static String block(List<String> statements) {
    return statements.stream().collect(Collectors.joining(" ", "{ ", " }")).replace("{  }", "{ }");
  }
}
