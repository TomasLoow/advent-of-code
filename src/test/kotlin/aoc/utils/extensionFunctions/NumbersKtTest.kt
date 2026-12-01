package aoc.utils.extensionFunctions

import org.junit.jupiter.api.Assertions
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.test.Test
import kotlin.test.assertEquals

class NumbersKtTest {
    @Test
    fun `test long binary conversions`() {
        kotlin.test.assertContentEquals(booleanArrayOf(false), 0L.toBinaryArray())
        kotlin.test.assertContentEquals(booleanArrayOf(true, false, true), 5L.toBinaryArray())
        assertEquals(0L, booleanArrayOf().toLong())
        assertEquals(5L, listOf(false, true, false, true).toLong())
        for (value in listOf(0L, 1L, 5L, 1L shl 40, Long.MAX_VALUE)) {
            assertEquals(value, value.toBinaryArray().toLong())
            assertEquals(value, value.toBinaryArray().toList().toLong())
        }
        kotlin.test.assertFailsWith<IllegalArgumentException> { (-1L).toBinaryArray() }
    }
    @Test
    fun `test concat long`() {
        repeat(100000) {
            val x = (Math.random() * 1_000_000).roundToLong()
            val y = (Math.random() * 1_000_000).roundToLong()
            Assertions.assertEquals((x.toString() + y.toString()).toLong(), x.concat(y))
        }
    }

    @Test
    fun `test concat int`() {
        repeat(100000) {
            val x = (Math.random() * 10_000).roundToInt()
            val y = (Math.random() * 10_000).roundToInt()
            Assertions.assertEquals((x.toString() + y.toString()).toInt(), x.concat(y))
        }
    }

    @Test
    fun `test toInt`() {
        assertEquals(0, booleanArrayOf().toInt(), "Empty array should convert to 0")
        assertEquals(0, booleanArrayOf(false).toInt(), "'0' should convert to 0")
        assertEquals(5, booleanArrayOf(true, false, true).toInt(), "'101' should convert to 5")
        assertEquals(5, booleanArrayOf(true, false, true).toInt(), "'0101' should convert to 5")

    }

    @Test
    fun `test toInt and toBinaryArray inverses`() {
        repeat(1000) {
            val i = (Math.random() * 1_000_000).roundToInt()
            assertEquals(
                i,
                i.toBinaryArray().toInt(),
                "toBinaryArray and toInt should be inverses for random integer $i"
            )
        }
    }

    @Test
    fun `test toDecimalList`() {
        Assertions.assertEquals(listOf(1), 1.toDecimalList())
        Assertions.assertEquals(listOf(1, 0), 10.toDecimalList())
        Assertions.assertEquals(listOf(1, 2, 3), 123.toDecimalList())
        Assertions.assertEquals(listOf(9, 9, 9, 9), 9999.toDecimalList())
        Assertions.assertEquals(listOf(0), 0.toDecimalList())
    }

    @Test
    fun `test toDecimalList is inverse of parseDecimalList`() {
        repeat(1000) {
            val i = (Math.random() * 1_000_000).roundToInt()
            Assertions.assertEquals(i, i.toDecimalList().parseDecimalList())
        }
    }

    @Test
    fun `test long toDecimalList`() {
        Assertions.assertEquals(listOf(9, 9, 9, 9,9, 9, 9, 9,9, 9, 9, 9), 999999999999L.toDecimalList())
    }

    @Test
    fun `test long toDecimalList is inverse of parseDecimalListToLong`() {
        repeat(1000) {
            val l = (Int.MAX_VALUE.toLong() + Math.random() * 1_000_000L).roundToLong()
            Assertions.assertEquals(l, l.toDecimalList().parseDecimalListToLong())
        }
    }

}