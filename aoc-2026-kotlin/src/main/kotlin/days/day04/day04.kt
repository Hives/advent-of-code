@file:OptIn(ExperimentalStdlibApi::class)

package days.day04

import lib.Reader
import lib.checkAnswer
import lib.flip
import lib.time
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day04/input.txt").strings()
    val (part1, part2) = Reader("/day04/answers.txt").ints()
    val exampleInput1 = Reader("/day04/example-1.txt").strings()
    val exampleInput2 = Reader("/day04/example-2.txt").strings()

    time(message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

    time(message = "Part 2", iterations = 10, warmUp = 10) {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: List<String>) =
    input.sumOf(::findMinimumInstructionLength)

fun part2(input: List<String>) =
    findMinimumInstructionLength(input.joinToString(""))

fun findMinimumInstructionLength(s: String): Int =
    (1..s.length).first { l ->
        s.toList().chunked(l).areCommensurable()
    }

fun List<List<Char>>.areCommensurable() =
    this[0].indices.all { x ->
        this.indices.map { y ->
            this[y].getOrElse(x, { '?' })
        }
            .filterNot { it == '?' }
            .allEqual()
    }