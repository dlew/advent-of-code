import models.XY
import utils.splitNewlines

object Day07 {
  sealed class Direction {
    data class Coordinates(val location: String, val xy: XY) : Direction()
    data class Relative(val from: String, val to: String, val offset: XY) : Direction()
    data class Between(val start: String, val middle: String, val end: String) : Direction()
  }

  fun part1(input: String): String {
    return getCoordinates("SHOVEL", fullyReduce(parse(input), true))
  }

  fun part2(input: String): String {
    return getCoordinates("X", fullyReduce(parse(input), false))
  }

  private fun getCoordinates(location: String, directions: Set<Direction>): String {
    val coordinates =
      directions.first { it is Direction.Coordinates && it.location == location } as Direction.Coordinates
    return "${coordinates.xy.x},${coordinates.xy.y}"
  }

  // Keeps deducing until we've got everything figured out
  //
  // The simple version works for part 1 (and goes faster)
  private fun fullyReduce(directions: Set<Direction>, simple: Boolean): Set<Direction> {
    var directions = directions
    do {
      val start = directions
      directions = reduce(directions, simple)
    } while (start !== directions)
    return directions
  }

  // Deduces one change then returns the list again
  //
  // The logic below is based on the input; the input COULD have been more cruel but chose not to be,
  // so this wouldn't work in the most absolute general case.
  private fun reduce(directions: Set<Direction>, simple: Boolean): Set<Direction> {
    val coordinates = directions.filterIsInstance<Direction.Coordinates>()
    for (direction in directions) {
      when (direction) {
        is Direction.Coordinates -> {
          // Do nothing, already reduced
        }

        is Direction.Relative -> {
          // This is A→B and we know A
          val anchorFrom = coordinates.firstOrNull { it.location == direction.from }
          if (anchorFrom != null) {
            val newCoordinates = Direction.Coordinates(direction.to, anchorFrom.xy + direction.offset)
            return directions - direction + newCoordinates
          }

          // This is A→B and we know B
          val anchorTo = coordinates.firstOrNull { it.location == direction.to }
          if (anchorTo != null) {
            val newCoordinates = Direction.Coordinates(direction.from, anchorTo.xy - direction.offset)
            return directions - direction + newCoordinates
          }

          if (simple) continue

          // This is A→B and we find A→C or C→B w/ same offset; means A or B can be replaced by C
          directions
            .filterIsInstance<Direction.Relative>()
            .filter { it != direction && it.offset == direction.offset }
            .forEach { potentialRelativeEqual ->
              return if (potentialRelativeEqual.from == direction.from) {
                replaceLocation(potentialRelativeEqual.to, direction.to, directions)
              } else {
                replaceLocation(potentialRelativeEqual.from, direction.from, directions)
              }
            }
        }

        is Direction.Between -> {
          val start = coordinates.firstOrNull { it.location == direction.start }
          val middle = coordinates.firstOrNull { it.location == direction.middle }
          val end = coordinates.firstOrNull { it.location == direction.end }

          // Two of three points known (either ?-B-C, A-?-C, or A-B-?); calculate remaining point
          if (start != null && end != null) {
            val newCoordinates = Direction.Coordinates(
              direction.middle,
              XY((start.xy.x + end.xy.x) / 2, (start.xy.y + end.xy.y) / 2)
            )
            return directions - direction + newCoordinates
          } else if (middle != null) {
            if (start != null) {
              val newCoordinates = Direction.Coordinates(direction.end, extend(start.xy, middle.xy))
              return directions - direction + newCoordinates
            } else if (end != null) {
              val newCoordinates = Direction.Coordinates(direction.start, extend(end.xy, middle.xy))
              return directions - direction + newCoordinates
            }
          }

          if (simple) continue

          val betweens = directions.filterIsInstance<Direction.Between>() - direction

          // Some replacements based on two Between rules only differing in one way...

          // A-X-C and A-Y-C exist, replace X→Y
          val betweenMiddleEqual =
            betweens.firstOrNull { it.middle != direction.middle && ((it.start == direction.start && it.end == direction.end) || (it.start == direction.end && it.end == direction.start)) }
          if (betweenMiddleEqual != null) {
            return replaceLocation(betweenMiddleEqual.middle, direction.middle, directions)
          }

          // X-B-C and Y-B-C exist, replace X→Y
          val betweenStartEqual =
            betweens.firstOrNull { it.start != direction.start && it.middle == direction.middle && it.end == direction.end }
          if (betweenStartEqual != null) {
            return replaceLocation(betweenStartEqual.start, direction.start, directions)
          }

          // A-B-X and A-B-Y exist, replace X→Y
          val betweenEndEqual =
            betweens.firstOrNull { it.start == direction.start && it.middle == direction.middle && it.end != direction.end }
          if (betweenEndEqual != null) {
            return replaceLocation(betweenEndEqual.end, direction.end, directions)
          }

          // X-B-C and C-B-Y exists, replace X→Y
          val betweenMirrorEqual =
            betweens.firstOrNull { it.start == direction.end && it.middle == direction.middle && it.end != direction.start }
          if (betweenMirrorEqual != null) {
            return replaceLocation(betweenMirrorEqual.end, direction.start, directions)
          }

          // The most horrifying case: the parallelogram...
          //
          //    A-B-C
          //   /   /
          //  X-Y-Z
          //
          // Supposing we know the location of B, and A→X and C→Z are the same offset, then we can calculate B→Y
          //
          // (Input could be meaner here, but this ONLY pops up as a full parallelogram.)
          val currMiddle = coordinates.firstOrNull { it.location == direction.middle }?.xy
          if (currMiddle != null) {
            val inverse = findInversePair(directions, direction)
            if (inverse != null) {
              val (startRelative, endRelative) = inverse

              // Find the other side of the parallelogram
              val start = if (direction.start == startRelative.from) startRelative.to else startRelative.from
              val end = if (direction.end == endRelative.from) endRelative.to else endRelative.from
              val relativeBetween =
                betweens.first { (it.end == start && it.start == end) || (it.start == start && it.end == end) }

              // Calculate the locaiton of the middle of the other Between
              val newXy =
                if (direction.end == endRelative.from) currMiddle - startRelative.offset else currMiddle + startRelative.offset
              val newCoordinates = Direction.Coordinates(relativeBetween.middle, newXy)
              return directions + newCoordinates - direction - endRelative - startRelative - relativeBetween
            }
          }
        }
      }
    }

    // Found nothing to reduce
    return directions
  }

  // Replaces all instances of X with Y in the directions
  private fun replaceLocation(original: String, replace: String, directions: Set<Direction>): Set<Direction> {
    return directions.map { direction ->
      when (direction) {
        is Direction.Coordinates -> {
          when {
            direction.location == original -> direction.copy(location = replace)
            else -> direction
          }
        }

        is Direction.Relative -> {
          when {
            direction.from == original -> direction.copy(from = replace)
            direction.to == original -> direction.copy(to = replace)
            else -> direction
          }
        }

        is Direction.Between -> {
          when {
            direction.start == original -> direction.copy(start = replace)
            direction.middle == original -> direction.copy(middle = replace)
            direction.end == original -> direction.copy(end = replace)
            else -> direction
          }
        }

      }
    }.toSet()
  }

  // Calculates extension of a line based on the start/middle points of a line
  private fun extend(start: XY, middle: XY): XY {
    val dx = middle.x - start.x
    val dy = middle.y - start.y
    return XY(middle.x + dx, middle.y + dy)
  }

  // Finds a set of two Relative directions that are inverse offsets of each other & bounded by the Between
  private fun findInversePair(
    directions: Set<Direction>,
    between: Direction.Between,
  ): Pair<Direction.Relative, Direction.Relative>? {
    val relatives = directions.filterIsInstance<Direction.Relative>()
    val startRelatives = relatives.filter { it.from == between.start || it.to == between.start }
    val endRelatives = relatives.filter { it.from == between.end || it.to == between.end }

    startRelatives.forEach { start ->
      endRelatives.forEach { end ->
        // For some reason, always modeled as the inverse, even though that isn't what it has to be
        if (end.offset.x == -start.offset.x && end.offset.y == -start.offset.y) {
          return start to end
        }
      }
    }

    return null
  }

  private fun parse(input: String): Set<Direction> {
    val coordinateRegex = Regex("(\\w+) is at (\\d+),(\\d+)")
    val relativeRegex = Regex("(\\w+) is ([+-]\\d+),([+-]\\d+) from (\\w+)")
    val betweenRegex = Regex("(\\w+) is between (\\w+) and (\\w+)")

    val splitInput = input.splitNewlines()
    return buildList {
      addAll(
        splitInput
          .mapNotNull(coordinateRegex::matchEntire)
          .map { match ->
            val (location, x, y) = match.destructured
            Direction.Coordinates(location, XY(x.toInt(), y.toInt()))
          })
      addAll(
        splitInput
          .mapNotNull(relativeRegex::matchEntire)
          .map { match ->
            val (to, dx, dy, from) = match.destructured
            Direction.Relative(from, to, XY(dx.toInt(), dy.toInt()))
          })
      addAll(
        splitInput.mapNotNull(betweenRegex::matchEntire)
          .map { match ->
            val (middle, start, end) = match.destructured
            Direction.Between(start, middle, end)
          })
    }.toSet()
  }
}
