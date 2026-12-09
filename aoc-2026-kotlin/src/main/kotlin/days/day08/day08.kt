package days.day08

import lib.Reader
import lib.checkAnswer
import lib.time
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day08/input.txt").strings()
    val (part1, part2) = Reader("/day08/answers.txt").strings()
    val exampleInput1 = Reader("/day08/example-1.txt").strings()

    time(message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

    time(message = "Part 2", iterations = 10, warmUp = 10) {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: List<String>): String {
    val (seed, passwordStart, passwordLength) = parse(input)
    val extension = seed.toMutableList()
    var i = 1
    while (extension.size < passwordStart + passwordLength - 1) {
        ((2 * i - 2) downTo (i - 1)).forEach { n ->
            extension.add(extension[n])
        }
        i += 1
    }
    return extension.subList(passwordStart - 1, passwordStart + passwordLength - 1).joinToString("")
}

fun part2(input: List<String>): String {
    val parsed = parse(input)
    val seed = parsed.first.toList()
    val passwordStart = parsed.second + 100000000000000
    val passwordLength = parsed.third

    tailrec fun get(n: Long): Char {
        return if (n < seed.size) seed[n.toInt()]
        else {
            // magic 🪄
            var i = 1L
            var j = 1L
            while (seed.size + sumUpTo(i) <= n) {
                i += 1
                j += i + 1
                if (j < 0) println(j)
            }
            get(j + seed.size - n - 1)
        }
    }

    val idx1 = passwordStart - 1
    val idx2 = idx1 + passwordLength
    return (idx1 until idx2).map { get(it) }.joinToString("")
}

fun sumUpTo(n: Long): Long {
    return n * (n + 1) / 2
}

fun parse(input: List<String>): Triple<String, Int, Int> {
    return Triple(
        input[0].split(": ")[1],
        input[1].split(": ")[1].toInt(),
        input[2].split(": ")[1].toInt(),
    )
}