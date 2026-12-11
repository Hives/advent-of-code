package days.day10

import lib.CompassDirection
import lib.Grid
import lib.Reader
import lib.Vector
import lib.aStar2
import lib.atOrNull
import lib.cells
import lib.checkAnswer
import lib.time
import java.util.PriorityQueue
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day10/input.txt").string()
    val (part1, part2) = Reader("/day10/answers.txt").longs()
    val exampleInput1 = Reader("/day10/example-1.txt").string()

    time(message = "Part 1", iterations = 10, warmUp = 10) {
        part1(input)
    }.checkAnswer(part1)

    time(message = "Part 2", iterations = 10, warmUp = 10) {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: String) =
    solve(input, ::solveGridPart1)

fun part2(input: String) =
    solve(input, ::solveGridPart2)

fun solve(
    input: String,
    solveGrid: (Grid<Char>) -> Int
) =
    parse(input)
        .map(solveGrid)
        .fold(1L) { acc, n -> acc * n }

fun solveGridPart1(grid: Grid<Char>): Int {
    val starts = grid.cells().filter { (_, c) -> c == '@' }.map { (v, _) -> v }
    val ends = grid.cells().filter { (_, c) -> c == 'S' }.map { (v, _) -> v }

    fun findNeighbours(current: Vector) = current.neighbours.filter {
        walkableSquares.contains(grid.atOrNull(it))
    }.map { it to 1 }

    return starts.zip(ends).sumOf { (start, end) ->
        val distanceFromEnd = mutableMapOf(end to 0)
        var frontier = setOf(end)
        var d = 0
        while (frontier.isNotEmpty()) {
            d += 1
            val newFrontier = frontier.flatMap { v ->
                v.neighbours.filter { neighbour ->
                    listOf('.', '@').contains(grid.atOrNull(neighbour)) &&
                            !distanceFromEnd.contains(neighbour)
                }
            }.toSet()
            newFrontier.forEach { distanceFromEnd[it] = d }
            frontier = newFrontier
        }

        fun h(v: Vector) = distanceFromEnd[v]!!

        aStar2(start, end, ::h, ::findNeighbours).size - 1
    }
}

fun solveGridPart2(grid: Grid<Char>): Int {
    val starts = grid.cells().filter { (_, c) -> c == '@' }.map { (v, _) -> v }.toList()
    val ends = grid.cells().filter { (_, c) -> c == 'S' }.map { (v, _) -> v }.toList()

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

    fun h(vs: List<Vector>) =
        vs.zip(distancesFromEnds)
            .maxOf { (v, ds) -> ds[v]!! }

    fun findNeighbours(current: List<Vector>): List<Pair<List<Vector>, Int>> {
        return CompassDirection.entries.map { d ->
            current.map { v ->
                val newV = v + d
                if (walkableSquares.contains(grid.atOrNull(newV))) newV
                else v
            } to 1
        }
    }

    return aStar2(starts, ends, ::h, ::findNeighbours).size - 1
}

fun parse(input: String): List<Grid<Char>> =
    input.split("\n\n").map { block ->
        block.lines().map(String::toList)
    }

private val walkableSquares = listOf('.', 'S', '@')
