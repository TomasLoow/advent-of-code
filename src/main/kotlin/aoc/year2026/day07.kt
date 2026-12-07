package aoc.year2026

import aoc.DailyProblem
import aoc.utils.algorithms.Gauss
import aoc.utils.algorithms.SolutionNotUniqueException
import aoc.utils.extensionFunctions.nonEmptyLines
import aoc.utils.geometry.Coord
import aoc.utils.geometry.Vector
import java.lang.Integer.parseInt
import kotlin.math.roundToInt
import kotlin.time.ExperimentalTime

sealed interface Instruction {
    data class Pos(val name: String, val c: Coord) : Instruction
    data class Rel(val name: String, val p: String, val v: Vector) : Instruction
    data class Between(val name: String, val p1: String, val p2: String) : Instruction
}

class Day07Problem : DailyProblem<String>() {

    override val number = 7
    override val year = 2026
    override val name = "Lava Flows"

    private lateinit var instructions: List<Instruction>
    private lateinit var linearSystem: Gauss
    private lateinit var solvedVars: Map<String, Double>

    override fun commonParts() {
        instructions = buildList {
            getInputText().nonEmptyLines().map { line ->
                val parts = line.split(" ")
                val name = parts[0]
                if ("is at" in line) {
                    val (x, y) = parts[3].split(",").map(::parseInt)
                    add(Instruction.Pos(name, Coord(x, y)))
                } else if ("from" in line) {
                    val (x, y) = parts[2].split(",").map(::parseInt)
                    val relWhat = parts[4]
                    add(Instruction.Rel(name, relWhat, Vector(x, y)))
                } else if ("between" in line) {
                    val relWhat1 = parts[3]
                    val relWhat2 = parts[5]
                    add(Instruction.Between(name, relWhat1, relWhat2))
                }
            }
        }
        linearSystem = makeLinearSystem()
        try {
            linearSystem.solve()
        } catch (e: SolutionNotUniqueException) {
            solvedVars = e.solved
        }
    }


    private fun makeLinearSystem(): Gauss {
        val allNodes = instructions.flatMap { i ->
            when (i) {
                is Instruction.Between -> listOf(i.name, i.p1, i.p2)
                is Instruction.Pos -> listOf(i.name)
                is Instruction.Rel -> listOf(i.name, i.p)
            }
        }.toSet()
        val g = Gauss(allNodes.map { it + ".x" } + allNodes.map { it + ".y" })
        instructions.forEach { instr ->
            when (instr) {
                is Instruction.Between -> {
                    // instr.p1 + instr.p2 = 2name
                    g.addEquation(
                        mapOf(
                            (instr.p1 + ".x") to 1.0,
                            (instr.p2 + ".x") to 1.0,
                            (instr.name + ".x") to -2.0
                        ), 0.0
                    )
                    g.addEquation(
                        mapOf(
                            (instr.p1 + ".y") to 1.0,
                            (instr.p2 + ".y") to 1.0,
                            (instr.name + ".y") to -2.0
                        ), 0.0
                    )
                }

                is Instruction.Pos -> {
                    g.addEquation(mapOf((instr.name + ".x") to 1.0), instr.c.x.toDouble())
                    g.addEquation(mapOf((instr.name + ".y") to 1.0), instr.c.y.toDouble())
                }

                is Instruction.Rel -> {
                    // name = v + p
                    g.addEquation(mapOf((instr.p + ".x") to -1.0, (instr.name + ".x") to 1.0), instr.v.first.toDouble())
                    g.addEquation(
                        mapOf((instr.p + ".y") to -1.0, (instr.name + ".y") to 1.0),
                        instr.v.second.toDouble()
                    )
                }
            }
        }
        return g
    }

    override fun part1(): String {
        val x = solvedVars["SHOVEL.x"]!!.roundToInt()
        val y = solvedVars["SHOVEL.y"]!!.roundToInt()
        return "$x,$y"
    }

    override fun part2(): String {
        val x = solvedVars["X.x"]!!.roundToInt()
        val y = solvedVars["X.y"]!!.roundToInt()
        return "$x,$y"
    }
}

val day07Problem = Day07Problem()

@OptIn(ExperimentalTime::class)
fun main() {
    day07Problem.testData = false
    day07Problem.runBoth(100)
}