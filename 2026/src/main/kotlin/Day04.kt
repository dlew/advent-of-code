import utils.splitNewlines

object Day04 {
  fun part1(input: String) = input.splitNewlines().sumOf(::solve)

  fun part2(input: String) = solve(input.replace("\n", ""))

  private fun solve(barcode: String): Int {
    val instructionLength = (1 until barcode.length).firstOrNull { length ->
      val instructions = arrayOfNulls<Char?>(length)
      barcode.chunked(length).forEach { chunk ->
        chunk.forEachIndexed { index, color ->
          if (color != '?') {
            val instruction = instructions[index]
            if (instruction == null) {
              instructions[index] = color
            }
            else if (color != instruction) {
              return@firstOrNull false
            }
          }
        }
      }
      return@firstOrNull true
    }

    // Return found pattern OR just the entire thing (if we couldn't find a repeat)
    return instructionLength ?: barcode.length
  }
}
