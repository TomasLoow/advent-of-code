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
}