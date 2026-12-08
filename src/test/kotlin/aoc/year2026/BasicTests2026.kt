package aoc.year2026

import org.junit.jupiter.api.Assertions.assertEquals
import kotlin.test.Test

class BasicTests2026 {
    @Test
    fun testDay1() {
        val problem = Day01Problem().apply { testData = true }
        problem.commonParts()
        assertEquals(186276, problem.part1(), "Correct Answer day ${problem.number} part 1")
        assertEquals(193050, problem.part2(), "Correct Answer day ${problem.number} part 2")
    }

    @Test
    fun testDay2() {
        val problem = Day02Problem().apply { testData = true }
        problem.commonParts()
        assertEquals(23, problem.part1(), "Correct Answer day ${problem.number} part 1")
        assertEquals(103, problem.part2(), "Correct Answer day ${problem.number} part 2")
    }
    @Test
    fun testDay3() {
        val problem = Day03Problem().apply { testData = true }
        problem.commonParts()
        assertEquals(1, problem.part1(), "Correct Answer day ${problem.number} part 1")
        assertEquals(5, problem.part2(), "Correct Answer day ${problem.number} part 2")
    }
    @Test
    fun testDay4() {
        // Uses the test data from part 2
        val problem = Day04Problem().apply { testData = true }
        problem.commonParts()
        assertEquals(31, problem.part1(), "Correct Answer day ${problem.number} part 1")
        assertEquals(16, problem.part2(), "Correct Answer day ${problem.number} part 2")
    }
    @Test
    fun testDay5() {
        // Uses the test data from part 2
        val problem = Day05Problem().apply { testData = true }
        problem.commonParts()
        assertEquals(4268, problem.part1(), "Correct Answer day ${problem.number} part 1")
        assertEquals(35332647, problem.part2(), "Correct Answer day ${problem.number} part 2")
    }
    @Test
    fun testDay8() {
        val problem = Day08Problem().apply { testData = true }
        problem.commonParts()
        assertEquals("dceacbed", problem.part1(), "Correct Answer day ${problem.number} part 1")
        assertEquals("edebcaac", problem.part2(), "Correct Answer day ${problem.number} part 2")
    }
}