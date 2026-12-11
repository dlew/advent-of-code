import org.junit.jupiter.api.Test
import utils.getResourceAsString
import kotlin.test.assertEquals

class Day10Test {
  @Test
  fun part1_sample1() {
    assertEquals(28, Day10.part1(getResourceAsString("day10-sample1.txt")))
  }

  @Test
  fun part1_sample2() {
    assertEquals(36, Day10.part1(getResourceAsString("day10-sample2.txt")))
  }

  @Test
  fun part1_sample3() {
    assertEquals(48, Day10.part1(getResourceAsString("day10-sample3.txt")))
  }

  @Test
  fun part1() {
    assertEquals(69670379520, Day10.part1(getResourceAsString("day10.txt")))
  }

  @Test
  fun part2_sample1() {
    assertEquals(21, Day10.part2(getResourceAsString("day10-sample1.txt")))
  }

  @Test
  fun part2_sample2() {
    assertEquals(16, Day10.part2(getResourceAsString("day10-sample2.txt")))
  }

  @Test
  fun part2_sample3() {
    assertEquals(34, Day10.part2(getResourceAsString("day10-sample3.txt")))
  }

  @Test
  fun part2() {
    assertEquals(1369728000, Day10.part2(getResourceAsString("day10.txt")))
  }
}