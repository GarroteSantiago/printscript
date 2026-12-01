package org.printscript.testkit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class TestSourcesTest {
  @Test
  public void namesTokensUpToTheEndOfInput() {
    assertEquals(
        List.of("LET:let", "IDENTIFIER:x", "EOF"),
        TestSources.tokenNames10("let x"),
        "named tokens end with EOF");
  }

  @Test
  public void version11TokensIncludeTheNewKeywords() {
    assertEquals(
        List.of(
            "CONST:const", "IF:if", "ELSE:else", "BOOLEAN_TYPE:boolean", "BOOLEAN:false", "EOF"),
        TestSources.tokenNames11("const if else boolean false"),
        "1.1 keywords");
  }

  @Test
  public void showsEveryStatementOfA10Program() {
    assertEquals(
        List.of("let x: number = (1 + 2);", "println((x * 3));", "x = (x - (4 / 2));"),
        TestSources.shown10("let x: number = 1 + 2; println(x * 3); x = x - 4 / 2;"),
        "fully parenthesized");
  }

  @Test
  public void showsEveryStatementOfA11Program() {
    assertEquals(
        List.of(
            "const t: string = \"a\";",
            "let b: boolean = true;",
            "if (b) { println(t); } else { }"),
        TestSources.shown11(
            "const t: string = 'a'; let b: boolean = true; if (b) { println(t); } else {}"),
        "1.1 statements");
  }

  @Test
  public void showsEachBuiltinCall() {
    assertEquals(
        List.of(
            "println(1);",
            "let a: number = readInput(\"age\");",
            "let h: string = readEnv(\"HOME\");",
            "f();"),
        TestSources.shown11(
            "println(1); let a: number = readInput('age'); let h: string = readEnv('HOME'); f();"),
        "each builtin is its own algebra method, and other calls stay plain");
  }

  @Test
  public void namesEachBuiltinToken() {
    assertEquals(
        List.of("PRINTLN:println", "READ_INPUT:readInput", "READ_ENV:readEnv", "EOF"),
        TestSources.tokenNames11("println readInput readEnv"),
        "builtin names are token kinds of their own");
  }
}
