package days.day07

import lib.Direction
import lib.Reader
import lib.Vector
import lib.checkAnswer
import lib.time
import java.io.File
import java.text.DecimalFormat
import kotlin.let
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day07/input.txt").strings()
    val (part1, part2) = Reader("/day07/answers.txt").strings()
    val exampleInput1 = Reader("/day07/example-1.txt").strings()

    time(message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

    part2(input).checkAnswer("asd")

    exitProcess(0)

    time(message = "Part 2") {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: List<String>): String {
    val instructions = parse(input)

    val locations = mutableMapOf<String, Vector?>()

    fun evaluate(location: String): Vector {
        locations[location]?.also { return it }

        val evaluated = when (val description = instructions[location]!!) {
            is Description.At -> description.p

            is Description.Between -> {
                val a = evaluate(description.a)
                val b = evaluate(description.b)
                Vector((a.x + b.x) / 2, (a.y + b.y) / 2)
            }

            is Description.From -> {
                val start = evaluate(description.start)
                start + description.d
            }
        }

        locations[location] = evaluated

        return evaluated
    }

    val shovel = evaluate("SHOVEL")

    return "${shovel.x},${shovel.y}"
}

fun part2(input: List<String>): String {
    TODO()
}

fun parse(input: List<String>): Map<String, Description> {
    val output = mutableMapOf<String, Description>()
    input.forEach { line ->
        val (location, description) = Description.from(line)
        output[location] = description
    }
    return output
}

sealed class Description {
    class At(val p: Vector) : Description()
    class From(val start: String, val d: Vector) : Description()
    class Between(val a: String, val b: String) : Description()

    companion object {
        fun from(s: String): Pair<String, Description> {
            return when {
                atRegex.matches(s) -> {
                    val (a, x, y) = atRegex.matchEntire(s)!!.destructured
                    Pair(a, At(Vector(x.toLong(), y.toLong())))
                }

                fromRegex.matches(s) -> {
                    val (a, x, y, b) = fromRegex.matchEntire(s)!!.destructured
                    val v = Vector(x.toLong(), y.toLong())
                    Pair(a, From(b, v))
                }

                betweenRegex.matches(s) -> {
                    val (a, b, c) = betweenRegex.matchEntire(s)!!.destructured
                    Pair(a, Between(b, c))
                }

                else -> throw Error("Uh oh")
            }
        }
    }
}

private val atRegex = Regex("""(.*) is at (.*),(.*)""")
private val fromRegex = Regex("""(.*) is (.*),(.*) from (.*)""")
private val betweenRegex = Regex("""(.*) is between (.*) and (.*)""")
