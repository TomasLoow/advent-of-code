package aoc.year2026

import aoc.DailyProblem
import aoc.utils.emptyMutableMap
import aoc.utils.extensionFunctions.product
import aoc.utils.parseIntLines
import kotlin.time.ExperimentalTime

class Day01Problem : DailyProblem<Int>() {

    override val number = 1
    override val year = 2026
    override val name = "Dusty Shed"

    private lateinit var numbers: List<Int>
    private lateinit var counts: MutableMap<Int, Int>


    override fun commonParts() {
        numbers = parseIntLines(getInputText())
        counts = emptyMutableMap()
        for (num in numbers) {
            counts[num] = counts.getOrDefault(num, 0) + 1
        }

    }


    override fun part1(): Int {
        return counts.toList().sortedByDescending { it.second }.take(3).map { it.first }.product()
    }


    override fun part2(): Int {
        return counts.toList().sortedBy { it.second }.take(3).map { it.first }.product()
    }
}

val day01Problem = Day01Problem()

@OptIn(ExperimentalTime::class)
fun main() {
    day01Problem.testData = false
    day01Problem.runBoth(1000)
}