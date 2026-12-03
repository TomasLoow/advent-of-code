package aoc.utils

import aoc.utils.geometry.Coord
import aoc.utils.geometry.Rect
import aoc.utils.geometry.Vector
import aoc.utils.geometry.minus
import aoc.utils.geometry.plus
import aoc.utils.geometry.rotate180
import aoc.utils.geometry.rotateCCW
import aoc.utils.geometry.rotateCW
import aoc.utils.geometry.times
import org.junit.jupiter.api.Assertions.assertEquals
import kotlin.math.roundToInt
import kotlin.test.Test


class GeometryTest {
    @Test
    fun `test vector arithmetics`() {
        val c1 = Coord(10, 10)
        val c2 = Coord(7, 11)
        val v = c1 - c2
        assertEquals(3 to -1, v)
        assertEquals(6 to -2, v + v)
        assertEquals(2 * v, v + v)
        assertEquals(2 * v, v * 2)

        assertEquals(0 to 0, v - v)
    }

    @Test
    fun `test bounding`() {
        val c1 = Coord(10, 10)
        val rSimple = Rect.bounding(listOf(c1))
        assertEquals(c1, rSimple.topLeft)
        assertEquals(c1, rSimple.bottomRight)
        assertEquals(c1, rSimple.topRight)
        assertEquals(c1, rSimple.bottomLeft)

        val rDuo = Rect.bounding(listOf(Coord(0, 10), Coord(10, 0)))
        assertEquals(Coord(0, 0), rDuo.topLeft)
        assertEquals(Coord(10, 10), rDuo.bottomRight)
        assertEquals(Coord(10, 0), rDuo.topRight)
        assertEquals(Coord(0, 10), rDuo.bottomLeft)

    }

    @Test
    fun `test vector rotation`() {
        val v = Vector(4,5)
        assertEquals(Vector(-5,4), v.rotateCW())
        assertEquals(Vector(-4,-5), v.rotate180())
        assertEquals(Vector(5,-4), v.rotateCCW())

        val v2 = Vector(10,0)
        assertEquals(Vector(0,10), v2.rotateCW())
        assertEquals(Vector(-10,0), v2.rotate180())
        assertEquals(Vector(0,-10), v2.rotateCCW())


        repeat(100) { // Random property tests
            val randomV = Vector((Math.random()*1000).roundToInt(),(Math.random()*1000).roundToInt())
            assertEquals(randomV.rotateCW().rotateCW().rotateCW().rotateCW(), randomV)
            assertEquals(randomV.rotateCCW().rotateCCW().rotateCCW().rotateCCW(), randomV)
            assertEquals(randomV.rotate180().rotate180(), randomV)

            assertEquals(randomV.rotate180(), randomV.rotateCW().rotateCW())
            assertEquals(randomV.rotate180(), randomV.rotateCCW().rotateCCW())

            // Walk in square
            val c = Coord(0,0)
            assertEquals(c, c + randomV + randomV.rotateCW() + randomV.rotate180() + randomV.rotateCCW())
        }


    }

}
