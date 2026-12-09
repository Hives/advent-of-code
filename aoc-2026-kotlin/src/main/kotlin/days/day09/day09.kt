package days.day09

import days.day09.DirectionStatus.*
import lib.CompassDirection
import lib.Grid
import lib.Reader
import lib.Vector
import lib.atOrNull
import lib.cells
import lib.checkAnswer
import lib.time
import kotlin.collections.contains
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day09/input.txt").grid()
    val (part1, part2) = Reader("/day09/answers.txt").longs()
    val exampleInput1 = Reader("/day09/example-1.txt").grid()
    val exampleInput2 = Reader("/day09/example-2.txt").grid()

    time(message = "Part 1", warmUp = 0, iterations = 2) {
        part1(input)
    }.checkAnswer(part1)

    time(message = "Part 2", warmUp = 0, iterations = 2) {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: Grid<Char>): Long {
    return getPrintCost(partiallyComplete(input))
}

fun part2(input: Grid<Char>): Long {
    val grid = partiallyComplete(input).map { it.toMutableList() }

    val track = grid.cells()
        .filter { (_, c) -> c == '.' }
        .map { (v, _) -> Pair<Vector, MutableList<Char>?>(v, null) }
        .toMutableList()

    var i = 0

    while (i < track.size) {
        val (v, poss) = track[i]
        val newPoss = (poss ?: grid.getPlus(v).allPoss()).toMutableList()
        if (newPoss.isNotEmpty()) {
            val selected = newPoss.removeLast()
            grid[v.y.toInt()][v.x.toInt()] = selected
            track[i] = Pair(v, newPoss)

            val smallLoop = grid.isSmallLoop(v)

            if (!smallLoop) {
                i += 1
            }
        } else {
            track[i] = Pair(v, newPoss)
            while (track[i].second?.isEmpty() ?: false) {
                val (v, _) = track[i]
                grid[v.y.toInt()][v.x.toInt()] = '.'
                track[i] = Pair(v, null)
                i -= 1
            }
        }
    }

    return getPrintCost(grid)
}

fun Grid<Char>.isSmallLoop(v: Vector): Boolean {
    if (cells().none { (_, c) -> c == '.' }) return false

    val c = atOrNull(v)

    if (!listOf('J', 'L', 'F', '7', '|', '-').contains(c)) {
        throw Error("Invoked Grid.isSmallLoop with char $c at $v")
    }
    var d: CompassDirection = when {
        listOf('J', 'L', '|').contains(c) -> CompassDirection.N
        listOf('F', '7').contains(c) -> CompassDirection.S
        else -> CompassDirection.E
    }
    var current = v
    while (true) {
        current += d
        val c = atOrNull(current)
        if (current == v) return true
        if (c == '.') return false
        if (!listOf('J', 'L', 'F', '7', '|', '-').contains(c)) {
            throw Error("encountered invalid char $c at $current while looping")
        }
        when (c) {
            'J' -> {
                d = when (d) {
                    CompassDirection.S -> CompassDirection.W
                    CompassDirection.E -> CompassDirection.N
                    else -> throw Error("Reached char $c by invalid direction $d")
                }
            }
            'F' -> {
                d = when (d) {
                    CompassDirection.W -> CompassDirection.S
                    CompassDirection.N -> CompassDirection.E
                    else -> throw Error("Reached char $c by invalid direction $d")
                }
            }
            'L' -> {
                d = when (d) {
                    CompassDirection.W -> CompassDirection.N
                    CompassDirection.S -> CompassDirection.E
                    else -> throw Error("Reached char $c by invalid direction $d")
                }
            }
            '7' -> {
                d = when (d) {
                    CompassDirection.E -> CompassDirection.S
                    CompassDirection.N -> CompassDirection.W
                    else -> throw Error("Reached char $c by invalid direction $d")
                }
            }
            // '|' & '-' direction stays the same
        }
    }
}

fun partiallyComplete(input: Grid<Char>): Grid<Char> {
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

    return grid
}

fun getPrintCost(grid: Grid<Char>): Long {
    return grid.cells().sumOf { (v, c) ->
        val base = when (c) {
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
    fun allPoss(): List<Char> {
        val output = mutableListOf<Char>()

        if (listOf(
                (linksDown + '.').contains(up),
                (linksUp + '.').contains(down),
                (blocksRight + '.').contains(left),
                (blocksLeft + '.').contains(right),
            ).all { it }
        ) output += '|'

        if (listOf(
                (blocksDown + '.').contains(up),
                (blocksUp + '.').contains(down),
                (linksLeft + '.').contains(right),
                (linksRight + '.').contains(left),
            ).all { it }
        ) output += '-'

        if (listOf(
                (linksDown + '.').contains(up),
                (blocksUp + '.').contains(down),
                (linksLeft + '.').contains(right),
                (blocksRight + '.').contains(left),
            ).all { it }
        ) output += 'L'

        if (listOf(
                (linksDown + '.').contains(up),
                (blocksUp + '.').contains(down),
                (blocksLeft + '.').contains(right),
                (linksRight + '.').contains(left),
            ).all { it }
        ) output += 'J'

        if (listOf(
                (blocksDown + '.').contains(up),
                (linksUp + '.').contains(down),
                (linksLeft + '.').contains(right),
                (blocksRight + '.').contains(left),
            ).all { it }
        ) output += 'F'

        if (listOf(
                (blocksDown + '.').contains(up),
                (linksUp + '.').contains(down),
                (blocksLeft + '.').contains(right),
                (linksRight + '.').contains(left),
            ).all { it }
        ) output += '7'

        return output
    }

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

fun Grid<Char>.getPlus(v: Vector): Plus {
    return Plus(
        center = atOrNull(v)!!,
        up = atOrNull(v + CompassDirection.N),
        down = atOrNull(v + CompassDirection.S),
        left = atOrNull(v + CompassDirection.W),
        right = atOrNull(v + CompassDirection.E),
    )
}

fun Grid<Char>.getPlus(x: Int, y: Int): Plus {
    val v = Vector(x, y)
    return getPlus(v)
}
