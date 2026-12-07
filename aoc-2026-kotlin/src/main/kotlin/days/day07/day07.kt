package days.day07

import lib.Reader
import lib.Vector
import lib.checkAnswer
import lib.gcd
import lib.time
import kotlin.let
import kotlin.math.abs
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day07/input.txt").strings()
    val (part1, part2) = Reader("/day07/answers.txt").strings()
    val exampleInput1 = Reader("/day07/example-1.txt").strings()

    time(message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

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

data class Eqn(
    val coeffs: Map<String, Long>,
    val rhs: Vector
)

fun part2(input: List<String>): String {
    var eqns = input.map { line ->
        when {
            atRegex.matches(line) -> {
                val (a, b) = atRegex.matchEntire(line)!!.destructured
                Eqn(mapOf(a to 1), v(b))
            }

            fromRegex.matches(line) -> {
                val (a, b, c) = fromRegex.matchEntire(line)!!.destructured
                Eqn(mapOf(a to 1, c to -1), v(b))
            }

            betweenRegex.matches(line) -> {
                val (a, b, c) = betweenRegex.matchEntire(line)!!.destructured
                Eqn(mapOf(a to 2, b to -1, c to -1), Vector(0, 0))
            }

            else -> {
                throw Error("Bad instruction: $line")
            }
        }
    }.toMutableList()

    val variables = eqns.flatMap { it.coeffs.keys }.toSet().sorted().reversed().toMutableList()

    while (true) {
        val v = variables.removeLast()
        if (v == "X") break
        val eqnsWithV = eqns.filter { it.coeffs.keys.contains(v) }

        when {
            eqnsWithV.size == 1 -> {
                eqns.remove(eqnsWithV.single())
            }

            eqnsWithV.size > 1 -> {
                val pivot = eqnsWithV.minBy { it.coeffs.keys.size }
                eqns.remove(pivot)
                eqns = eqns.map { e ->
                    if (e.coeffs.keys.contains(v)) {
                        val c_p = pivot.coeffs[v]!!
                        val c_e = e.coeffs[v]!!
                        val g = gcd(abs(c_p), abs(c_e))
                        val m_e = c_p / g
                        val m_p = c_e / g
                        val vs = (e.coeffs.keys + pivot.coeffs.keys).toSet()
                        val newE = Eqn(
                            coeffs = vs.map { key ->
                                key to (m_e * e.coeffs.getOrDefault(key, 0)) -
                                        (m_p * pivot.coeffs.getOrDefault(key, 0))
                            }.filter { it.second != 0L }.toMap(),
                            rhs = (e.rhs * m_e) - (pivot.rhs * m_p)
                        )
                        newE
                    } else e
                }.toMutableList()
            }
        }
    }

    return eqns.single().let {
        val c = it.coeffs["X"]!!
        "${it.rhs.x / c},${it.rhs.y / c}"
    }
}

fun v(s: String): Vector {
    return if (vectorRegex.matches(s)) {
        val (a, b) = vectorRegex.matchEntire(s)!!.destructured
        Vector(a.trim().toLong(), b.trim().toLong())
    } else {
        if (s.contains(',')) {
            s.split(",").let { (x, y) ->
                Vector(x.toLong(), y.toLong())
            }
        } else throw Error("Bad vector: $s")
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
