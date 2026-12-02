package aoc.year2026

import aoc.DailyProblem
import aoc.utils.extensionFunctions.nonEmptyLines
import kotlin.time.ExperimentalTime

open class Day02Problem : DailyProblem<Int>() {
    override val number = 2
    override val year = 2026
    override val name = "Fulminating Farmland"

    lateinit var program: List<Int>

    override fun commonParts() {
        val colorOrder = "roygbv" //looping
        program = getInputText().nonEmptyLines().first().map { colorOrder.indexOf(it) }.toList()
        check(program.all { it in 0..5 })
    }

    private fun runProgram(d: List<Int>): Int {
        return (listOf(0) + d)
            .zipWithNext()
            .map { it.second - it.first }
            .sumOf {
                val d = (it + 6) % 6
                if (d == 0) 6 else d
            }
    }

    override fun part1(): Int {
        return runProgram(program)
    }

    override fun part2(): Int {
        val sorted = program.sortedByDescending { if (it == 0) 6 else it }
        return runProgram(sorted)
    }
}

val day02Problem = Day02Problem()

@OptIn(ExperimentalTime::class)
fun main() {
    day02Problem.testData = false
    day02Problem.runBoth(100000)
}