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
}
