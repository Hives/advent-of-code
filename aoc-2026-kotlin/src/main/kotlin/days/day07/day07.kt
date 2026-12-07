package days.day07

import days.day07.Description.At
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

//    time(message = "Part 1") {
//        part1(input)
//    }.checkAnswer(part1)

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
    val known = mutableMapOf<String, Vector>()
    var instructions = input

    instructions = instructions.flatMap { instruction ->
        when {
            instruction.matches(fromRegex) -> {
                val (a, d, b) = fromRegex.matchEntire(instruction)!!.destructured
                val vInverted = v(d)!! * -1
                listOf(
                    instruction,
                    "$b is ${vInverted.x},${vInverted.y} from $a"
                )
            }

            instruction.matches(betweenRegex) -> {
                val (a, b, c) = betweenRegex.matchEntire(instruction)!!.destructured
                listOf(
                    instruction,
                    "$b is twice $a minus $c",
                    "$c is twice $a minus $b"
                )
            }

            else -> {
                listOf(instruction)
            }
        }
    }

    println("-------------------")

    repeat(20) {

        instructions = instructions.mapNotNull { instruction ->
            if (instruction.split(" ")[0] in known) null
            else {
                when {
                    instruction.matches(atRegex) -> {
                        val (location, a) = atRegex.matchEntire(instruction)!!.destructured
                        known[location] = v(a)!!
                        null
                    }

                    instruction.matches(fromRegex) -> {
                        val (a, d, b) = fromRegex.matchEntire(instruction)!!.destructured
                        when {
                            b in known -> {
                                known[a] = known[b]!! + v(d)!!
                                null
                            }

                            else -> instruction
                        }
                    }

                    instruction.matches(betweenRegex) -> {
                        val (a, b, c) = betweenRegex.matchEntire(instruction)!!.destructured
                        val bPos = known.getOrDefault(b, null) ?: v(b)
                        val cPos = known.getOrDefault(c, null) ?: v(c)
                        if (bPos != null && cPos != null) {
                            known[a] = Vector((bPos.x + cPos.x) / 2, (bPos.y + cPos.y) / 2)
                            null
                        } else {
                            instruction.let {
                                if (b in known) it.replace(b, known[b].toString())
                                else it
                            }.let {
                                if (c in known) it.replace(c, known[c].toString())
                                else it
                            }
                        }
                    }

                    instruction.matches(twiceRegex) -> {
                        val (a, b, c) = twiceRegex.matchEntire(instruction)!!.destructured
                        val bPos = known.getOrDefault(b, null) ?: v(b)
                        val cPos = known.getOrDefault(c, null) ?: v(c)
                        if (bPos != null && cPos != null) {
                            known[a] = (bPos * 2) - cPos
                            null
                        } else {
                            instruction.let {
                                if (b in known) it.replace(b, known[b].toString())
                                else it
                            }.let {
                                if (c in known) it.replace(c, known[c].toString())
                                else it
                            }
                        }
                    }

                    else -> {
                        throw Error("Uh oh")
                    }
                }
            }
        }


        println("known: ${known.size}")
        println("instructions: ${instructions.size}")
    }

    known.forEach { println(it) }
    instructions.forEach { println(it) }

    return "asd"
}

fun v(s: String): Vector? {
    return if (vectorRegex.matches(s)) {
        val (a, b) = vectorRegex.matchEntire(s)!!.destructured
        Vector(a.trim().toLong(), b.trim().toLong())
    } else {
        if (s.contains(',')) {
            s.split(",").let { (x, y) ->
                Vector(x.toLong(), y.toLong())
            }
        } else null
    }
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
                    val (a, b) = atRegex.matchEntire(s)!!.destructured
                    Pair(a, At(v(b)!!))
                }

                fromRegex.matches(s) -> {
                    val (a, d, b) = fromRegex.matchEntire(s)!!.destructured
                    Pair(a, From(b, v(d)!!))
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

private val atRegex = Regex("""(.*) is at (.*)""")
private val fromRegex = Regex("""(.*) is (.*) from (.*)""")
private val betweenRegex = Regex("""(.*) is between (.*) and (.*)""")
private val twiceRegex = Regex("""(.*) is twice (.*) minus (.*)""")
private val vectorRegex = Regex("""v\{(.*),(.*)}""")
