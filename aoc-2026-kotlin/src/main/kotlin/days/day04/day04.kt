@file:OptIn(ExperimentalStdlibApi::class)

package days.day04

import lib.Reader
import lib.checkAnswer
import lib.flip
import lib.time
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day04/input.txt").strings()
    val (part1, part2) = Reader("/day04/answers.txt").longs()
    val exampleInput = Reader("/day04/example-1.txt").strings()

    time(message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

    exitProcess(0)

    time(message = "Part 2") {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: List<String>): Long =
    input.sumOf { s ->
        (1..s.length).first { l ->
            testInstructionLength(s, l)
        }
    }.toLong()

fun part2(input: List<String>): Long {
    TODO()
}

fun testInstructionLength(s: String, l: Int): Boolean {
    val chunks = s.toList().chunked(l)
    return chunks.areCommensurable()
}

fun List<List<Char>>.areCommensurable() =
    this[0].indices.all { x ->
        this.indices.map { y ->
            this[y].getOrElse(x, { '?' })
        }
            .filterNot { it == '?' }
            .allEqual()
    }