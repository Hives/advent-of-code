package days.day10

import lib.CompassDirection
import lib.Grid
import lib.Reader
import lib.Vector
import lib.atOrNull
import lib.cells
import lib.checkAnswer
import lib.time
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day10/input.txt").string()
    val (part1, part2) = Reader("/day10/answers.txt").longs()
    val exampleInput1 = Reader("/day10/example-1.txt").string()

    time(message = "Part 1", iterations = 10, warmUp = 10) {
        part1(input)
    }.checkAnswer(part1)

    time(message = "Part 2", iterations = 1, warmUp = 0) {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: String): Long {
    val grids = parse(input)
    return grids.map { solve(it).toLong() }
        .fold(1L) { acc, n -> acc * n }
}

fun solve(grid: Grid<Char>): Int {
    val starts = grid.cells().filter { (_, c) -> c == '@' }.map { (v, _) -> v }
    val ends = grid.cells().filter { (_, c) -> c == 'S' }.map { (v, _) -> v }
    return starts.zip(ends).sumOf { (start, end) ->
        aStar(grid, start, end)
    }
}

fun aStar(grid: Grid<Char>, start: Vector, end: Vector): Int {
    val ds = mutableMapOf(end to 0)
    var frontier = setOf(end)
    var d = 0
    while (frontier.isNotEmpty()) {
        d += 1
        val newFrontier = frontier.flatMap { v ->
            v.neighbours.filter { neighbour ->
                listOf('.', '@').contains(grid.atOrNull(neighbour)) &&
                        !ds.contains(neighbour)
            }
        }.toSet()
        newFrontier.forEach { ds[it] = d }
        frontier = newFrontier
    }

    fun h(v: Vector) = ds[v]!!

    val openSet = mutableSetOf(start)
    val cameFrom = mutableMapOf<Vector, Vector>()
    val gScore = mutableMapOf(start to 0)
    val fScore = mutableMapOf(start to h(start))

    fun reconstructPath(v: Vector): List<Vector> {
        val path = mutableListOf(v)
        var current = v
        while (current in cameFrom.keys) {
            current = cameFrom[current]!!
            path.add(current)
        }
        return path.reversed()
    }

    while (openSet.isNotEmpty()) {
        val current = openSet.minBy {
            fScore.getOrDefault(it, infinity)
        }

        if (current == end) return reconstructPath(current).size - 1

        openSet.remove(current)

        val neighbours = current.neighbours.filter {
            listOf('.', 'S').contains(grid.atOrNull(it))
        }

        neighbours.forEach { neighbour ->
            val tentativeGScore = gScore.getOrDefault(current, infinity) + 1
            if (tentativeGScore < gScore.getOrDefault(neighbour, infinity)) {
                cameFrom[neighbour] = current
                gScore[neighbour] = tentativeGScore
                fScore[neighbour] = tentativeGScore + h(neighbour)
                openSet.add(neighbour)
            }
        }
    }

    throw Error("Ran out of points to look at?!")
}

fun part2(input: String): Long {
    val grids = parse(input)
    return grids.map { solve2(it).toLong().also { println(it) } }
        .fold(1L) { acc, n -> acc * n }
}

fun solve2(grid: Grid<Char>): Int {
    val starts = grid.cells().filter { (_, c) -> c == '@' }.map { (v, _) -> v }.toList()
    val ends = grid.cells().filter { (_, c) -> c == 'S' }.map { (v, _) -> v }.toList()
    return aStar2(grid, starts, ends)
}


fun aStar2(grid: Grid<Char>, starts: List<Vector>, ends: List<Vector>): Int {
    val distancesFromEnds = ends.map { end ->
        val ds = mutableMapOf(end to 0)
        var frontier = setOf(end)
        var d = 0
        while (frontier.isNotEmpty()) {
            d += 1
            val newFrontier = frontier.flatMap { v ->
                v.neighbours.filter { neighbour ->
                    listOf('.', '@').contains(grid.atOrNull(neighbour)) &&
                            !ds.contains(neighbour)
                }
            }.toSet()
            newFrontier.forEach { ds[it] = d }
            frontier = newFrontier
        }
        ds
    }

    fun h(vs: List<Vector>) = vs.zip(distancesFromEnds)
        .maxOf { (v, ds) -> ds[v]!! }

    val openSet = mutableSetOf(starts)
    val cameFrom = mutableMapOf<List<Vector>, List<Vector>>()
    val gScore = mutableMapOf(starts to 0)
    val fScore = mutableMapOf(starts to h(starts))

    fun reconstructPath(v: List<Vector>): List<List<Vector>> {
        val path = mutableListOf(v)
        var current = v
        while (current in cameFrom.keys) {
            current = cameFrom[current]!!
            path.add(current)
        }
        return path.reversed()
    }

    while (openSet.isNotEmpty()) {
        val current = openSet.minBy {
            fScore.getOrDefault(it, infinity)
        }

        if (current == ends) return reconstructPath(current).size - 1

        openSet.remove(current)

        val neighbours = CompassDirection.entries.map { d ->
            current.map { v ->
                val newV = v + d
                if (listOf('.', 'S', '@').contains(grid.atOrNull(newV))) newV
                else v
            }
        }

        neighbours.forEach { neighbour ->
            val tentativeGScore = gScore.getOrDefault(current, infinity) + 1
            if (tentativeGScore < gScore.getOrDefault(neighbour, infinity)) {
                cameFrom[neighbour] = current
                gScore[neighbour] = tentativeGScore
                fScore[neighbour] = tentativeGScore + h(neighbour)
                openSet.add(neighbour)
            }
        }
    }

    throw Error("Ran out of points to look at?!")
}

fun parse(input: String): List<Grid<Char>> =
    input.split("\n\n").map { block ->
        block.lines().map(String::toList)
    }

private val infinity = Int.MAX_VALUE