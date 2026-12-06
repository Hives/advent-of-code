package days.day06

import lib.Grid
import lib.Reader
import lib.Vector
import lib.atOrNull
import lib.cells
import lib.checkAnswer
import lib.flip
import lib.time
import kotlin.math.sqrt
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day06/input.txt").strings()
    val (part1, part2) = Reader("/day06/answers.txt").strings()
    val exampleInput1 = Reader("/day06/example-1.txt").strings()

    time(message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

    time(message = "Part 2") {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: List<String>): String {
    val grid = getGrid(input)
    val x = (grid.size - 1) / 2
    return grid[x][x].toString()
}

fun part2(input: List<String>): String {
    val grid = getGrid(input)
    val gridOriented = grid.flip().reversed()
    val point1 = gridOriented.cells().find { (_, v) -> v == 1 }!!.first
    val point2026 = gridOriented.cells().find { (_, v) -> v == 2026 }!!.first
    val translatedPoint2026 = (Vector(47, 30) - point1) + point2026
    return "${translatedPoint2026.x},${translatedPoint2026.y}"
}

fun getGrid(input: List<String>): Grid<Int> {
    val allConnections = getAllConnectionsMap(input).toMutableMap()
    val size = sqrt(allConnections.size.toDouble()).toInt()
    require(size * size == allConnections.size)

    val corners = allConnections.filter { it.value.size == 2 }.toList()

    val grid = List(size) { MutableList(size) { 0 } }

    grid[0][0] = corners[0].first
    grid[0][1] = corners[0].second[0]
    grid[1][0] = corners[0].second[1]
    allConnections.remove(grid[0][0])
    allConnections.remove(grid[0][1])
    allConnections.remove(grid[1][0])

    var p = Vector(0, 1)
    var directionOfTravel = "down"

    do {
        if (directionOfTravel == "down") {
            when {
                p.y == size - 1L -> {
                    p += Vector(1, 0)
                    directionOfTravel = "up"
                }

                p.x == 0L -> {
                    p += Vector(0, 1)
                    directionOfTravel = "up"
                }

                else -> {
                    p += Vector(-1, 1)
                }
            }
        } else {
            when {
                p.x == size - 1L -> {
                    p += Vector(0, 1)
                    directionOfTravel = "down"
                }

                p.y == 0L -> {
                    p += Vector(1, 0)
                    directionOfTravel = "down"
                }

                else -> {
                    p += Vector(1, -1)
                }
            }
        }

        val isEdge = p.x == 0L || p.x == size - 1L || p.y == 0L || p.y == size - 1L

        val neighbours = listOfNotNull(
            grid.atOrNull(p + Vector(0, -1)),
            grid.atOrNull(p + Vector(-1, 0))
        )

        val v = allConnections.toList()
            .let {
                if (isEdge) it.filter { it.second.size <= 3 }
                else it
            }
            .single { it.second.containsAll(neighbours) }
            .first
        
        grid[p.y.toInt()][p.x.toInt()] = v
        allConnections.remove(v)

    } while (p != Vector(size - 1L, size - 1L))

    return grid
}

fun getAllConnectionsMap(input: List<String>): Map<Int, List<Int>> {
    val connectionMap = parse(input)
    val allConnections = mutableMapOf<Int, MutableSet<Int>>()
    connectionMap.forEach { (a, bs) ->
        if (a in allConnections) allConnections[a]?.addAll(bs)
        else allConnections[a] = bs.toMutableSet()
        bs.forEach { b ->
            if (b in allConnections) allConnections[b]?.add(a)
            else allConnections[b] = mutableSetOf(a)
        }
    }
    return allConnections.toList()
        .map { (a, bs) -> a to bs.sorted() }
        .sortedBy { it.first }
        .toMap()
}

fun parse(input: List<String>) =
    input.associate { s ->
        s.split("-").let { (a, b) ->
            a.toInt() to b.split(",").map { it.toInt() }
        }
    }
