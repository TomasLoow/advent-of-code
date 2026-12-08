package aoc.year2026

import aoc.DailyProblem
import aoc.utils.extensionFunctions.nonEmptyLines
import java.lang.Integer.parseInt
import kotlin.math.roundToInt
import kotlin.properties.Delegates
import kotlin.time.ExperimentalTime

class Day08Problem : DailyProblem<String>() {

    override val number = 8
    override val year = 2026
    override val name = "Word Pass"

    private lateinit var seed: String
    private var pwStart by Delegates.notNull<Int>()
    private var pwLen by Delegates.notNull<Int>()

    override fun commonParts() {
        val (seedLine, startLine, lenLine) = getInputText().nonEmptyLines()
        seed = seedLine.drop(6)
        pwStart = parseInt(startLine.drop(16))
        pwLen = parseInt(lenLine.drop(17))
    }

    fun findStep(index: Long): Int {
        // Given an index, in which step was it generated?
        if (index < seed.length) return 0
        val t = index - seed.length

        // Inversion formula for the index of the largest triangular numbers smaller or equal to t
        // t=21 -> 21 in (21..<28) -> 6
        // t=17 -> 17 in (15..<21) -> 5
        // t=100 -> 100 in (91..<105) -> 13
        // etc
        val x = ((Math.sqrt(8L * t + 1.0) - 1) / 2)
        return Math.floor(x).roundToInt() + 1
    }

    fun findCharAt(pos: Long): Char {
        val step = findStep(pos).toLong()
        if (step == 0L) return seed[pos.toInt()]

        val upper: Long = step * (step + 1) / 2 + seed.length
        val fromTop = upper - pos - 1
        val newPos = step + fromTop - 1
        return findCharAt(newPos)
    }


    override fun part1(): String {
        val res = buildString {
            (pwStart - 1L..<pwStart + pwLen - 1).forEach { append(findCharAt(it)) }
        }
        return res
    }


    override fun part2(): String {
        val bigChonkyOffset = 100000000000000L
        val res = buildString {
            (bigChonkyOffset + pwStart - 1..<bigChonkyOffset + pwStart + pwLen - 1).forEach {
                append(findCharAt(it))
            }
        }
        return res
    }
}

val day08Problem = Day08Problem()

@OptIn(ExperimentalTime::class)
fun main() {
    day08Problem.testData = false
    day08Problem.runBoth(1000)
}
