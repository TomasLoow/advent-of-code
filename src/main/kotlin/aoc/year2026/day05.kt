package aoc.year2026

import aoc.DailyProblem
import aoc.utils.parseOneLineOfSeparated
import java.lang.Integer.parseInt
import kotlin.time.ExperimentalTime

private sealed interface Button {
    fun push(value: Int): Int

    fun pushWithLimit(value: Int): Int {
        val newVal = this.push(value)
        return if (newVal > 9999) value else newVal
    }

    class Append(val value: Int) : Button {
        override fun push(value: Int): Int = value * 10 + this.value
    }

    class Mult(val value: Int) : Button {
        override fun push(value: Int): Int = value * this.value
    }

    class Div(val value: Int) : Button {
        override fun push(value: Int): Int = value / this.value
    }

    class Replace(val from: String, val to: String) : Button {
        override fun push(value: Int): Int = parseInt(value.toString().replace(from, to))
    }

    data object Oct : Button {
        override fun push(value: Int): Int {
            val octalString = value.toString(8)
            return parseInt(octalString, 10)
        }
    }

    data object Backspace : Button {
        override fun push(value: Int): Int = value / 10
    }
}


class Day05Problem : DailyProblem<Int>() {

    override val number = 5
    override val year = 2026
    override val name = "Rhythmic Factory"

    private lateinit var buttons: List<Button>

    override fun commonParts() {
        fun parseButton(str: String): Button {
            if ("oct" in str) return Button.Oct
            if ("bksp" in str) return Button.Backspace
            if ("/" in str) return Button.Div(str[2].toString().toInt())
            if ("*" in str) return Button.Mult(str[2].toString().toInt())
            if ("->" in str) return Button.Replace(str[1].toString(), str[4].toString())
            return Button.Append(str[1].toString().toInt())
        }

        buttons = parseOneLineOfSeparated(getInputText(), ::parseButton, " ")
    }


    override fun part1(): Int {
        var set = setOf(0)
        repeat(3) {
            set = set.flatMap { v -> buttons.map { b -> b.push(v) } }.toSet()
        }
        return set.sum()
    }


    override fun part2(): Int {
        val set = mutableSetOf(0)
        val havePushed = mutableSetOf<Int>()
        while (true) {
            val size = set.size
            set.addAll(set.flatMap { v ->
                if (v in havePushed) emptyList<Int>()
                else {
                    havePushed.add(v)
                    buttons.map { b -> b.pushWithLimit(v) }
                }
            })
            if (set.size == size) break
        }
        return set.sum()
    }
}

val day05Problem = Day05Problem()

@OptIn(ExperimentalTime::class)
fun main() {
    day05Problem.testData = false
    day05Problem.runBoth(1000)
}