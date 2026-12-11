package days.day11

import lib.Reader
import lib.checkAnswer
import lib.consolidate
import lib.overlap
import lib.scale
import lib.shift
import lib.time

fun main() {
    val input = Reader("/day11/input.txt").strings()
    val (part1, part2) = Reader("/day11/answers.txt").longs()
    val exampleInput1 = Reader("/day11/example-1.txt").strings()

    time(message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

    time(message = "Part 2") {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: List<String>) =
    parse(input).fold(2026L) { acc, f -> f(acc) }

fun part2(input: List<String>) =
    parseReverse(input)
        .fold(listOf(2026L..2026L)) { acc, f ->
            f(acc)
        }.sumOf { (it.last - it.first) + 1 }

fun parse(
    input: List<String>
): List<(Long) -> Long> =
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

fun parseReverse(
    input: List<String>
): List<(List<LongRange>) -> List<LongRange>> =
    input.map { line ->
        val (_, expr) = line.split(" = ")
        val exprParts = expr.split(" ")

        if (exprParts[1] == "+") {
            // addition
            val n = exprParts[2].toLong()
            fun(accs: List<LongRange>): List<LongRange> {
                return accs.flatMap { accRange ->
                    val transformedAccRange = accRange.shift(-1 * n)
                    when (exprParts.size) {
                        3 -> listOf(transformedAccRange)
                        7 -> smoosh(accRange, transformedAccRange, exprParts[5], exprParts[6].toLong())
                        else -> throw Error("Woah mama")
                    }
                }.consolidate()
            }
        } else {
            // subtraction
            val n = exprParts[0].toLong()
            fun(accs: List<LongRange>): List<LongRange> {
                return accs.flatMap { accRange ->
                    val transformedAccRange = accRange.scale(-1).shift(n)
                    when (exprParts.size) {
                        3 -> listOf(transformedAccRange)
                        7 -> smoosh(accRange, transformedAccRange, exprParts[5], exprParts[6].toLong())
                        else -> throw Error("Woah mama 2")
                    }
                }.consolidate()
            }
        }
    }.reversed()

fun smoosh(range: LongRange, transformedRange: LongRange, comparator: String, cutoff: Long): List<LongRange> {
    return if (comparator == ">") {
        listOfNotNull(
            transformedRange.overlap((cutoff + 1)..Long.MAX_VALUE),
            range.overlap(Long.MIN_VALUE..cutoff)
        )
    } else {
        listOfNotNull(
            transformedRange.overlap(Long.MIN_VALUE..(cutoff - 1)),
            range.overlap(cutoff..Long.MAX_VALUE)
        )
    }
}