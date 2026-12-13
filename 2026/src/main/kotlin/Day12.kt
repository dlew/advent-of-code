import Day12.Direction.EAST
import Day12.Direction.NORTH
import Day12.Direction.SOUTH
import Day12.Direction.WEST
import models.XY
import utils.splitNewlines
import java.util.*

object Day12 {
  private enum class Direction { NORTH, EAST, SOUTH, WEST }

  private data class Room(val name: Char, val recursive: Array<CharArray>, val mundane: Array<BooleanArray>)

  private data class RoomStart(val room: Char, val depth: Int, val from: Direction)

  private data class Node(val xy: XY, val direction: Direction, val moves: Long)

  private data class Destination(val to: Direction, val steps: Long)

  fun part1(input: String, depth: Int): Long {
    val rooms = parse(input).associateBy { it.name }
    val start = RoomStart(room = 'T', depth = depth, from = WEST)
    return findDestinations(rooms, start, mutableMapOf()).first { it.to == EAST }.steps
  }

  /**
   * Given a starting point, find all fastest possible exits in other cardinal directions.
   *
   * (Important: the input such that the fastest exits are *always* in the middle of an edge of the room.)
   */
  private fun findDestinations(
    rooms: Map<Char, Room>,
    start: RoomStart,
    memo: MutableMap<RoomStart, Set<Destination>>,
  ): Set<Destination> {
    memo[start]?.let { return it }

    // The room we're starting in
    val room = rooms[start.room]!!

    // "Mundane" depth uses a specialized function
    if (start.depth == 0) {
      val destinations = findDestinations(room.mundane, start.from)
      memo[start] = destinations
      return destinations
    }

    val recursive = room.recursive
    val edge = recursive.size - 1
    val middle = recursive.size / 2
    val exits = Direction.entries.associateBy { direction ->
      when (direction) {
        NORTH -> XY(x = middle, y = -1)
        EAST -> XY(x = edge + 1, y = middle)
        SOUTH -> XY(x = middle, y = edge + 1)
        WEST -> XY(x = -1, y = middle)
      }
    }

    // Weighted breadth-first search
    val startXy = when (start.from) {
      NORTH -> XY(x = middle, y = 0)
      EAST -> XY(x = edge, y = middle)
      SOUTH -> XY(x = middle, y = edge)
      WEST -> XY(x = 0, y = middle)
    }
    val destinations = mutableSetOf<Destination>()
    val queue = PriorityQueue<Node> { a, b ->
      when {
        a.moves < b.moves -> -1
        a.moves > b.moves -> 1
        else -> 0
      }
    }
    queue.add(Node(startXy, start.from, 0L))
    val visited = mutableSetOf<XY>()
    while (queue.isNotEmpty()) {
      val (xy, direction, moves) = queue.poll()
      visited.add(xy)

      if (xy != startXy && xy in exits) {
        // We found a solution
        destinations.add(Destination(to = exits[xy]!!, steps = moves - 1))
        continue
      } else if (xy.x !in 0..edge || xy.y !in 0..edge) {
        // We fell off the map (but not in an exit)
        continue
      }

      // Search all adjacent locations (recursing downwards in depth to find what is adjacent & steps to get there)
      queue.addAll(
        findDestinations(rooms, RoomStart(recursive[xy.y][xy.x], start.depth - 1, direction), memo)
          .mapNotNull {
            val nextXy = xy.move(it.to)
            if (nextXy !in visited) Node(nextXy, it.to.opposite(), moves + it.steps + 1) else null
          }
      )
    }

    memo[start] = destinations
    return destinations
  }

  private fun XY.move(direction: Direction): XY {
    return when (direction) {
      NORTH -> copy(y = y - 1)
      EAST -> copy(x = x + 1)
      SOUTH -> copy(y = y + 1)
      WEST -> copy(x = x - 1)
    }
  }

  private fun Direction.opposite(): Direction {
    return when (this) {
      NORTH -> SOUTH
      EAST -> WEST
      SOUTH -> NORTH
      WEST -> EAST
    }
  }

  private fun findDestinations(mundane: Array<BooleanArray>, startDirection: Direction): Set<Destination> {
    val edge = mundane.size - 1
    val middle = mundane.size / 2
    val exits = Direction.entries.associateBy { direction ->
      when (direction) {
        NORTH -> XY(x = middle, y = 0)
        EAST -> XY(x = edge, y = middle)
        SOUTH -> XY(x = middle, y = edge)
        WEST -> XY(x = 0, y = middle)
      }
    }

    val startXy = exits.entries.first { it.value == startDirection }.key

    // Breadth-first search
    val destinations = mutableSetOf<Destination>()
    val queue = mutableListOf(startXy to 0L)
    val visited = mutableSetOf<XY>()
    while (queue.isNotEmpty()) {
      val (xy, moves) = queue.removeFirst()
      visited.add(xy)

      // We found a solution
      if (xy != startXy)

        if (xy != startXy && xy in exits) {
          destinations.add(Destination(to = exits[xy]!!, steps = moves))
          continue
        }

      queue.addAll(
        xy.adjacent().filter {
          it.x in 0..edge
              && it.y in 0..edge
              && mundane[it.y][it.x]
              && it !in visited
        }.map { it to moves + 1 }
      )
    }
    return destinations
  }

  private fun parse(input: String): List<Room> {
    return input
      .split("\n\n")
      .chunked(3)
      .map { (room, recursive, mundane) ->
        Room(
          name = room.trim()[6],
          recursive = recursive.splitNewlines().map { it.toCharArray() }.toTypedArray(),
          mundane = mundane.splitNewlines().map { line -> line.map { it == '.' }.toBooleanArray() }.toTypedArray()
        )
      }
  }
}
