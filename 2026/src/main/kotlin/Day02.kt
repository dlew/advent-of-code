object Day02 {
  private const val ORDER = "roygbv"

  private data class State(val position: Int = 0, val distance: Int = 0)

  fun part1(input: String): Int {
    val repeatOrder = ORDER.repeat(2)
    return input.fold(State()) { state, waypoint ->
      val next = repeatOrder.indexOf(waypoint, state.position + 1)
      return@fold State(next % ORDER.length, state.distance + next - state.position)
    }.distance
  }

  fun part2(input: String): Int {
    // Answer == [number of cycles] - [distance to furthest waypoint from 'r']
    val cycles = input.length * ORDER.length
    val waypoints = input.toSet()
    val furthestWaypointDistance = ORDER.drop(1).reversed().indexOfLast { it in waypoints } + 1
    return cycles - furthestWaypointDistance
  }
}
