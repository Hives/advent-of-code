package days.day05

import lib.Reader
import lib.checkAnswer
import lib.time
import kotlin.system.exitProcess

fun main() {
    val input = Reader("/day05/input.txt").string()
    val (part1, part2) = Reader("/day05/answers.txt").ints()
    val exampleInput = Reader("/day05/example-1.txt").string()

    time(message = "Part 1") {
        part1(input)
    }.checkAnswer(part1)

    time(message = "Part 2") {
        part2(input)
    }.checkAnswer(part2)
}

fun part1(input: String): Int {
    val buttons = parse(input)
    val screens = buttons.indices.flatMap { a ->
        buttons.indices.flatMap { b ->
            buttons.indices.map { c ->
                listOf(
                    buttons[a],
                    buttons[b],
                    buttons[c],
                ).fold("0") { screen, button ->
                    button.press(screen)
                }
            }
        }
    }
    return screens.toSet().sumOf { it.toInt() }
}

fun part2(input: String): Int =
    findAllProducibleScreens(parse(input), setOf("0"))
        .sumOf { it.toInt() }

tailrec fun findAllProducibleScreens(
    buttons: List<Button>,
    frontier: Set<String>,
    producible: Set<String> = emptySet()
): Set<String> {
    if (frontier.isEmpty()) return producible

    val newFrontier = frontier.flatMap { screen ->
        buttons.mapNotNull { button ->
            val newScreen = button.press(screen)
            if (newScreen.length > 4) null
            else newScreen
        }
    }.toSet() - producible

    val newProducible = producible + newFrontier

    return findAllProducibleScreens(buttons, newFrontier, newProducible)
}

fun parse(input: String) =
    input.split(" ").map(Button::from)

sealed class Button {
    abstract fun press(screen: String): String

    class Append(val a: String) : Button() {
        override fun press(screen: String) =
            if (screen == "0") a
            else screen + a
    }

    class Multiply(a: String) : Button() {
        val n = a.toInt()
        override fun press(screen: String) =
            "${screen.toInt() * n}"
    }

    class Divide(a: String) : Button() {
        val n = a.toInt()
        override fun press(screen: String) =
            "${screen.toInt() / n}"
    }

    class Replace(val a: String, val b: String) : Button() {
        override fun press(screen: String) =
            screen.replace(a, b)
    }

    data object Octal : Button() {
        override fun press(screen: String) =
            screen.toInt().toString(8)
    }

    data object Backspace : Button() {
        override fun press(screen: String) =
            if (screen.length == 1) "0"
            else screen.dropLast(1)
    }

    companion object {
        fun from(input: String): Button {
            if (input == "[bksp]") return Backspace
            if (input == "[oct]") return Octal

            """\[(.*)->(.*)]""".toRegex().matchEntire(input)?.groupValues?.also { (_, a, b) ->
                return Replace(a, b)
            }

            """\[/(.*)]""".toRegex().matchEntire(input)?.groupValues?.also { (_, a) ->
                return Divide(a)
            }

            """\[\*(.*)]""".toRegex().matchEntire(input)?.groupValues?.also { (_, a) ->
                return Multiply(a)
            }

            """\[(.*)]""".toRegex().matchEntire(input)?.groupValues?.also { (_, a) ->
                return Append(a)
            }

            throw Error("Uh oh")
        }
    }
}
