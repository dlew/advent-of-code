package models

import kotlin.math.abs

data class XY(
  val x: Int,
  val y: Int,
) : Comparable<XY> {
  override fun compareTo(other: XY) = compareValuesBy(this, other, { it.x }, { it.y })

  operator fun plus(other: XY): XY {
    return XY(x + other.x, y + other.y)
  }

  operator fun minus(other: XY): XY {
    return XY(x - other.x, y - other.y)
  }

  fun adjacent(): List<XY> {
    return listOf(copy(x = x - 1), copy(x = x + 1), copy(y = y - 1), copy(y = y + 1))
  }

  fun manhattanDistance(other: XY): Int {
    return abs(this.x - other.x) + abs(this.y - other.y)
  }
}

fun Array<CharArray>.getXY(xy: XY): Char? {
  if (xy.y !in this.indices || xy.x !in this[0].indices) return null
  return this[xy.y][xy.x]
}

fun Array<IntArray>.getXY(xy: XY): Int? {
  if (xy.y !in this.indices || xy.x !in this[0].indices) return null
  return this[xy.y][xy.x]
}

fun <T> List<List<T>>.getXY(xy: XY): T? {
  if (xy.y !in this.indices || xy.x !in this[0].indices) return null
  return this[xy.y][xy.x]
}
