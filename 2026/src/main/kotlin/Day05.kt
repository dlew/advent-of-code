import utils.splitWhitespace

object Day05 {
  sealed class Button {
    abstract fun apply(value: Int): Int

    class Append(val num: Int) : Button() {
      override fun apply(value: Int) = (value * 10) + num
    }

    class Multiply(val num: Int) : Button() {
      override fun apply(value: Int) = value * num
    }

    class Divide(val num: Int) : Button() {
      override fun apply(value: Int) = value / num
    }

    class Replace(old: Int, new: Int) : Button() {
      private val old = old.digitToChar()
      private val new = new.digitToChar()

      override fun apply(value: Int) = value.toString().replace(old, new).toInt()
    }

    object Octal : Button() {
      override fun apply(value: Int) = value.toString(8).toInt()
    }

    object Backspace : Button() {
      override fun apply(value: Int) = value / 10
    }
  }

  data class State(val value: Int = 0, val presses: Int = 0)

  fun part1(input: String): Int {
    val buttons = parse(input)
    val states = mutableSetOf<State>()
    val queue = mutableListOf(State())
    while(queue.isNotEmpty()) {
      val state = queue.removeFirst()

      if (state in states) continue
      states.add(state)

      if (state.presses == 3) continue

      queue.addAll(
        buttons.map {
          State(it.apply(state.value), state.presses + 1)
        }
      )
    }

    return states.map { it.value }.distinct().sum()
  }

  fun part2(input: String): Int {
    val buttons = parse(input)
    val values = mutableSetOf<Int>()
    val queue = mutableListOf(0)
    while(queue.isNotEmpty()) {
      val value = queue.removeFirst()

      if (value in values) continue
      values.add(value)

      queue.addAll(
        buttons.mapNotNull {
          val newValue = it.apply(value)
          return@mapNotNull if (newValue < 10_000) newValue else null
        }
      )
    }

    return values.sum()
  }

  private fun parse(input: String): List<Button> {
    return input.splitWhitespace().map {
      val stripped = it.substring(1 until it.length - 1)
      when {
        stripped == "oct" -> Button.Octal
        stripped == "bksp" -> Button.Backspace
        stripped.startsWith('*') -> Button.Multiply(stripped.drop(1).toInt())
        stripped.startsWith('/') -> Button.Divide(stripped.drop(1).toInt())
        stripped.contains("->") -> {
          val split = stripped.split("->")
          Button.Replace(split[0].toInt(), split[1].toInt())
        }
        else -> Button.Append(stripped.toInt())
      }
    }
  }
}
