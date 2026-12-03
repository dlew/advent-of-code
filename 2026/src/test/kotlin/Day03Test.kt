import org.junit.jupiter.api.Test
import utils.getResourceAsString
import kotlin.test.assertEquals

class Day03Test {
  @Test
  fun part1_sample() {
    assertEquals(1, Day03.part1("#...#\n.....\n.....\n.....\n#...#"))
    assertEquals(1, Day03.part1(".#..#\n.....\n.....\n.#..#\n....."))
    assertEquals(1, Day03.part1(".....\n.....\n.##..\n.##..\n....."))
    assertEquals(1, Day03.part1("#.###\n.##.#\n##.##\n.#.#.\n.##.#"))
    assertEquals(2, Day03.part1("#..#\n.##.\n.##.\n#..#"))
    assertEquals(2, Day03.part1("#...#\n.....\n..#.#\n.....\n#.#.#"))
    assertEquals(2, Day03.part1("#...#..\n.......\n..#...#\n.......\n#...#..\n.......\n..#...#"))
    assertEquals(2, Day03.part1(".##..\n.##.#\n.....\n#.##.\n..##."))
    assertEquals(5, Day03.part1("#.#.#\n.....\n#.#.#\n.....\n#.#.#"))
    assertEquals(30, Day03.part1("#####\n#####\n#####\n#####\n#####"))
  }

  @Test
  fun part1() {
    assertEquals(281, Day03.part1(getResourceAsString("day03.txt")))
  }

  @Test
  fun part2_sample() {
    assertEquals(1, Day03.part2("#...#\n.....\n.....\n.....\n#...#\n"))
    assertEquals(1, Day03.part2(".#...\n....#\n.....\n#....\n...#."))
    assertEquals(1, Day03.part2("..#..\n.....\n#...#\n.....\n..#.."))
    assertEquals(1, Day03.part2("....#..\n.......\n#......\n.......\n......#\n.......\n..#...."))
    assertEquals(6, Day03.part2("#..#..#\n.......\n.......\n#..#..#\n.......\n.......\n#..#..#"))
    assertEquals(6, Day03.part2("..#....\n....#..\n.#....#\n...#...\n#....#.\n..#....\n....#.."))
    assertEquals(5, Day03.part2("#.###\n.##.#\n##.##\n.#.#.\n.##.#"))
    assertEquals(196, Day03.part2("#######\n#######\n#######\n#######\n#######\n#######\n#######"))
  }

  @Test
  fun part2() {
    assertEquals(944, Day03.part2(getResourceAsString("day03.txt")))
  }
}