import utils.splitNewlines
import kotlin.math.ceil
import kotlin.math.roundToLong
import kotlin.math.sqrt

object Day08 {
  private data class Setup(val seed: String, val start: Long, val length: Int)

  fun part1(input: String): String {
    return solve(parse(input))
  }

  fun part2(input: String): String {
    val setup = parse(input)
    return solve(setup.copy(start = setup.start + 100_000_000_000_000L))
  }

  private fun solve(setup: Setup): String {
    val (_, start, length) = setup
    return (start until start + length).map {
      traceCharacter(setup, it)
    }.joinToString("")
  }

  // Traces the lineage of an index back to its original seed position.
  //
  // Relies on the fact that the "cryptography" uses a summation-based pattern to figure out where the index came from,
  // somewhat complicated by the fact that the indexes are reversed when inserted (but not that much more complex).
  private fun traceCharacter(setup: Setup, index: Long): Char {
    var curr = index
    val seedLength = setup.seed.length
    while (curr > seedLength) {
      val summationIndex = curr - seedLength
      val exactStep = (-1 + sqrt(1.0 + (8 * summationIndex))) / 2 // Quadratic equation
      val step = ceil(exactStep).toLong()
      val percentOfStep = step - exactStep
      val offsetWithinStep = (percentOfStep * step).roundToLong()
      curr = step + offsetWithinStep
    }
    return setup.seed[(curr - 1).toInt()]
  }

  private fun parse(input: String): Setup {
    val lines = input.splitNewlines()
    return Setup(
      seed = lines[0].removePrefix("Seed: "),
      start = lines[1].removePrefix("Password start: ").toLong(),
      length = lines[2].removePrefix("Password length: ").toInt(),
    )
  }
}
