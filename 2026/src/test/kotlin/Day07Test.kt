import org.junit.jupiter.api.Test
import utils.getResourceAsString
import kotlin.test.assertEquals

class Day07Test {
  @Test
  fun part1_sample() {
    assertEquals("10185,13797", Day07.part1(getResourceAsString("day07-sample.txt")))
  }

  @Test
  fun part1() {
    assertEquals("14260,19169", Day07.part1(getResourceAsString("day07.txt")))
  }

  @Test
  fun part2() {
    assertEquals("14150,13947", Day07.part2(getResourceAsString("day07.txt")))
  }
}