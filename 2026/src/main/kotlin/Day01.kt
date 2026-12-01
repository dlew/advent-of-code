import utils.splitNewlines
import utils.toIntList

object Day01 {
  fun part1(input: String) = solve(input, takeLast = true)

  fun part2(input: String) = solve(input, takeLast = false)

  private fun solve(input: String, takeLast: Boolean): Int {
    return input.splitNewlines()
      .toIntList()
      .groupingBy { it }
      .eachCount()
      .entries
      .sortedBy { (_, count) -> count }
      .let { if (takeLast) it.takeLast(3) else it.take(3) }
      .map { (id, _) -> id }
      .reduce(Int::times)
  }
}
