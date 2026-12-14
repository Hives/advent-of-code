package days.day12

import lib.Grid
import lib.Reader
import lib.Vector
import lib.atOrNull
import lib.cells
import lib.checkAnswer
import lib.time
import kotlin.sequences.contains

fun main() {
    val input = Reader("/day12/input.txt").string()
    val (part1, _) = Reader("/day12/answers.txt").longs()
    val exampleInput1 = Reader("/day12/example-1.txt").string()

    time(message = "Part 1", warmUp = 5, iterations = 10) {
        part1(input)
    }.checkAnswer(part1)
}

fun part1(input: String): Long {
    val rooms = parse(input)

    val mundaneRoomMap = fillOutMundane(rooms)

    var roomMap = mundaneRoomMap

    repeat(9) { n ->
        val zoomLevel = n + 1
        roomMap = fillOutRecursive(rooms, roomMap, zoomLevel)
    }

    return roomMap['T']!!.toList().first().second.first().second
}


fun fillOutRecursive(rooms: Rooms, roomMap: RoomMap, zoomOut: Int): RoomMap {
    val scale = rooms['T']!!.recursive.size.toLong().pow(zoomOut)
    val subRoomScale = rooms['T']!!.recursive.size.toLong().pow(zoomOut - 1)

    val roomMap = rooms.entries.associate { (name, room) ->
        val grid = room.recursive
        val top = grid.first().indices.map { Vector(it, 0) }
        val bottom = grid.first().indices.map { Vector(it, grid.size - 1) }
        val left = grid.indices.map { Vector(0, it) }
        val right = grid.indices.map { Vector(grid.size - 1, it) }

        val topEntrances = top.flatMap { v ->
            val subRoomName = grid.atOrNull(v)!!
            val subRoomTopEntrances = roomMap[subRoomName]!!.keys.filter { it.y == 0L }
            subRoomTopEntrances.map { it + (v * scale) }
        }
        val bottomEntrances = bottom.flatMap { v ->
            val subRoomName = grid.atOrNull(v)!!
            val subRoomTopEntrances = roomMap[subRoomName]!!.keys.filter { it.y == (grid.size * subRoomScale) - 1L }
            subRoomTopEntrances.map { it + (v * scale) }
        }
        val leftEntrances = left.flatMap { v ->
            val subRoomName = grid.atOrNull(v)!!
            val subRoomTopEntrances = roomMap[subRoomName]!!.keys.filter { it.x == 0L }
            subRoomTopEntrances.map { it + (v * scale) }
        }
        val rightEntrances = right.flatMap { v ->
            val subRoomName = grid.atOrNull(v)!!
            val subRoomTopEntrances = roomMap[subRoomName]!!.keys.filter { it.x == (grid.size * subRoomScale) - 1L }
            subRoomTopEntrances.map { it + (v * scale) }
        }
        val doors = topEntrances + bottomEntrances + leftEntrances + rightEntrances

        val doorMap = doors.associateWith { door ->
            val visited = mutableSetOf(door)
            var frontier = listOf(Pair(door, 0L))
            val exitMap = mutableMapOf<Vector, Long>()

            while (frontier.isNotEmpty()) {
                // first move to the exit point in the sub room
                val newFrontier = frontier.flatMap { (v, cost) ->
                    val roomName = grid.atOrNull(v / scale) ?: return@flatMap emptyList()
                    val localEntrance = v % scale
                    val doorMap = roomMap[roomName]!!
                    doorMap[localEntrance]?.map { (localExit, additionalCost) ->
                        Pair(
                            localExit + (v - (v % scale)),
                            cost + additionalCost
                        )
                    } ?: emptyList()
                }
                    .filter { it.first !in visited /* TODO do we need to check if we've found a shorter path to an already-visited point? */ }
                // here we check if it's one of the main rooms exits
                newFrontier.filter { it.first in doors }.forEach { (exit, cost) ->
                    if (
                        cost <= exitMap.getOrDefault(exit, Long.MAX_VALUE)
                    ) {
                        exitMap[exit] = cost
                    }
                }
                visited.addAll(newFrontier.map { it.first })

                // now we move from subroom exits to adjacent subroom entrances
                val newFrontier2 = newFrontier.mapNotNull { (v, cost) ->
                    val newX = when {
                        v.x % grid[0].size == 0L -> v.x - 1
                        v.x % grid[0].size == grid[0].size - 1L -> v.x + 1
                        else -> v.x
                    }
                    val newY = when {
                        v.y % grid.size == 0L -> v.y - 1
                        v.y % grid.size == grid.size - 1L -> v.y + 1
                        else -> v.y
                    }
                    Vector(newX, newY) to cost + 1
                }

                visited.addAll(newFrontier2.map { it.first })
                frontier = newFrontier2
            }

            exitMap.toList()
        }.filter { it.value.isNotEmpty() }

        name to doorMap
    }

    return roomMap
}

// Room name -> DoorMap
typealias RoomMap = Map<Char, DoorMap>
// Entrance position -> (Exit position, cost)
typealias DoorMap = Map<Vector, List<Pair<Vector, Long>>>

fun fillOutMundane(rooms: Rooms): RoomMap =
    rooms.entries.associate { (name, room) ->
        val grid = room.mundane
        val doors = grid.cells().mapNotNull { (v, c) ->
            val isEdge = v.x == 0L || v.x == grid[0].size - 1L || v.y == 0L || v.y == grid.size - 1L
            if (isEdge && c == '.') v
            else null
        }
        val doorMap = doors.associateWith { door ->
            var i = 0L
            val visited = mutableSetOf(door)
            var frontier = listOf(door)
            val exitMap = mutableMapOf<Vector, Long>()
            while (frontier.isNotEmpty()) {
                i += 1
                val newFrontier = frontier.flatMap { v ->
                    v.neighbours.filter { neighbour ->
                        grid.atOrNull(neighbour) == '.' && neighbour !in visited
                    }
                }
                newFrontier.filter { it in doors }.forEach { exit ->
                    if (
                        i <= exitMap.getOrDefault(exit, Long.MAX_VALUE)
                    ) {
                        exitMap[exit] = i
                    }
                }
                visited.addAll(newFrontier)
                frontier = newFrontier
            }
            exitMap.toList()
        }.filter { it.value.isNotEmpty() }
        name to doorMap
    }

typealias Rooms = Map<Char, Room>

fun parse(input: String): Rooms =
    input.split("\n\n\n").map {
        val (a, b, c) = it.split("\n\n")
        val room = a[6]
        room to Room(mundane = c.toGrid(), recursive = b.toGrid())
    }.toMap()

data class Room(val mundane: Grid<Char>, val recursive: Grid<Char>)

fun String.toGrid() = lines().map { it.toList() }

fun Long.pow(n: Int): Long {
    var out = 1L
    repeat(n) { out *= this }
    return out
}