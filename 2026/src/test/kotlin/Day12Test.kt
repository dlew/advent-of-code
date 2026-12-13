import org.junit.jupiter.api.Test
import utils.getResourceAsString
import kotlin.test.assertEquals

class Day12Test {
  @Test
  fun part1_sample1() {
    assertEquals(40, Day12.part1(getResourceAsString("day12-sample.txt"), 1))
  }

  @Test
  fun part1_sample2() {
    assertEquals(19472200, Day12.part1(getResourceAsString("day12-sample.txt"), 9))
  }

  @Test
  fun part1() {
    assertEquals(845708451568798, Day12.part1(getResourceAsString("day12.txt"), 9))
  }
}