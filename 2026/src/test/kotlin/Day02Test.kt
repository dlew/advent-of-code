import org.junit.jupiter.api.Test
import utils.getResourceAsString
import kotlin.test.assertEquals

class Day02Test {
  @Test
  fun part1_sample() {
    assertEquals(16, Day02.part1("obbvb"))
    assertEquals(11, Day02.part1("roygbv"))
    assertEquals(30, Day02.part1("vbgyor"))
    assertEquals(35, Day02.part1("vvvvvv"))
  }

  @Test
  fun part1() {
    assertEquals(3665, Day02.part1(getResourceAsString("day02.txt")))
  }

  @Test
  fun part2_sample() {
    assertEquals(32, Day02.part2("rybryb"))
    assertEquals(33, Day02.part2("vrvbvg"))
    assertEquals(55, Day02.part2("groovyyoyo"))
    assertEquals(103, Day02.part2("roygbvroygbvroygbv"))
  }

  @Test
  fun part2() {
    assertEquals(6031, Day02.part2(getResourceAsString("day02.txt")))
  }
}