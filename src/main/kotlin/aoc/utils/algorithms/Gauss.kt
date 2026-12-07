package aoc.utils.algorithms

import aoc.utils.emptyMutableList
import kotlin.math.abs

class NoSolutionsExistException(message: String) : Exception(message)

/**
 * Thrown when the system has infinitely many solutions.
 * @param solved  the variables that could still be uniquely determined.
 * @param reduced the remaining equations among the underdetermined variables,
 *                reduced so each starts with a leading 1 (or 0 = nonzero would
 *                have meant NoSolutionException instead).
 */
class SolutionNotUniqueException(
    message: String,
    val solved: Map<String, Double>,
    val reduced: List<Equation>
) : Exception(message)

// Our level of precision
const val EPS = 1e-9

class Equation(val coefficients: Map<String, Double>, val rhs: Double) {
    override fun toString(): String {
        return coefficients.map { (varName, coeff) -> "$coeff*$varName" }.joinToString (separator = " + " ) + " = " + rhs
    }
}

class Gauss(private val variables: List<String>) {

    init {
        require(variables.toSet().size == variables.size) {
            "Duplicate variable names are not allowed"
        }
        require(variables.none { it[0] in "0123456789+-" }) { "Variable names should not start with a digit"}
    }


    private val equations = emptyMutableList<Equation>()

    fun addEquation(coefficients: Map<String, Double>, rhs: Double) {
        equations.add(Equation(coefficients, rhs))
    }

    /**
     * Solves the system with Gauss-Jordan elimination
     */
    fun solve(): Map<String, Double> {
        val varCount = variables.size

        // Build augmented matrix A | b
        val a = Array(equations.size) { DoubleArray(varCount + 1) }
        equations.forEachIndexed { i, equation ->
            variables.forEachIndexed { j, variable ->
                a[i][j] = equation.coefficients[variable] ?: 0.0
            }
            a[i][varCount] = equation.rhs
        }

        // Gauss-Jordan elimination with partial pivoting
        val pivotRow = IntArray(varCount) { -1 } // pivotRow[col] = row holding the pivot for col
        var row = 0
        for (col in 0 until varCount) {
            if (row >= equations.size) break
            // Pick the row with the largest absolute value in this column
            var best = row
            var bestVal = abs(a[row][col])
            for (r in row + 1 until equations.size) {
                val v = abs(a[r][col])
                if (v > bestVal) {
                    best = r
                    bestVal = v
                }
            }
            if (bestVal < EPS) continue // no pivot in this column

            if (best != row) {
                val tmp = a[row]; a[row] = a[best]; a[best] = tmp
            }

            // Normalize pivot row
            val pivot = a[row][col]
            for (j in col..varCount) a[row][j] /= pivot

            // Eliminate from other rows (Gauss-Jordan)
            for (otherRow in equations.indices) {
                if (otherRow == row) continue
                val rowsValueForPivotColumn = a[otherRow][col]
                if (rowsValueForPivotColumn != 0.0) {
                    for (j in col..varCount) {
                        a[otherRow][j] -= rowsValueForPivotColumn * a[row][j]
                    }
                }
            }

            pivotRow[col] = row
            row++
        }

        // Identify free (non-pivot) columns
        val freeCols = (0 until varCount).filter { pivotRow[it] == -1 }

        // Consistency check: a row with no pivot must be 0 = 0,
        // otherwise the system is inconsistent
        for (r in equations.indices) {
            val isPivotRow = pivotRow.contains(r)
            if (isPivotRow) continue
            var hasNonZero = false
            for (j in 0 until varCount) if (abs(a[r][j]) > EPS) {
                hasNonZero = true; break
            }
            if (!hasNonZero && abs(a[r][varCount]) > EPS) {
                throw NoSolutionsExistException("An equation reduces to 0 = ${a[r][varCount]}, so the system is inconsistent")
            }
        }

        // Collect the fully determined variables and the reduced set of remaining equations.
        val solved = mutableMapOf<String, Double>()
        val reduced = mutableListOf<Equation>()
        for (col in 0 until varCount) {
            val r = pivotRow[col]
            if (r == -1) continue
            // This pivot row determines its variable only if it involves no free variables
            val dependsOnFree = freeCols.any { abs(a[r][it]) > EPS }
            if (dependsOnFree) {
                reduced.add(rowToEquation(a[r]))
            } else {
                solved[variables[col]] = a[r][varCount]
            }
        }
        // Non-pivot rows that still carry information go into the reduced system
        for (r in equations.indices) {
            if (pivotRow.contains(r)) continue
            var hasNonZero = false
            for (j in 0 until varCount) if (abs(a[r][j]) > EPS) {
                hasNonZero = true; break
            }
            if (hasNonZero) {
                reduced.add(rowToEquation(a[r]))
            }
        }

        if (freeCols.isNotEmpty()) {
            throw SolutionNotUniqueException(
                "System is underdetermined: ${solved.size} of $varCount variables determined, ${reduced.size} reduced equations remain",
                solved,
                reduced
            )
        }
        return solved
    }

    private fun rowToEquation(row: DoubleArray): Equation {
        val nVars = row.size - 1
        val coeffs = mutableMapOf<String, Double>()
        for (j in 0 until nVars) {
            val c = row[j]
            if (abs(c) > EPS) coeffs[variables[j]] = c
        }
        return Equation(coeffs, row[nVars])
    }

}