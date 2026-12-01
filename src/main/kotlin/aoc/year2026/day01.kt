package aoc.year2026

import aoc.DailyProblem
import aoc.utils.emptyMutableMap
import aoc.utils.extensionFunctions.increase
import aoc.utils.extensionFunctions.product
import aoc.utils.parseIntLines
import kotlin.time.ExperimentalTime

class Day01Problem : DailyProblem<Int>() {
    override val number = 1
    override val year = 2026
    override val name = "Dusty Shed"

    private lateinit var counts: MutableMap<Int, Int>
    private lateinit var numbersByFreq: List<Int>


    override fun commonParts() {
        val numbers = parseIntLines(getInputText())
        counts = emptyMutableMap()
        for (num in numbers) {
            counts.increase(num, 1)
        }
        numbersByFreq = counts.toList().sortedByDescending { it.second }.map { it.first }
    }


    override fun part1(): Int {
        return numbersByFreq.take(3).product()
    }


    override fun part2(): Int {
        return numbersByFreq.takeLast(3).product()
    }
}

val day01Problem = Day01Problem()

@OptIn(ExperimentalTime::class)
fun main() {
    day01Problem.testData = false
    day01Problem.runBoth(100000)
}