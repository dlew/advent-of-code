import org.junit.jupiter.api.Test
import utils.getResourceAsString
import kotlin.test.assertEquals

class Day09Test {
  @Test
  fun part1_sample1() {
    assertEquals(50104, Day09.part1(getResourceAsString("day09-sample1.txt")))
  }

  @Test
  fun part1_sample2() {
    assertEquals(1853455, Day09.part1(getResourceAsString("day09-sample2.txt")))
  }

  @Test
  fun part1_sample3() {
    assertEquals(290521, Day09.part1(getResourceAsString("day09-sample3.txt")))
  }

  @Test
  fun part1() {
    assertEquals(7972978718, Day09.part1(getResourceAsString("day09.txt")))
  }

  @Test
  fun part2_sample2() {
    assertEquals(2663193, Day09.part2(getResourceAsString("day09-sample2.txt")))
  }

  @Test
  fun part2_sample3() {
    assertEquals(662985, Day09.part2(getResourceAsString("day09-sample3.txt")))
  }

  @Test
  fun part2() {
    assertEquals(8699919838, Day09.part2(getResourceAsString("day09.txt")))
  }
}