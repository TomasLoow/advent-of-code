package aoc.year2026

import aoc.DailyProblem
import aoc.utils.emptyMutableMap
import aoc.utils.extensionFunctions.flip
import aoc.utils.extensionFunctions.mutate
import aoc.utils.extensionFunctions.nonEmptyLines
import aoc.utils.geometry.Array2D
import aoc.utils.geometry.Coord
import java.lang.Integer.parseInt
import kotlin.math.absoluteValue
import kotlin.math.sign
import kotlin.time.ExperimentalTime

private typealias Node = Int

class Day6Problem : DailyProblem<String>() {

    override val number = 6
    override val year = 2026
    override val name = "Problem name"

    private lateinit var connections: MutableMap<Node, Set<Node>> // Real input is a 41x41 grid
    private lateinit var nodes: List<Node> // Real input is a 41x41 grid
    private lateinit var corners: List<Node>
    private lateinit var cornersAndEdges: List<Node>
    private lateinit var distanceFromEdge: MutableMap<Node, Int>
    private lateinit var map: Array2D<Node>

    override fun commonParts() {
        val pairs = getInputText().nonEmptyLines().flatMap { line ->
            val (fromS, tos) = line.split("-")
            val from = parseInt(fromS)
            tos.split(",").map(::parseInt).map { to -> Pair(from, to) }
        }
        val pairsBothDir = (pairs + pairs.map { it.flip() })

        connections = emptyMutableMap()
        pairsBothDir.forEach { (a, b) ->
            connections.mutate(a, emptySet()) { it + b }
            connections.mutate(b, emptySet()) { it + a }
        }
        nodes = connections.keys.toList()

        corners = connections.filter { it.value.size == 2 }.map { it.key }
        cornersAndEdges =
            connections.filter { it.value.size == 3 }.map { it.key } + corners

        distanceFromEdge = emptyMutableMap()
        cornersAndEdges.forEach { n -> distanceFromEdge[n] = 0 }
        (1..20).forEach { dist ->
            nodes.filter { it !in distanceFromEdge }.filter { n ->
                connections[n]!!.any { neigh -> neigh in distanceFromEdge && distanceFromEdge[neigh] == dist - 1 }
            }.forEach { n -> distanceFromEdge[n] = dist }
        }
        map = constructMap()
    }


    private fun constructMap(): Array2D<Node> {
        val map = Array2D(41, 41, 0) // zero means unknown
        // Place corner pieces clockwise starting with a random corner at 0,0
        map[Coord.origin] = corners.first()
        var lastPlaced = corners.first()
        val toPlace = cornersAndEdges.toMutableSet()
        toPlace.remove(lastPlaced)

        map.edgeCoordsCW().drop(1).forEach { c ->
            val candidates = toPlace.filter { it in connections[lastPlaced]!! }
            val n = candidates.first()
            map[c] = n
            toPlace.remove(n)
            lastPlaced = n
        }
        // All corner pieces placed
        // Now every placed piece will have at most one empty spot, loop though and fill.
        (1..20).forEach { dFromEdge ->
            val previousLayerNodes = distanceFromEdge.filter { it.value == dFromEdge - 1 }.map { it.key }
            val nodesToPlaceInThisLayer =
                distanceFromEdge.filter { it.value == dFromEdge }.map { it.key }.toMutableSet()

            previousLayerNodes.forEach { placed ->
                val (placedCoord, _) = map.findFirst { it == placed }!!
                val empty = map.neighbourCoords(placedCoord, diagonal = false).filter { n -> map[n] == 0 }
                // check(empty.size < 2)  //Since we are filling in layer by layer from the outside this should never be more than one.
                if (empty.size == 1) {  // can be 0 in corners
                    val emptyCoord = empty.first()
                    val nodesToPlace = nodesToPlaceInThisLayer.filter { it in connections[placed]!! }
                    // check(nodesToPlace.size == 1)
                    val nodeToPlace = nodesToPlace.first()
                    map[emptyCoord] = nodeToPlace
                    nodesToPlaceInThisLayer.remove(nodeToPlace)
                }
            }

        }
        return map
    }

    /**
     * Computes an affine coordinate transform from the known coordinate mappings.
     *
     * Note this is not a fully generalized function, it will fail on some inputs.
     */
    private fun findAffineTransform(knownMappings: List<Pair<Coord, Coord>>): ((Coord) -> Coord) {
        check(knownMappings.size > 1)
        /*
         * A*from + b = to
         */

        // Get rid of b
        val (from1, to1) = knownMappings[0]
        val (from2, to2) = knownMappings[1]
        val f = from1 - from2
        val t = to1 - to2
        /*
         * A*(f1-f2) = (t1-b) - (t2-b) = t1-t2
         * A*f = t
         */


        // find A matrix
        if (f.first == f.second) {
            // We cannot find the chirality using the simple inspection case, lets try with the next known in the list and hope we have better luck!
            return findAffineTransform(knownMappings.drop(1))
        }
        /*  Let's name the matrix elements
            [p,q] * [f.x]  = [t.x]
            [r,s] * [f.y]  = [t.y]
         */
        var (p, q, r, s) = listOf(0, 0, 0, 0)
        // We know A is a k*90deg rotation for some k plus maybe a mirroring, so either p=s=0 or r=q=0 and the other two elements are -1 or 1
        if (f.first.absoluteValue == t.first.absoluteValue) {  // Identity, mirrored in one axis or 180deg rotation
            if (f.first.sign == t.first.sign) p = 1 else p = -1
            if (f.second.sign == t.second.sign) s = 1 else s = -1
        } else if (f.first.absoluteValue == t.second.absoluteValue) {  //Rotation 90deg either dir, or mirrored along a diagonal
            if (f.first.sign == t.second.sign) r = 1 else r = -1
            if (f.second.sign == t.first.sign) q = 1 else q = -1
        }

        // create the "matrix" (linear transform to be more correct)
        fun aMatrix(c: Coord): Coord {
            return Coord(
                c.x * p + c.y * q,
                c.x * r + c.y * s
            )
        }
        // reconstruct b now that A is known.
        val b = to1 - aMatrix(from1)
        // Create the affine transform
        val affine: (Coord) -> Coord = { v -> aMatrix(v) + b }
        //check(knownMappings.all { affine(it.first) == it.second })
        return affine
    }


    override fun part1(): String {
        return map[20, 20].toString()
    }

    override fun part2(): String {
        if (testData) return "" // TODO
        val known = buildMap {
            (listOf(1, 2, 3)).forEach { num ->
                put(num, map.findFirstIndexedByCoordinate { _, t -> t == num }!!.first)
            }
        }
        val trans = findAffineTransform(
            listOf(
                Pair(known[1]!!, Coord(47, 30)),
                Pair(known[2]!!, Coord(29, 59)),
                Pair(known[3]!!, Coord(56, 35)),
            )
        )

        val posOf2026inMap = map.findFirstIndexedByCoordinate { _, t -> t == 2026 }!!.first

        val finalPosOf2026 = trans(posOf2026inMap)
        return "${finalPosOf2026.x},${finalPosOf2026.y}"
    }
}

val day06Problem = Day6Problem()

@OptIn(ExperimentalTime::class)
fun main() {
    day06Problem.testData = false
    day06Problem.runBoth(1000)
}