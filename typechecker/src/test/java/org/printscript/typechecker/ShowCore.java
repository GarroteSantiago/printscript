package org.printscript.typechecker;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.printscript.core.CoreAlg11;
import org.printscript.source.SourceSpan;

/** Prints the typed core a program elaborates to, so tests can see what the checker decided. */
final class ShowCore implements CoreAlg11<String, String, String> {
  @Override
  public String numberType() {
    return "number";
  }

  @Override
  public String stringType() {
    return "string";
  }

  @Override
  public String booleanType() {
    return "boolean";
  }

  @Override
  public String number(BigDecimal value) {
    return value.toPlainString();
  }

  @Override
  public String string(String value) {
    return "\"" + value + "\"";
  }

  @Override
  public String bool(boolean value) {
    return String.valueOf(value);
  }

  @Override
  public String variable(String name, SourceSpan span) {
    return name;
  }

  @Override
  public String add(String left, String right, SourceSpan span) {
    return "add(" + left + ", " + right + ")";
  }

  @Override
  public String subtract(String left, String right, SourceSpan span) {
    return "subtract(" + left + ", " + right + ")";
  }

  @Override
  public String multiply(String left, String right, SourceSpan span) {
    return "multiply(" + left + ", " + right + ")";
  }

  @Override
  public String divide(String left, String right, SourceSpan span) {
    return "divide(" + left + ", " + right + ")";
  }

  @Override
  public String concatenate(String left, String right) {
    return "concatenate(" + left + ", " + right + ")";
  }

  @Override
  public String println(String argument) {
    return "println(" + argument + ")";
  }

  @Override
  public String readInput(String prompt, String target, SourceSpan span) {
    return "readInput(" + prompt + " as " + target + ")";
  }

  @Override
  public String readEnv(String name, String target, SourceSpan span) {
    return "readEnv(" + name + " as " + target + ")";
  }

  @Override
  public String define(String name, Optional<String> initializer) {
    return "define " + name + initializer.map(value -> " = " + value).orElse("");
  }

  @Override
  public String assign(String name, String value) {
    return "assign " + name + " = " + value;
  }

  @Override
  public String evaluate(String expression) {
    return "evaluate " + expression;
  }

  @Override
  public String ifElse(String condition, List<String> thenBranch, List<String> elseBranch) {
    return "if " + condition + " then " + thenBranch + " else " + elseBranch;
  }
}
