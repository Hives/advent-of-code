package lib

import java.util.PriorityQueue

/**
 * Finds a lowest-cost path from [start] to [end] using A* search.
 * https://en.wikipedia.org/wiki/A*_search_algorithm
 *
 * States of type [T] are used as hash map keys, so they must have value-based
 * `equals`/`hashCode` (e.g. a data class, `List`, `Pair`) and must not be mutated
 * after being returned from [findNeighbours].
 *
 * @param start the state to search from.
 * @param end the goal state. The search stops when this state is taken off the queue.
 * @param h heuristic: an estimate of the remaining cost from a state to [end].
 *   It must never overestimate the true remaining cost (be *admissible*), otherwise
 *   the path returned may not be the cheapest. `h(end)` should be 0. Returning 0 for
 *   every state is always valid and turns this into Dijkstra's algorithm, which is
 *   correct but slower.
 * @param findNeighbours returns every state reachable in one step from the given
 *   state, each paired with the cost of that step. Costs must be non-negative. Use a
 *   cost of 1 everywhere for an unweighted search.
 * @return the path from [start] to [end], including both, as pairs of a state and
 *   the cost of the step that reached it from the previous state. The first pair is
 *   `start to 0`. The total cost of the path is `sumOf { it.second }`; for unit costs
 *   that is also `size - 1`.
 * @throws Error if [end] cannot be reached from [start].
 */
fun <T> aStar(
    start: T,
    end: T,
    h: (T) -> Long,
    findNeighbours: (T) -> List<Pair<T, Long>>
): List<Pair<T, Long>> {
    // state -> (previous state, cost of the step from it)
    val cameFrom = mutableMapOf<T, Pair<T, Long>>()
    val gScore = mutableMapOf(start to 0L)
    val fScore = mutableMapOf(start to h(start))
    val openSet2 = PriorityQueue<Pair<T, Long>>(
        compareBy { it.second }
    )
    openSet2.add(Pair(start, h(start)))

    fun reconstructPath(v: T): List<Pair<T, Long>> {
        val path = mutableListOf<Pair<T, Long>>()
        var current = v
        while (true) {
            val (previous, cost) = cameFrom[current] ?: break
            path.add(current to cost)
            current = previous
        }
        path.add(current to 0)
        return path.reversed()
    }

    while (openSet2.isNotEmpty()) {
        val (current, f) = openSet2.poll()
        if (f > fScore.getValue(current)) continue

        if (current == end) return reconstructPath(current)

        findNeighbours(current).forEach { (neighbour, cost) ->
            val tentativeGScore = gScore.getOrDefault(current, infinity) + cost
            if (tentativeGScore < gScore.getOrDefault(neighbour, infinity)) {
                cameFrom[neighbour] = current to cost
                gScore[neighbour] = tentativeGScore
                val newFScore = tentativeGScore + h(neighbour)
                fScore[neighbour] = newFScore
                openSet2.add(Pair(neighbour, newFScore))
            }
        }
    }

    throw Error("Ran out of points to look at?!")
}

private val infinity = Long.MAX_VALUE
