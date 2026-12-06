import models.XY
import org.junit.jupiter.api.Test
import utils.getResourceAsString
import kotlin.test.assertEquals

class Day06Test {
  @Test
  fun part1_sample() {
    assertEquals(6, Day06.part1(getResourceAsString("day06-sample.txt")))
  }

  @Test
  fun part1() {
    assertEquals(770, Day06.part1(getResourceAsString("day06.txt")))
  }

  @Test
  fun part2_sample() {
    assertEquals(
      "12,22",
      Day06.part2(
        input = getResourceAsString("day06-sample.txt"),
        targetCoords = listOf(XY(11, 20), XY(10, 22), XY(12, 20)),
        targetId = 7
      )
    )
  }

  @Test
  fun part2() {
    assertEquals(
      "45,53",
      Day06.part2(
        input = getResourceAsString("day06.txt"),
        targetCoords = listOf(XY(47, 30), XY(29, 59), XY(56, 35)),
        targetId = 2026
      )
    )
  }
}