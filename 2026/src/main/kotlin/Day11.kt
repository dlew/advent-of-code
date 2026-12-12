import utils.splitNewlines
import kotlin.math.max
import kotlin.math.min

object Day11 {
  const val TARGET = 2026L

  fun part1(input: String): Long {
    return parse(input)
      .fold(TARGET) { acc, instruction ->
        val conditional = instruction.conditional
        if (conditional != null && (
              (conditional.greaterThan && acc <= conditional.value) ||
                  (!conditional.greaterThan && acc >= conditional.value)
              )
        ) {
          return@fold acc
        }

        return@fold if (instruction.add) acc + instruction.value else instruction.value - acc
      }
  }

  /**
   * Runs instructions in reverse, forking where conditionals are present.
   *
   * Because the input has MANY conditionals, we compact the data by storing as ranges instead of individual numbers.
   * (Otherwise, we'd be trying to store WAY too many numbers in memory.)
   */
  fun part2(input: String): Long {
    return parse(input)
      .reversed()
      .fold(listOf(LongRange(TARGET, TARGET))) { possibilities, instruction ->
        // Apply the reverse of the instruction to every range
        val undone = possibilities.map { undo(it, instruction) }

        // Early exit if there is no conditional
        val conditional = instruction.conditional ?: return@fold undone

        // Keep undone ranges where conditional == true
        val undoneKept = undone.mapNotNull { range ->
          if (conditional.greaterThan) {
            intersect(range, LongRange(conditional.value + 1, Long.MAX_VALUE))
          } else {
            intersect(LongRange(Long.MIN_VALUE, conditional.value - 1), range)
          }
        }

        // Keep existing ranges where conditional == false
        val possibilitiesKept = possibilities.mapNotNull { range ->
          if (conditional.greaterThan) {
            intersect(LongRange(Long.MIN_VALUE, conditional.value), range)
          } else {
            intersect(range, LongRange(conditional.value, Long.MAX_VALUE))
          }
        }

        // Merge range runs together (to compact data)
        return@fold merge(undoneKept + possibilitiesKept)
      }
      .sumOf { it.last - it.first + 1 }
  }

  private fun intersect(a: LongRange, b: LongRange): LongRange? {
    val maxFirst = max(a.first, b.first)
    val minLast = min(a.last, b.last)
    if (maxFirst > minLast) return null
    return LongRange(maxFirst, minLast)
  }

  private fun merge(ranges: List<LongRange>): List<LongRange> {
    val sorted = ranges.sortedBy { it.first }
    val merged = mutableListOf<LongRange>()
    var curr = sorted.first()
    for (range in sorted.drop(1)) {
      if (curr.last + 1 == range.first) {
        curr = LongRange(curr.first, range.last)
      } else {
        merged.add(curr)
        curr = range
      }
    }
    merged.add(curr)
    return merged
  }

  private fun undo(values: LongRange, instruction: Instruction): LongRange {
    val a = undo(values.first, instruction)
    val b = undo(values.last, instruction)
    return if (instruction.add) LongRange(a, b) else LongRange(b, a)
  }

  private fun undo(value: Long, instruction: Instruction): Long {
    return if (instruction.add) value - instruction.value else instruction.value - value
  }

  private data class Instruction(val value: Long, val add: Boolean, val conditional: Conditional?)

  private data class Conditional(val value: Long, val greaterThan: Boolean)

  private fun parse(input: String): List<Instruction> {
    val numberRegex = Regex("(-?\\d+)")
    val conditionalRegex = Regex("acc ([<>]) (-?\\d+)")

    return input.splitNewlines().map { line ->
      val split = line.split("if")
      var conditional: Conditional? = null
      if (split.size == 2) {
        val (direction, value) = conditionalRegex.matchEntire(split[1].trim())!!.destructured
        conditional = Conditional(value.toLong(), direction == ">")
      }

      val instruction = split[0].trim()
      val number = numberRegex.find(instruction)!!.value.toLong()
      return@map Instruction(number, "+" in instruction, conditional)
    }
  }
}
