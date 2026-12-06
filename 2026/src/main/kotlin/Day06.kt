import models.XY
import utils.splitCommas
import utils.splitNewlines
import utils.toIntList
import kotlin.math.sqrt

object Day06 {
  fun part1(input: String): Int {
    val grid = untangle(input)
    return grid[grid.size / 2][grid.size / 2]
  }

  fun part2(input: String, targetCoords: List<XY>, targetId: Int): String {
    val grid = untangle(input)

    // Calculate all possible transformations of the coordinates
    val halfGrid = grid.size / 2
    fun XY.mirror() = XY(y = y, x = halfGrid - (x - halfGrid))
    fun XY.rotate() = XY(x = halfGrid + (y - halfGrid), y = halfGrid - (x - halfGrid))
    val transformations = listOf(
      { xy: XY -> xy },
      { xy: XY -> xy.rotate() },
      { xy: XY -> xy.rotate().rotate() },
      { xy: XY -> xy.rotate().rotate().rotate() },
      { xy: XY -> xy.mirror() },
      { xy: XY -> xy.mirror().rotate() },
      { xy: XY -> xy.mirror().rotate().rotate() },
      { xy: XY -> xy.mirror().rotate().rotate().rotate() },
    )

    // For each transformation, figure out if the three given coordinates fit onto it
    val startCoords = listOf(
      find(grid, 1), find(grid, 2), find(grid, 3)
    )
    transformations.forEach { transformation ->
      val newCoords = startCoords.map { transformation(it) }
      val dx = targetCoords[0].x - newCoords[0].x
      val dy = targetCoords[0].y - newCoords[0].y
      // Find when all coordinates match up when adjusted by the same amount
      if (targetCoords.zip(newCoords).all { (target, new) -> target.x - new.x == dx && target.y - new.y == dy }) {
        val target = find(grid, targetId)
        val targetCoordinates = transformation(target)
        return "${targetCoordinates.x + dx},${targetCoordinates.y + dy}"
      }
    }

    throw RuntimeException("Should've found a solution!")
  }

  private fun untangle(input: String): Array<Array<Int>> {
    val connections = parseConnections(input)

    // Input is always a square
    val size = sqrt(connections.keys.size.toDouble()).toInt()
    val grid = Array(size) { Array(size) { 0 } }

    val placed = mutableSetOf<Int>()
    grid.forEachIndexed { y, row ->
      // Find start of the row
      val start: Int = if (y == 0) {
        connections.toList().first { it.second.size == 2 }.first
      } else {
        val above = grid[y - 1][0]
        connections[above]!!.first { it !in placed }
      }
      placed.add(start)
      grid[y][0] = start

      // Fill in each adjacent point based on what's left & above
      row.indices.drop(1).forEach { x ->
        val left = grid[y][x - 1]
        val connected = connections[left]!!.filter { it !in placed }
        val next: Int = if (y == 0) {
          connected.first { connections[it]!!.size < 4 }
        } else {
          val above = grid[y - 1][x]
          connected.intersect(connections[above]!!).first()
        }

        placed.add(next)
        grid[y][x] = next
      }
    }

    return grid
  }

  private fun parseConnections(input: String): Map<Int, Set<Int>> {
    val connections = mutableMapOf<Int, MutableSet<Int>>()
    input.splitNewlines().forEach {
      val (lightStr, connectedLights) = it.split("-")
      val light = lightStr.toInt()
      connectedLights.splitCommas().toIntList().forEach { other ->
        connections.getOrPut(light) { mutableSetOf() }.add(other)
        connections.getOrPut(other) { mutableSetOf() }.add(light)
      }
    }
    return connections
  }

  private fun find(grid: Array<Array<Int>>, id: Int): XY {
    grid.forEachIndexed { y, row ->
      row.forEachIndexed { x, i ->
        if (i == id) {
          return XY(x, y)
        }
      }
    }
    throw RuntimeException("Couldn't find $id")
  }
}
