package days.day11

import lib.Reader
import lib.checkAnswer
import lib.time
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day11/input.txt").strings()
    val (part1, part2) = Reader("/day11/answers.txt").longs()
    val exampleInput1 = Reader("/day11/example-1.txt").strings()

    part2(input).checkAnswer(-1)

    exitProcess(0)

    time(message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

    time(message = "Part 2") {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: List<String>) =
    parse(input).fold(2026L) { acc, f -> f(acc) }

fun part2(input: List<String>) {
    val insts = parseReverse(input)

    var i = 0
    var current = setOf(2026L)
    repeat(25) {
        println("i: $i, current: $current")
        current = insts[i](current)
        i += 1
    }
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

fun parseReverse(input: List<String>): List<(Set<Long>) -> Set<Long>> {
    return input.map { line ->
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
            fun(accs: Set<Long>): Set<Long> {
                return accs.flatMap { acc ->
                    val newAcc = acc - n
                    val foo = mutableListOf<Long>()
                    if (cond(newAcc)) foo.add(newAcc)
                    if (!cond(acc)) foo.add(acc)
                    foo
                }.toSet()
            }
        } else {
            val n = exprParts[0].toLong()
            fun(accs: Set<Long>): Set<Long> {
                return accs.flatMap { acc ->
                    val newAcc = n - acc
                    val foo = mutableListOf<Long>()
                    if (cond(newAcc)) foo.add(newAcc)
                    if (!cond(acc)) foo.add(acc)
                    foo
                }.toSet()
            }
        }
    }.reversed()
}

fun String.containsComparators() =
    comparators.any { contains(it) }

private val comparators = listOf('>', '<')