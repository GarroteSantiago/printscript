package org.printscript.syntax;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.printscript.testkit.Show;
import org.printscript.testkit.TestSources;

class CombineTest {
  private static final String PROGRAM_10 =
      "let a: number = 1 + 2 * 3; let b: string = 'x' - y; a = a / 4; f();";
  private static final String PROGRAM_11 =
      "const c: boolean = true; if (c) { println(1); } else { let s: string; }";

  @Test
  public void runsBothAlgebrasOverOneParseOf10() {
    List<Pair<String, String>> both =
        TestSources.statements10(PROGRAM_10, new Combine10<>(new Show(), new Show()));
    List<String> alone = TestSources.shown10(PROGRAM_10);
    assertEquals(
        List.of(alone, alone),
        List.of(both.stream().map(Pair::first).toList(), both.stream().map(Pair::second).toList()),
        "each side is what that algebra builds alone");
  }

  @Test
  public void runsBothAlgebrasOverOneParseOf11() {
    List<Pair<String, String>> both =
        TestSources.statements11(PROGRAM_11, new Combine11<>(new Show(), new Show()));
    List<String> alone = TestSources.shown11(PROGRAM_11);
    assertEquals(
        List.of(alone, alone),
        List.of(both.stream().map(Pair::first).toList(), both.stream().map(Pair::second).toList()),
        "each side is what that algebra builds alone");
  }
}
