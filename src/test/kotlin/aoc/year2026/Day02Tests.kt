package aoc.year2026

import kotlin.test.Test
import kotlin.test.assertEquals

class Day02Tests {

    @Test
    fun `test part 1, A robot with program roygbv would travel a total distance of 11`() {
        val p = Day02Problem()
        p.mockedData = "roygbv"
        p.commonParts()
        assertEquals(11,p.part1())
    }
    @Test
    fun `test A part 1, robot with program vbgyor would travel a total distance of 30`() {
        val p = Day02Problem()
        p.mockedData = "vbgyor"
        p.commonParts()
        assertEquals(30,p.part1())
    }
    @Test
    fun `test part 1, A robot with program vvvvvv would travel a total distance of 35`() {
        val p = Day02Problem()
        p.mockedData = "vvvvvv"
        p.commonParts()
        assertEquals(35,p.part1())
    }

    @Test
    fun `test part 2, The program vrvbvg could be rearranged into rvvvbg, a total distance of 33`() {
        val p = Day02Problem()
        p.mockedData = "vrvbvg";
        p.commonParts()
        assertEquals(33, p.part2())
    }
    @Test
    fun `test part 2, The program groovyyoyo could be rearranged for a total distance of 55`() {
        val p = Day02Problem()
        p.mockedData = "groovyyoyo";
        p.commonParts()
        assertEquals(55, p.part2())
    }
    @Test
    fun `test part 2, The program roygbvroygbvroygbv could be rearranged for a total distance of 103`() {
        val p = Day02Problem()
        p.mockedData = "roygbvroygbvroygbv";
        p.commonParts()
        assertEquals(103, p.part2())
    }
}