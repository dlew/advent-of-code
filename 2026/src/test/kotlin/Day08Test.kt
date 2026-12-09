import org.junit.jupiter.api.Test
import utils.getResourceAsString
import kotlin.test.assertEquals

class Day08Test {
  @Test
  fun part1_sample() {
    assertEquals("dceacbed", Day08.part1(getResourceAsString("day08-sample.txt")))
  }

  @Test
  fun part1() {
    assertEquals("sdpbwhcbpghcssbw", Day08.part1(getResourceAsString("day08.txt")))
  }

  @Test
  fun part2_sample() {
    assertEquals("edebcaac", Day08.part2(getResourceAsString("day08-sample.txt")))
  }

  @Test
  fun part2() {
    assertEquals("dppcsdpghwbsdpgc", Day08.part2(getResourceAsString("day08.txt")))
  }
}