package days.day02

import lib.Reader
import lib.checkAnswer
import lib.time
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day02/input.txt").chars()
    val (part1, part2) = Reader("/day02/answers.txt").longs()
    val exampleInput = Reader("/day02/example-2.txt").chars()

    time(message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

    time(message = "Part 2") {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: List<Char>): Long =
    getDistance(input)

fun part2(input: List<Char>): Long {
    val g = input.toList().groupingBy { it }.eachCount()
    val sorted = "rvbgyo".flatMap { c -> List(g.getOrDefault(c, 0)) { c } }
    return getDistance(sorted)
}

private fun getDistance(input: List<Char>): Long {
    val roygbv = "roygbvroygbv".toList()
    return input.fold(Pair('r', 0L)) { (current, distance), next ->
        Pair(
            next,
            distance + (roygbv.drop(roygbv.indexOf(current) + 1).indexOf(next) + 1)
        )
    }.second
}
