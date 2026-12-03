import models.XY
import utils.splitNewlines

object Day03 {
  fun part1(input: String) = solve(input, false)

  fun part2(input: String) = solve(input, true)

  private fun solve(input: String, allowRotation: Boolean): Int {
    val trees = parse(input)
    val remainingTrees = trees.toMutableSet()
    return trees.sumOf { t1 ->
      remainingTrees.remove(t1) // Optimization, otherwise reconstructing every iteration is a chore
      remainingTrees.count { t2 ->
        // Assume t1 and t2 are the first side of a square, check for existence of other corners
        val dx = t2.x - t1.x
        val dy = t2.y - t1.y
        return@count (allowRotation || dx == 0 || dy == 0)
            && XY(t2.x - dy, t2.y + dx) in remainingTrees
            && XY(t1.x - dy, t1.y + dx) in remainingTrees
      }
    }
  }

  private fun parse(input: String): List<XY> {
    return input.splitNewlines().withIndex().flatMap { (y, row) ->
      row.withIndex().filter { (_, c) -> c == '#' }.map { (x, _) ->
        XY(x, y)
      }
    }
  }
}
