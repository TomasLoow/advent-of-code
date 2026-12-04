package aoc.year2026

import aoc.DailyProblem
import aoc.utils.extensionFunctions.nonEmptyLines
import kotlin.time.ExperimentalTime

class Day04Problem : DailyProblem<Int>() {

    override val number = 4
    override val year = 2026
    override val name = "Perilous Pier"

    private lateinit var data: List<Array<Int?>>

    override fun commonParts() {
        val colours = "roygbv"
        data = getInputText().nonEmptyLines()
            .map { line -> line.map { if (it == '?') null else colours.indexOf(it) }.toTypedArray() }
    }

    override fun part1(): Int {
        return data.sumOf { line ->
            val rep = findRepeatLen(line)
            rep
        }
    }

    /**
     * Finds the length of the shortest repeating pattern length that can describe the line
     */
    private fun findRepeatLen(line: Array<Int?>): Int {
        val lineSize = line.size
        outer@ for (patternLen in 1..<lineSize) {
            for (start in 0 until patternLen) {
                // check that colours at line[start], line[start + patterLen], line[start + 2*patternLen], ...
                // on are all the same or null
                var candidateColour: Int? = null  // Our current guess to what the colour in this place in the pattern is
                var currentPos = start
                while (currentPos < lineSize) {
                    val c = line[currentPos]
                    if (c != null) {
                        if (candidateColour == null) candidateColour = c
                        else if (c != candidateColour) continue@outer  // This pattern length cannot work
                    }
                    currentPos += patternLen
                }
            }
            return patternLen
        }
        return lineSize
    }


    override fun part2(): Int {
        val bigCode = buildList {
            data.forEach { line ->
                line.forEach { add(it) }
            }
        }.toTypedArray()
        return findRepeatLen(bigCode)
    }
}

val day04Problem = Day04Problem()

@OptIn(ExperimentalTime::class)
fun main() {
    day04Problem.testData = false
    day04Problem.runBoth(100)
}