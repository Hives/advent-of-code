package days.day01

import lib.Reader
import lib.checkAnswer
import lib.product
import lib.time
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day01/input.txt").ints()
    val (part1, part2) = Reader("/day01/answers.txt").ints()
    val exampleInput = Reader("/day01/example-1.txt").strings()

    time(1000, 500, message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

    time(1000, 500, message = "Part 2") {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: List<Int>) =
    input.sortByCount().takeLast(3).product()

fun part2(input: List<Int>) =
    input.sortByCount().take(3).product()

fun List<Int>.sortByCount(): List<Int> =
    groupingBy { it }.eachCount().toList()
        .sortedBy { it.second }
        .map { it.first }