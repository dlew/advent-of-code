import models.XY
import utils.splitNewlines
import java.util.*

object Day10 {
  typealias Region = Array<CharArray>

  typealias Distances = Array<IntArray>

  enum class Direction { UP, DOWN, LEFT, RIGHT }

  fun part1(input: String): Long {
    return parse(input)
      .map { region ->
        val distances = calculateDistances(region)
        return@map region.findAll('@').sumOf { distances[it.y][it.x].toLong() }
      }
      .reduce(Long::times)
  }

  fun part2(input: String): Long {
    val regions = parse(input)
    return regions.map { solve(it).toLong() }.reduce(Long::times)
  }

  /**
   * Uses depth-first search & branch culling to find the optimal answer
   *
   * There are gobs of possible solutions, so we need a way to cut down the number of branches ASAP. It does so
   * in two ways:
   *
   * 1. It uses a priority queue based on minimizing the number of moves until all robots have reached shelter,
   *    quickly discovering an upper bound for the number of moves needed.
   * 2. It culls paths based on that upper bound + whether the current state could beat it.
   */
  private fun solve(region: Region): Int {
    data class State(val robots: List<XY>, val moves: Int, val totalDistance: Int, val maxDistance: Int)

    val distances = calculateDistances(region)
    val robots = region.findAll('@')

    val queue = PriorityQueue<State> { a, b -> a.totalDistance - b.totalDistance }
    queue.add(State(robots, 0, totalDistance(distances, robots), maxDistance(distances, robots)))
    var best = Integer.MAX_VALUE
    val visited = mutableMapOf<List<XY>, Int>()
    while (queue.isNotEmpty()) {
      val (curr, moves, _, maxDistance) = queue.poll()

      // If we couldn't get the furthest robot to shelter (even focusing solely on it) faster than our best answer, cull
      if (moves + maxDistance >= best) continue

      // If we've seen this state before but we got to it faster elsewhere, cull
      val existing = visited[curr]
      if (existing != null && existing <= moves) continue
      visited[curr] = moves

      // Base case - all robots are sheltered, and our checks above guarantee this is a best-case scenario
      if (curr.all { region[it.y][it.x] == 'S' }) {
        best = moves
        continue
      }

      // Try moving in all directions
      queue.addAll(
        Direction.entries
          .map {
            val newPos = moveAll(region, curr, it)
            State(newPos, moves + 1, totalDistance(distances, newPos), maxDistance(distances, newPos))
          }
      )
    }

    return best
  }

  // Returns a grid where each spot is the distance to the shelter
  private fun calculateDistances(region: Region): Distances {
    val distances = Array(region.size) { IntArray(region[0].size) { -1 } }
    region.findAll('S').forEach { shelter ->
      val queue = mutableListOf(shelter to 0)
      while (queue.isNotEmpty()) {
        val (curr, cost) = queue.removeFirst()
        distances[curr.y][curr.x] = cost
        queue.addAll(
          curr.adjacent().filter { distances[it.y][it.x] == -1 && region[it.y][it.x] != '#' }.map { it to cost + 1 }
        )
      }
    }
    return distances
  }

  // Returns the total distance all robots have from shelters
  private fun totalDistance(distances: Distances, robots: List<XY>) = robots.sumOf { distances[it.y][it.x] }

  // Returns the max distance any robot has from a shelter
  private fun maxDistance(distances: Distances, robots: List<XY>) = robots.maxOf { distances[it.y][it.x] }

  // Moves all robots in a region at once
  private fun moveAll(region: Region, robots: List<XY>, direction: Direction): List<XY> {
    return robots.map { robot ->
      when (direction) {
        Direction.UP -> if (region[robot.y - 1][robot.x] != '#') robot.copy(y = robot.y - 1) else robot
        Direction.DOWN -> if (region[robot.y + 1][robot.x] != '#') robot.copy(y = robot.y + 1) else robot
        Direction.LEFT -> if (region[robot.y][robot.x - 1] != '#') robot.copy(x = robot.x - 1) else robot
        Direction.RIGHT -> if (region[robot.y][robot.x + 1] != '#') robot.copy(x = robot.x + 1) else robot
      }
    }
  }

  // Returns all coordinates that have the target Char
  private fun Region.findAll(target: Char): List<XY> {
    return this.flatMapIndexed { y, row ->
      row.indices.mapNotNull { x ->
        if (row[x] == target) XY(x, y) else null
      }
    }
  }

  private fun parse(input: String): List<Region> {
    return input.split("\n\n").map { region ->
      region.splitNewlines().map { row ->
        row.toCharArray()
      }.toTypedArray()
    }
  }
}
