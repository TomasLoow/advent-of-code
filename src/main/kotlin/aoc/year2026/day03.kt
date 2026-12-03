package aoc.year2026

import aoc.DailyProblem
import aoc.utils.extensionFunctions.allPairs
import aoc.utils.extensionFunctions.allUnorderedPairs
import aoc.utils.geometry.Array2D
import aoc.utils.geometry.Coord
import aoc.utils.geometry.Vector
import aoc.utils.geometry.rotateCW
import kotlin.math.absoluteValue
import kotlin.time.ExperimentalTime

class Day03Problem : DailyProblem<Int>() {

    override val number = 3
    override val year = 2026
    override val name = "Foggy Forest"

    private lateinit var map: Array2D<Boolean>
    private lateinit var treeCoords: List<Coord>

    override fun commonParts() {
        map = Array2D.parseFromLines(getInputText()) { it == '#' }
        treeCoords = map.allCoords.filter { map[it] }
    }


    override fun part1(): Int {
        return treeCoords.allUnorderedPairs()
            .filter { (a, b) -> (a.x != b.x) &&  (a.y != b.y) && ((b.x - a.x).absoluteValue == (b.y - a.y).absoluteValue) }  // Find top left and bottom right corners
            .count { (a, b) ->
                val c1 = Coord(a.x, b.y)
                val c2 = Coord(b.x, a.y)
                map[c1] && map[c2]
            } / 2 // Each square is counted twice, once for each diagonal
    }


    override fun part2(): Int {
        return treeCoords.allPairs()
            .filter { (a, b) -> a.x <= b.x && a.y < b.y } // Exactly one side of each square will satisfy this
            .count { (a, b) ->
                val side: Vector = b - a
                val orthogonal = side.rotateCW()
                val c1 = b + orthogonal
                val c2 = a + orthogonal
                c1 in map && c2 in map && map[c1] && map[c2]
            }
    }
}

val day03Problem = Day03Problem()

@OptIn(ExperimentalTime::class)
fun main() {
    day03Problem.testData = false
    day03Problem.runBoth(10)
}