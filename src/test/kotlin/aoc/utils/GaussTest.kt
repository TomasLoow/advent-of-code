package aoc.utils

import aoc.utils.algorithms.EPS
import aoc.utils.algorithms.Gauss
import aoc.utils.algorithms.NoSolutionsExistException
import aoc.utils.algorithms.SolutionNotUniqueException
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.function.Executable
import kotlin.test.assertFailsWith

class GaussTest {

    private fun mapOfClose(expected: Map<String, Double>, actual: Map<String, Double>) {
        assertAll(expected.map { (k, v) ->
            Executable {
                val value = requireNotNull(actual[k]) { "variable $k missing in result" }
                assertEquals(v, value, EPS, "variable $k")
            }
        })
    }

    // ---------- Unique solution ----------

    @Test
    fun `unique solution`() {
        /*
            [2  0   1] [x]   [5]
            [0  3   0] [y] = [6]
            [0  1   2] [x]   [4]
         */
        val g = Gauss(listOf("x", "y", "z"))
        g.addEquation(mapOf("x" to 2.0, "z" to 1.0), 5.0)
        g.addEquation(mapOf("y" to 3.0), 6.0)
        g.addEquation(mapOf("z" to 2.0, "y" to 1.0), 4.0)

        mapOfClose(mapOf("x" to 2.0, "y" to 2.0, "z" to 1.0), g.solve())
    }

    @Test
    fun `single variable`() {
        val g = Gauss(listOf("only"))
        g.addEquation(mapOf("only" to 4.0), 10.0)

        mapOfClose(mapOf("only" to 2.5), g.solve())
    }

    @Test
    fun `negative coefficients and rhs`() {
        /*
            [-1 2] [x]   [-8]
            [3 -1] [y] = [ 9]
         */
        val g = Gauss(listOf("x", "y"))
        g.addEquation(mapOf("x" to -1.0, "y" to 2.0), -8.0)
        g.addEquation(mapOf("x" to 3.0, "y" to -1.0), 9.0)

        mapOfClose(mapOf("x" to 2.0, "y" to -3.0), g.solve())
    }

    @Test
    fun `more equations than variables`() {
        val g = Gauss(listOf("x", "y"))
        g.addEquation(mapOf("x" to 1.0, "y" to 1.0), 4.0)
        g.addEquation(mapOf("x" to 2.0), 2.0)
        g.addEquation(mapOf("y" to 1.0), 3.0) // redundant

        mapOfClose(mapOf("x" to 1.0, "y" to 3.0), g.solve())
    }

    @Test
    fun `empty system has no variables`() {
        val g = Gauss(emptyList())
        assertEquals(emptyMap<String, Double>(), g.solve())
    }

    @Test
    fun `zero equation on rhs zero is fine`() {
        val g = Gauss(listOf("x"))
        g.addEquation(emptyMap(), 0.0) // 0 = 0
        g.addEquation(mapOf("x" to 1.0), 5.0)

        mapOfClose(mapOf("x" to 5.0), g.solve())
    }

    // ---------- No solution ----------

    @Test
    fun `inconsistent system throws NoSolutionException`() {
        val g = Gauss(listOf("x", "y"))
        g.addEquation(mapOf("x" to 1.0, "y" to 1.0), 2.0)
        g.addEquation(mapOf("x" to 1.0, "y" to 1.0), 3.0)

        val ex = assertThrows(NoSolutionsExistException::class.java) { g.solve() }
        assertTrue(ex.message.orEmpty().isNotEmpty())
    }

    // ---------- Not unique ----------

    @Test
    fun `underdetermined system returns solved and reduced`() {
        val g = Gauss(listOf("x", "y", "z"))
        g.addEquation(mapOf("x" to 1.0, "y" to 1.0, "z" to 1.0), 17.0)
        g.addEquation(mapOf("x" to 2.0, "y" to 1.0, "z" to 1.0), 22.0)

        val ex = assertFailsWith<SolutionNotUniqueException> { g.solve() }

        assertEquals(1, ex.reduced.size)
        mapOfClose(mapOf("x" to 5.0), ex.solved)

        val eq = ex.reduced[0]
        // Should be "y+z=12"
        assertEquals(12.0, eq.rhs, EPS)
        assertAll(
            { assertEquals(1.0, eq.coefficients["y"]!!, EPS) },
            { assertEquals(1.0, eq.coefficients["z"]!!, EPS) },
            { assertEquals(2, eq.coefficients.size) }
        )
    }

    @Test
    fun `variables without equations are unconstrained`() {
        val ex = assertFailsWith<SolutionNotUniqueException> { Gauss(listOf("x")).solve() }

        assertTrue(ex.solved.isEmpty())
        assertTrue(ex.reduced.isEmpty())
    }
}