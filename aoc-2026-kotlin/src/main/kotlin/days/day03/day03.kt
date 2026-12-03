package days.day03

import lib.Grid
import lib.Reader
import lib.Vector
import lib.atOrNull
import lib.cells
import lib.checkAnswer
import lib.time
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day03/input.txt").grid()
    val (part1, part2) = Reader("/day03/answers.txt").ints()
    val example1 = Reader("/day03/example-1.txt").grid()
    val example2 = Reader("/day03/example-2.txt").grid()

    time(message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

    time(message = "Part 2") {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(grid: Grid<Char>): Int =
    grid.cells().sumOf { (topLeft, c) ->
        if (c == '.') 0
        else {
            (1 until grid.size - topLeft.y).count { size ->
                listOf(
                    grid.atOrNull(Vector(topLeft.x, topLeft.y + size)),
                    grid.atOrNull(Vector(topLeft.x + size, topLeft.y)),
                    grid.atOrNull(Vector(topLeft.x + size, topLeft.y + size)),
                ).all { it == '#' }
            }
        }
    }

fun part2(grid: Grid<Char>): Int =
    grid.cells().sumOf { (o, c) ->
        if (c == '.') 0
        else {
            (1 until grid[0].size - o.x).sumOf { dx ->
                (0 until grid.size - o.y).count { dy ->
                    val gnomon = Vector(dx, dy)
                    listOf(
                        grid.atOrNull(o + gnomon),
                        grid.atOrNull(o + gnomon + gnomon.rotateRight()),
                        grid.atOrNull(o + gnomon.rotateRight())
                    ).all { it == '#' }
                }
            }
        }
    }
