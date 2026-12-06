@file:Suppress("unused")

package aoc.utils.geometry

import aoc.utils.extensionFunctions.nonEmptyLines
import java.io.BufferedWriter
import java.io.FileWriter
import kotlin.math.absoluteValue
import kotlin.properties.Delegates

@Suppress("UNCHECKED_CAST")
class Array2D<T : Any> {

    var height by Delegates.notNull<Int>()
    var width by Delegates.notNull<Int>()
    var rect: Rect

    internal val data: Array<Any>

    private constructor(raw: Array<Any>, width: Int, height: Int) {
        require(raw.size == height * width)
        this.width = width
        this.height = height
        this.rect = Rect(Coord(0, 0), Coord(width - 1, height - 1))
        this.data = raw
    }

    constructor(raw: Collection<T>, width: Int, height: Int) : this(raw.toTypedArray(), width, height)

    constructor(input: Collection<Collection<T>>) {
        this.height = input.size
        this.width = input.first().size
        this.rect = Rect(Coord(0, 0), Coord(width - 1, height - 1))

        val flatInput = input.flatten()
        this.data = flatInput.toTypedArray()
    }

    constructor(width: Int, height: Int, initial: T) {
        this.width = width
        this.height = height
        val capacity = width * height

        this.rect = Rect(Coord(0, 0), Coord(width - 1, height - 1))


        this.data = Array(capacity) { initial }
    }

    constructor(width: Int, height: Int, f: (Coord) -> T) {
        this.width = width
        this.height = height
        val capacity = width * height

        this.rect = Rect(Coord(0, 0), Coord(width - 1, height - 1))
        this.data = Array(capacity) { i -> f(idx2c(i)) }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as Array2D<*>
        return (height == other.height && width == other.width && data.contentEquals(other.data))
    }

    val xRange: IntRange
        get() {
            return rect.xRange
        }

    val yRange: IntRange
        get() {
            return rect.yRange
        }

    val allCoords: List<Coord>
        get() {
            return buildList {
                yRange.forEach { y ->
                    xRange.forEach { x ->
                        add(Coord(x, y))
                    }
                }
            }
        }

    internal fun c2Idx(x: Int, y: Int): Int {
        return y * width + x
    }

    internal fun c2Idx(c: Coord): Int {
        return c.y * width + c.x
    }

    internal fun idx2c(idx: Int): Coord {
        return Coord(idx % width, idx / width)
    }

    operator fun get(x: Int, y: Int): T {

        return data[c2Idx(x, y)] as T
    }

    operator fun get(c: Coord): T {
        return data[c2Idx(c)] as T
    }

    operator fun get(c: Coord, dir: Direction): List<T> {
        return c.walkInDir(dir).takeWhile { this.contains(it) }.map { this[it] }.toList()
    }

    operator fun get(c: Coord, dir: Direction, steps: Int): List<T> {
        return c.walkInDir(dir).takeWhile { this.contains(it) }.take(steps).map { this[it] }.toList()
    }

    /** Extract a sub array */
    operator fun get(r: Rect): Array2D<T> {
        val newHeight = r.height
        val newWidth = r.width
        val raw = buildList {
            r.yRange.forEach { y ->
                r.xRange.forEach { x ->
                    add(this@Array2D[x, y])
                }
            }
        }
        return Array2D(raw, newWidth, newHeight)
    }

    operator fun set(x: Int, y: Int, value: T) {
        data[c2Idx(x, y)] = value as Any
    }

    operator fun set(c: Coord, value: T) {
        data[c2Idx(c)] = value as Any
    }

    /** Sets all elements in a rectangular grid to the same value */
    operator fun set(r: Rect, value: T) {
        r.yRange.forEach { y ->
            val startIdx = c2Idx(r.xRange.first, y)
            val lastIdx = c2Idx(r.xRange.last, y)
            java.util.Arrays.fill(data, startIdx, lastIdx + 1, value)
        }
    }

    /** Sets all elements at a given collection of coordinates to the same value */
    operator fun set(coords: Iterable<Coord>, value: T) {
        coords.map { c2Idx(it) }.forEach { idx -> data[idx] = value as Any }
    }

    fun modifyArea(r: Rect, mod: (T) -> T) {
        r.yRange.forEach { y ->
            val startIdx = c2Idx(r.xRange.first, y)
            val lastIdx = c2Idx(r.xRange.last, y)
            (startIdx..lastIdx).forEach { idx: Int ->

                data[idx] = mod(data[idx] as T) as Any
            }
        }
    }

    operator fun contains(c: Coord): Boolean {
        return c in rect
    }

    fun onEdge(c: Coord): Boolean {
        return (c.x == 0 || c.y == 0 || c.x == this.width - 1 || c.y == this.height - 1)
    }


    @Suppress("unused")
    fun onCorner(c: Coord): Boolean {
        return (c.x == 0 || c.x == this.width - 1) && (c.y == 0 || c.y == this.height - 1)

    }

    fun neighbourCoords(c: Coord, diagonal: Boolean = true): List<Coord> {
        val pattern = if (diagonal) stepsWithDiagonals else stepsWithoutDiagonals
        val idx = c2Idx(c)

        val edge = onEdge(c)
        val result = ArrayList<Coord>(pattern.size)
        for (step in pattern) {
            val nIdx = idx + step
            if (!edge || nIdx >= 0 && nIdx < data.size && ((nIdx % width) - c.x).absoluteValue <= 1) {
                result.add(idx2c(nIdx))
            }
        }
        return result
    }

    fun neighbourValues(c: Coord, diagonal: Boolean = true): List<T> {
        val pattern = if (diagonal) stepsWithDiagonals else stepsWithoutDiagonals
        val idx = c2Idx(c)

        val edge = onEdge(c)
        val result = ArrayList<T>(pattern.size)
        for (step in pattern) {
            val nIdx = idx + step
            if (!edge || nIdx >= 0 && nIdx < data.size && ((nIdx % width) - c.x).absoluteValue <= 1) {
                result.add(data[nIdx] as T)
            }
        }
        return result

    }

    fun neighbourCoordsAndValues(c: Coord, diagonal: Boolean = true): Map<Coord, T> {
        return neighbourCoords(c, diagonal).associateWith { coordinate -> get(coordinate) }
    }

    fun <R : Any> map(function: (T) -> R): Array2D<R> {
        val mapped = Array<Any>(data.size) { function(data[it] as T) }
        return Array2D(mapped, width, height)
    }

    fun <R : Any> mapIndexed(function: (Coord, T) -> R): Array2D<R> {
        val bounds = rect
        val size = data.size
        var index = 0
        val mapped = arrayOfNulls<Any>(size)
        loop@ for (y in bounds.yRange) for (x in bounds.xRange) {
            if (index == size) break@loop
            mapped[index] = function(Coord(x, y), data[index] as T)
            index++
        }
        return Array2D(mapped as Array<Any>, width, height)
    }

    /** like mapIndexed but saves the data into an already existing array. Nice for performance. */
    fun <R : Any> mapIndexedInto(intoArray: Array2D<R>, function: (Coord, T) -> R) {
        require(rect == intoArray.rect) { "Arrays must have same dimensions" }
        this.forEach { c, v ->
            intoArray[c] = function(c, v)
        }
    }

    /** like map but saves the data into an already existing array. Nice for performance. */
    fun <R : Any> mapInto(intoArray: Array2D<R>, function: (T) -> R) {
        require(rect == intoArray.rect) { "Arrays must have same dimensions" }
        this.forEach { c, v ->
            intoArray[c] = function(v)
        }
    }


    fun countIndexedByCoordinate(function: (Coord, T) -> Boolean): Int {
        var counter = 0
        data.forEachIndexed { idx, v ->
            if (function(idx2c(idx), v as T)) counter++
        }
        return counter
    }

    fun count(function: (T) -> Boolean): Int {
        return data.count { function(it as T) }
    }


    /**
     * Searches through a 2D grid and finds the first element, along with its coordinate,
     * that satisfies the given condition.
     *
     * @param function A predicate function that takes a `Coord` (coordinate) and a value of type `T`.
     *                 Returns `true` if the current element matches the condition, `false` otherwise.
     * @return A `Pair` consisting of the coordinate (`Coord`) and the value (`T`) of the first matching element,
     *         or `null` if no element satisfies the given condition.
     */
    fun findFirstIndexedByCoordinate(function: (Coord, T) -> Boolean): Pair<Coord, T>? {
        repeat(height) { y ->
            repeat(width) { x ->
                val coord = Coord(x, y)
                val value = this[x, y]
                if (function(coord, value)) return Pair(coord, value)
            }
        }
        return null
    }

    fun findFirst(function: (T) -> Boolean): Pair<Coord, T>? {
        repeat(data.size) { idx ->
            val value = data[idx] as T
            if (function(value)) return Pair(idx2c(idx), value)
        }
        return null
    }

    fun coordOfFirst(value: T): Coord? {
        repeat(data.size) { idx ->
            if (data[idx] == value) return idx2c(idx)
        }
        return null
    }

    fun <Q> mapAndFilterToListByNotNull(block: (Coord, T) -> Q?): List<Q> {
        return buildList {
            data.forEachIndexed { index, value ->
                val r = block(idx2c(index), value as T)
                if (r != null) add(r)
            }
        }
    }

    fun filterToList(function: (Coord, T) -> Boolean): List<Pair<Coord, T>> {
        return mapAndFilterToListByNotNull { c, v ->
            if (function(c, v)) Pair(c, v) else null
        }
    }

    fun forEach(block: (Coord, T) -> Any) {
        data.forEachIndexed { index, value ->
            block(idx2c(index), value as T)
        }
    }

    fun floodFill(coord: Coord): Set<Coord> {
        val v = get(coord)
        val filled = mutableSetOf(coord)
        val toVisitQueue = ArrayDeque<Coord>()
        toVisitQueue.addLast(coord)
        while (toVisitQueue.isNotEmpty()) {
            val possibleCoord = toVisitQueue.removeFirst()
            for (neighbour in neighbourCoords(possibleCoord, diagonal = false)) {
                if (get(neighbour) == v && filled.add(neighbour)) toVisitQueue.addLast(neighbour)
            }
        }
        return filled
    }

    fun show(renderer: (T) -> String): String {
        return buildString {
            rect.yRange.forEach { y ->
                rect.xRange.forEach { x ->
                    append(renderer(this@Array2D[x, y]))
                }
                append('\n')
            }
        }
    }

    fun print(renderer: (T) -> String) {
        print(show(renderer))
    }

    fun cursor(coord: Coord, wrapping: Boolean = false): Cursor<T> {
        return if (wrapping) WrappingCursor(this, coord)
        else Cursor(this, coord)
    }

    fun clone(): Array2D<T> {
        return Array2D(this.data.toList() as List<T>, this.width, this.height)
    }

    fun shiftDown(lines: Int, fill: T) {
        require(lines <= height) { "Cannot shift more lines that array height" }
        val shift = width * lines
        System.arraycopy(data, 0, data, shift, data.size - shift)
        java.util.Arrays.fill(data, 0, shift, fill)
    }

    fun shiftUp(lines: Int, fill: T) {
        require(lines <= height) { "Cannot shift more lines that array height" }
        val shift = width * lines
        System.arraycopy(data, shift, data, 0, data.size - shift)
        java.util.Arrays.fill(data, data.size - shift, data.size, fill)
    }

    fun shiftLeft(columns: Int, fill: T) {
        require(columns in 0..width) { "Cannot shift more columns that array width" }
        for (y in 0 until height) {
            val start = y * width
            System.arraycopy(data, start + columns, data, start, width - columns)
            java.util.Arrays.fill(data, start + width - columns, start + width, fill)
        }
    }

    fun shiftRight(columns: Int, fill: T) {
        require(columns in 0..width) { "Cannot shift more columns that array width" }
        for (y in 0 until height) {
            val start = y * width
            System.arraycopy(data, start, data, start + columns, width - columns)
            java.util.Arrays.fill(data, start, start + columns, fill)
        }
    }

    @Suppress("unused")
    fun toImage(numColors: Int, filename: String, func: (T) -> Int) {
        val bw = BufferedWriter(FileWriter(filename))
        bw.write("P2\n")
        bw.write("${this.width} ${this.height}\n")
        bw.write("$numColors\n")
        bw.write("\n")

        yRange.forEach { y ->
            xRange.forEach { x ->
                bw.write("${func(this[x, y])} ")
            }
            bw.write("\n")
        }
        bw.close()
    }

    /**
     * Returns the coordinates within a specified Manhattan distance from a given coordinate.
     *
     * @param c Center coordinate.
     * @param d Maximum Manhattan distance.
     * @return List of coordinates within the distance.
     */
    fun coordsWithin(c: Coord, d: Int): List<Coord> {
        return buildList {
            for (dx in -d..d) {
                val remainingDist = d - kotlin.math.abs(dx)
                for (dy in -remainingDist..remainingDist) {
                    val new = Coord(c.x + dx, c.y + dy)
                    if (new in this@Array2D) {
                        add(new)
                    }
                }
            }
        }
    }

    fun sumInRect(r: Rect, function: (T) -> Int): Int {
        return r.allCoords.sumOf { c -> function(this[c]) }
    }

    private val stepsWithDiagonals: IntArray by lazy {
        intArrayOf(
            width,
            width - 1,
            width + 1,
            1,
            -1,
            -(width),
            -(width - 1),
            -(width + 1),
        )
    }

    private val stepsWithoutDiagonals: IntArray by lazy {
        intArrayOf(
            width,
            1,
            -1,
            -width,
        )
    }

    companion object {

        fun <T : Any> parseFromLines(string: String, charParser: (Char) -> T): Array2D<T> {
            val lines = string.nonEmptyLines()
            return Array2D(lines.map { line ->
                line.map(charParser)
            })
        }

        fun renderBool(a: Boolean): String = if (a) "█" else " "
        fun renderInt(a: Int): String = a.toString()
        fun renderChar(a: Char): String = a.toString()
    }

    override fun hashCode(): Int {
        var result = rect.hashCode()
        result = 31 * result + height
        result = 31 * result + width
        return result
    }

    /**
     * Produces the edge coordinates of the Array, starting at Coord(0,0) (top left) and moving clockwise
     */
    fun edgeCoordsCW(): Sequence<Coord> {
        check((height > 1) && (width > 1)) { "Too smol" }
        return sequence {
            for (x in 0 until width) yield(Coord(x, 0))
            for (y in 1 until height) yield(Coord(width - 1, y))
            for (x in width - 2 downTo 0) yield(Coord(x, height - 1))
            for (y in height - 2 downTo 1) yield(Coord(0, y))
        }
    }
}

fun showCharArray(a: Array2D<Char>) = a.show { it.toString() }
fun showIntArray(a: Array2D<Int>) = a.show { it.toString() }
fun showBooleanArray(a: Array2D<Boolean>) = a.show { if (it) "█" else " " }

fun printCharArray(a: Array2D<Char>) = println(showCharArray(a))
fun printIntArray(a: Array2D<Int>) = println(showIntArray(a))
fun printBooleanArray(a: Array2D<Boolean>) = println(showBooleanArray(a))
