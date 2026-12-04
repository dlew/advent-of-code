import org.junit.jupiter.api.Test
import utils.getResourceAsString
import kotlin.test.assertEquals

class Day04Test {
  @Test
  fun part1_sample() {
    assertEquals(3, Day04.part1("rgbrgbrgbr"))
    assertEquals(2, Day04.part1("?rv"))
    assertEquals(5, Day04.part1("o??v???y"))
    assertEquals(4, Day04.part1("??bg?v??"))
    assertEquals(1, Day04.part1("??b?????"))
    assertEquals(1, Day04.part1("???"))
  }

  @Test
  fun part1() {
    assertEquals(7947, Day04.part1(getResourceAsString("day04.txt")))
  }

  @Test
  fun part2_sample() {
    assertEquals(16, Day04.part2(getResourceAsString("day04-sample.txt")))
  }

  @Test
  fun part2() {
    assertEquals(1759, Day04.part2(getResourceAsString("day04.txt")))
  }
}