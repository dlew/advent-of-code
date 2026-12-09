import models.XY
import utils.splitNewlines
import java.util.*
import kotlin.collections.indices
import kotlin.collections.sumOf

object Day09 {
  typealias Grid = Array<CharArray>

  enum class Direction { UP, DOWN, LEFT, RIGHT }

  fun part1(input: String): Long {
    val grid = parse(input)
    deduce(grid)
    return calculatePrintTime(grid)
  }

  fun part2(input: String): Long {
    val grid = parse(input)
    deduce(grid)
    val solvedGrid = finishCircuit(grid, grid.sumOf { it.count { it != '#' } })!!
    return calculatePrintTime(solvedGrid)
  }

  // Attempts to deduce as many damaged traces on the grid as possible, changing the grid inline
  //
  // Returns true if it deduced anything
  //
  // If it discovers an impossibility, it returns null
  private fun deduce(grid: Grid, investigate: List<XY> = grid.damagedSpots()): Boolean? {
    val queue = PriorityQueue<XY> { a, b -> positionFactor(a.x, a.y) - positionFactor(b.x, b.y) }
    queue.addAll(investigate)

    var modified = false
    while (queue.isNotEmpty()) {
      val curr = queue.poll()
      val (x, y) = curr
      if (grid[y][x] != '.') continue

      val (required, optional) = constraints(grid, x, y)

      // We've been handed an impossible setup!
      if (required.size > 2) {
        return null
      }

      // We *must* lay a particular tile due to adjacent traces
      if (required.size == 2) {
        grid[y][x] = calculateTrace(required)
        queue.addAll(curr.adjacent())
        modified = true
      }

      // Only two open directions remain
      val all = required + optional
      if (all.size == 2) {
        grid[y][x] = calculateTrace(all)
        queue.addAll(curr.adjacent())
        modified = true
      }
    }

    return modified
  }

  // Finds all damaged traces in the grid
  private fun Grid.damagedSpots(): List<XY> {
    return this.indices.flatMap { y ->
      this[y].indices
        .filter { x -> this[y][x] == '.' }
        .map { x -> XY(x, y) }
    }
  }

  data class Constraints(val required: EnumSet<Direction>, val optional: EnumSet<Direction>)

  private fun constraints(grid: Grid, x: Int, y: Int): Constraints {
    val required = EnumSet.noneOf(Direction::class.java)
    val optional = EnumSet.noneOf(Direction::class.java)
    when (grid[y - 1][x]) {
      '.' -> optional.add(Direction.UP)
      '|', 'F', '7' -> required.add(Direction.UP)
    }
    when (grid[y + 1][x]) {
      '.' -> optional.add(Direction.DOWN)
      '|', 'L', 'J' -> required.add(Direction.DOWN)
    }
    when (grid[y][x - 1]) {
      '.' -> optional.add(Direction.LEFT)
      '-', 'L', 'F' -> required.add(Direction.LEFT)
    }
    when (grid[y][x + 1]) {
      '.' -> optional.add(Direction.RIGHT)
      '-', '7', 'J' -> required.add(Direction.RIGHT)
    }
    return Constraints(required, optional)
  }

  private fun XY.adjacent(): List<XY> {
    return listOf(copy(x = x - 1), copy(x = x + 1), copy(y = y - 1), copy(y = y + 1))
  }

  private fun calculateTrace(directions: Set<Direction>): Char {
    assert(directions.size == 2)
    val options = mutableSetOf('|', '-', 'F', '7', 'L', 'J')
    if (Direction.UP in directions) options.removeAll(listOf('-', 'F', '7'))
    if (Direction.DOWN in directions) options.removeAll(listOf('-', 'L', 'J'))
    if (Direction.LEFT in directions) options.removeAll(listOf('|', 'L', 'F'))
    if (Direction.RIGHT in directions) options.removeAll(listOf('|', 'J', '7'))
    return options.first()
  }

  private fun calculatePrintTime(grid: Grid): Long {
    val printCosts = mapOf(
      '|' to 2L,
      '-' to 3L,
      'F' to 5L,
      '7' to 7L,
      'L' to 11L,
      'J' to 13L,
    )

    return grid.withIndex().sumOf { (y, row) ->
      row.withIndex().sumOf { (x, c) ->
        val cost = printCosts[c] ?: return@sumOf 0
        cost * positionFactor(x, y)
      }
    }
  }

  private fun positionFactor(x: Int, y: Int) = ((x - 1) * 1000) + y

  private fun finishCircuit(grid: Grid, goalCircuitSize: Int): Grid? {
    val damagedSpots = grid.damagedSpots()

    // Pick a pivot w/ the most constraints
    val pivot = damagedSpots.maxBy { constraints(grid, it.x, it.y).required.size }

    // Calculate all possible traces (or, if there are none, we're in an impossible setup)
    val possibleTraces: List<Char> = possibleTraces(grid, pivot)
    if (possibleTraces.isEmpty()) return null

    for (trace in possibleTraces) {
      val newGrid = grid.copy()
      newGrid[pivot.y][pivot.x] = trace

      // Optimization: *only* investigate tiles adjacent to the pivot, as that's all that could be affected
      val modified = deduce(newGrid, pivot.adjacent()) ?: continue

      // If we deduced anything, check for closed loops
      if (modified) {
        val closedLoop = findClosedLoop(newGrid)

        // If we found a closed loop, either it's the solution or it's a dead end
        if (closedLoop != null) {
          if (closedLoop.size == goalCircuitSize) {
            return newGrid
          }
          else {
            continue
          }
        }
      }

      // Recurse deeper on this grid to find a solution
      val solved = finishCircuit(newGrid, goalCircuitSize)
      if (solved != null) return solved
    }

    // Couldn't find solution in any of the possibilities, recurse upwards
    return null
  }

  // Finds all possible traces for a spot
  private fun possibleTraces(grid: Grid, xy: XY): List<Char> {
    val (required, optional) = constraints(grid, xy.x, xy.y)
    if (required.isNotEmpty()) {
      val requirement = required.first()
      return optional.map { option ->
        calculateTrace(EnumSet.of(requirement, option))
      }
    }
    return optional.flatMap { option1 ->
      optional.mapNotNull { option2 ->
        if (option1 != option2) calculateTrace(EnumSet.of(option1, option2)) else null
      }
    }
  }


  private data class Circuit(val circuit: Set<XY>, val closedLoop: Boolean)

  // Traces all points of a circuit & determines if it is a closed loop or not
  private fun scanCircuit(grid: Grid, start: XY, knownCircuit: Set<XY> = emptySet()): Circuit {
    val circuit = knownCircuit.toMutableSet()
    var closedLoop = true
    val queue = mutableListOf(start)
    while (queue.isNotEmpty()) {
      val curr = queue.removeFirst()

      if (curr in circuit) continue

      val value = grid[curr.y][curr.x]
      if (value != '.' && value != '#') {
        circuit.add(curr)
      }

      when (value) {
        '.' -> closedLoop = false
        '-' -> queue.addAll(listOf(curr.copy(x = curr.x - 1), curr.copy(x = curr.x + 1)))
        '|' -> queue.addAll(listOf(curr.copy(y = curr.y - 1), curr.copy(y = curr.y + 1)))
        'F' -> queue.addAll(listOf(curr.copy(x = curr.x + 1), curr.copy(y = curr.y + 1)))
        '7' -> queue.addAll(listOf(curr.copy(x = curr.x - 1), curr.copy(y = curr.y + 1)))
        'L' -> queue.addAll(listOf(curr.copy(x = curr.x + 1), curr.copy(y = curr.y - 1)))
        'J' -> queue.addAll(listOf(curr.copy(x = curr.x - 1), curr.copy(y = curr.y - 1)))
      }
    }

    return Circuit(circuit, closedLoop)
  }

  // Looks through all traces for the first found closed loop
  private fun findClosedLoop(grid: Grid): Set<XY>? {
    val seen = mutableSetOf<XY>()
    grid.forEachIndexed { y, row ->
      row.forEachIndexed { x, c ->
        if (c != '#' && c != '.') {
          val xy = XY(x, y)
          if (xy !in seen) {
            val scan = scanCircuit(grid, XY(x, y))
            if (scan.closedLoop) return scan.circuit
            seen.addAll(scan.circuit)
          }
        }
      }
    }
    return null
  }

  private fun Grid.copy() = this.map { it.clone() }.toTypedArray()

  // Parses input & puts a border wall around it (for easier calculations)
  private fun parse(input: String): Grid {
    val grid = input.splitNewlines().map { row ->
      ("#$row#").toCharArray()
    }
    val topBottom = "#".repeat(grid[0].size).toCharArray()
    return (listOf(topBottom) + grid + listOf(topBottom)).toTypedArray()
  }
}
