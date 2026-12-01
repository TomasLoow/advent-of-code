package aoc.utils.extensionFunctions

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RangesKtTest {
    @Test
    fun `test range lengths`() {
        //Int
        assertEquals(5, (1..5).length)
        assertEquals(1, (3..3).length)
        assertEquals(0, (1..0).length)

        //Long
        assertEquals(5L, (1L..5L).length)
        assertEquals(1L, (3L..3L).length)
        assertEquals(0L, (1L..0L).length)
    }

    @Test
    fun `test range containment`() {
        //Int
        assertTrue((1..5).containsRange(1..5))
        assertTrue((1..5).containsRange(2..3))
        assertFalse((1..5).containsRange(0..3))
        assertFalse((1..5).containsRange(3..6))

        //Long
        assertTrue((1L..5L).containsRange(1L..5L))
        assertTrue((1L..5L).containsRange(2L..3L))
        assertFalse((1L..5L).containsRange(0L..3L))
        assertFalse((1L..5L).containsRange(3L..6L))
    }

    @Test
    fun `test intersectRange`() {
        //Int
        assertTrue((1..5).intersectRange(5..8))
        assertTrue((1..5).intersectRange(2..3))
        assertFalse((1..5).intersectRange(6..8))
        assertFalse((6..8).intersectRange(1..5))

        //Long
        assertTrue((1L..5L).intersectRange(5L..8L))
        assertTrue((1L..5L).intersectRange(2L..3L))
        assertFalse((1L..5L).intersectRange(6L..8L))
        assertFalse((6L..8L).intersectRange(1L..5L))
    }

    @Test
    fun `test intersectionOrNull`() {
        //Int
        assertEquals(3..5, (1..5).intersectionOrNull(3..8))
        assertEquals(5..5, (1..5).intersectionOrNull(5..8))
        assertEquals(2..3, (1..5).intersectionOrNull(2..3))
        assertNull((1..5).intersectionOrNull(6..8))
        assertNull((1..0).intersectionOrNull(0..5))
        //Long
        assertEquals(3L..5L, (1L..5L).intersectionOrNull(3L..8L))
        assertEquals(5L..5L, (1L..5L).intersectionOrNull(5L..8L))
        assertEquals(2L..3L, (1L..5L).intersectionOrNull(2L..3L))
        assertNull((1L..5L).intersectionOrNull(6L..8L))
        assertNull((1L..0L).intersectionOrNull(0L..5L))
    }

    @Test
    fun `test totalLengthOfCovered`() {
        //Int
        assertEquals(0, emptyList<IntRange>().totalLengthOfCovered())
        assertEquals(1, listOf(3..3).totalLengthOfCovered())
        assertEquals(10, listOf(8..10, 1..5, 3..4, 5..7, 1..5).totalLengthOfCovered())
        assertEquals(4, listOf(-3..-2, 1..2).totalLengthOfCovered())
        //Long
        assertEquals(0L, emptyList<LongRange>().totalLengthOfCovered())
        assertEquals(1L, listOf(3L..3L).totalLengthOfCovered())
        assertEquals(10L, listOf(8L..10L, 1L..5L, 3L..4L, 5L..7L, 1L..5L).totalLengthOfCovered())
        assertEquals(4L, listOf(-3L..-2L, 1L..2L).totalLengthOfCovered())
    }
}