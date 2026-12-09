package days.day09

import days.day09.DirectionStatus.*
import lib.CompassDirection
import lib.Grid
import lib.Reader
import lib.Vector
import lib.atOrNull
import lib.cells
import lib.checkAnswer
import lib.printy
import lib.time
import kotlin.collections.contains
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day09/input.txt").grid()
    val (part1, part2) = Reader("/day09/answers.txt").longs()
    val exampleInput1 = Reader("/day09/example-1.txt").grid()
    val exampleInput2 = Reader("/day09/example-2.txt").grid()

    time(message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

    exitProcess(0)

    time(message = "Part 2") {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: Grid<Char>): Long {
    val grid = input.map { it.toMutableList() }

    var changed: Boolean
    do {
        changed = false
        grid.forEachIndexed { y, row ->
            row.indices.forEach { x ->
                val plus = grid.getPlus(x, y)
                val sub = plus.sub()
                sub?.also {
                    changed = true
                    grid[y][x] = it
                }
            }
        }
    } while (changed)

    return getPrintCost(grid)
}

fun getPrintCost(grid: Grid<Char>): Long {
    return grid.cells().sumOf { (v, c) ->
        val base = when(c) {
            '|' -> 2
            '-' -> 3
            'F' -> 5
            '7' -> 7
            'L' -> 11
            'J' -> 13
            else -> 0
        }
        val posFactor = 1 + v.y + (1_000 * v.x)
        base * posFactor
    }
}

val linksDown = listOf('|', 'F', '7')
val blocksDown = listOf(null, '#', '-', 'J', 'L')
val linksUp = listOf('|', 'L', 'J')
val blocksUp = listOf(null, '#', '-', 'F', '7')
val linksRight = listOf('-', 'L', 'F')
val blocksRight = listOf(null, '#', '|', 'J', '7')
val linksLeft = listOf('-', 'J', '7')
val blocksLeft = listOf(null, '#', '|', 'F', 'L')

enum class DirectionStatus {
    YES, BLOCKED, DUNNO
}

data class Plus(val center: Char, val up: Char?, val down: Char?, val left: Char?, val right: Char?) {
    fun sub(): Char? {
        if (center != '.') return null

        val ds = mutableMapOf(
            "left" to DUNNO,
            "right" to DUNNO,
            "up" to DUNNO,
            "down" to DUNNO
        )

        if (linksDown.contains(up)) ds["up"] = YES
        if (blocksDown.contains(up)) ds["up"] = BLOCKED
        if (linksUp.contains(down)) ds["down"] = YES
        if (blocksUp.contains(down)) ds["down"] = BLOCKED
        if (linksRight.contains(left)) ds["left"] = YES
        if (blocksRight.contains(left)) ds["left"] = BLOCKED
        if (linksLeft.contains(right)) ds["right"] = YES
        if (blocksLeft.contains(right)) ds["right"] = BLOCKED

        val yeses = ds.filter { it.value == YES }.map { it.key }
        val notBlockeds = ds.filterNot { it.value == BLOCKED }.map { it.key }

        val connections = when {
            yeses.size == 2 -> yeses
            notBlockeds.size == 2 -> notBlockeds
            else -> null
        }?.sorted()

        return connections?.let { cs ->
            when (cs) {
                listOf("down", "up") -> '|'
                listOf("left", "right") -> '-'
                listOf("right", "up") -> 'L'
                listOf("left", "up") -> 'J'
                listOf("down", "left") -> '7'
                listOf("down", "right") -> 'F'
                else -> throw Error("Uh oh")
            }
        }
    }
}

fun Grid<Char>.getPlus(x: Int, y: Int): Plus {
    val v = Vector(x, y)
    return Plus(
        center = atOrNull(v)!!,
        up = atOrNull(v + CompassDirection.N),
        down = atOrNull(v + CompassDirection.S),
        left = atOrNull(v + CompassDirection.W),
        right = atOrNull(v + CompassDirection.E),
    )
}

fun part2(input: Grid<Char>): Long {
    TODO()
}
