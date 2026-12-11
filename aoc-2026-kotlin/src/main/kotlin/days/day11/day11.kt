package days.day11

import lib.Reader
import lib.checkAnswer
import lib.time
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day11/input.txt").strings()
    val (part1, part2) = Reader("/day11/answers.txt").longs()
    val exampleInput1 = Reader("/day11/example-1.txt").strings()

    time(message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

    exitProcess(0)

    time(message = "Part 2") {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: List<String>) =
    parse(input).fold(2026L) { acc, f -> f(acc) }

fun part2(input: List<String>): Long {
    TODO()
}

fun parse(input: List<String>): List<(Long) -> Long> =
    input.map { line ->
        val (_, expr) = line.split(" = ")

        val exprParts = expr.split(" ")

        val cond = if (exprParts.size == 7) {
            val n = exprParts[6].toLong()
            if (exprParts[5] == ">") fun(acc: Long) = acc > n
            else fun(acc: Long) = acc < n
        } else {
            { true }
        }

        if (exprParts[1] == "+") {
            val n = exprParts[2].toLong()
            fun(acc: Long) = if (cond(acc)) acc + n else acc
        } else {
            val n = exprParts[0].toLong()
            fun(acc: Long) = if (cond(acc)) n - acc else acc
        }
    }