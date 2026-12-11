data class Node(val value: Int)
data class Graph(val nodes: MutableSet<Node>, val edges: MutableSet<Set<Node>>)

fun Graph.adjacentNodes(node: Node): Set<Node> = edges.filter { node in it }.map { (it - node).first() }.toSet()

fun main() {

    fun createGraph(input: List<String>): Graph {
        val graph = Graph(mutableSetOf(), mutableSetOf())
        input.forEach { line ->
            val split = line.split("-")
            val startNode = Node(split[0].toInt())
            val endNodes = split[1].split(",").map { Node(it.toInt()) }
            graph.nodes.addAll(endNodes + startNode)
            graph.edges.addAll(endNodes.map { setOf(startNode, it) })
        }
        return graph
    }

    fun part1(input: List<String>): Long {
        val graph = createGraph(input)
        val distanceMap = graph.nodes.associateWith { Int.MAX_VALUE }.toMutableMap()
        val edgeNodes = graph.nodes.filter { node -> graph.edges.count { node in it } < 4 }
        edgeNodes.forEach { edge -> distanceMap[edge] = 0 }
        val queue = ArrayDeque<Node>()
        queue.addAll(edgeNodes.flatMap { graph.adjacentNodes(it) }.filter { distanceMap[it] == Int.MAX_VALUE })
        while (queue.isNotEmpty()) {
            // assign edge distances from edges inwards
            val currentNode = queue.removeFirst()
            // find adjacent node with shortest distance to the edge and set this node's distance
            val adjacentNodes = graph.adjacentNodes(currentNode)
            distanceMap[currentNode] = adjacentNodes.minOf { distanceMap[it] ?: Int.MAX_VALUE } + 1
            // add adjacent nodes with no distance yet
            queue.addAll(adjacentNodes.filter { distanceMap[it] == Int.MAX_VALUE })
        }
        return graph.nodes.maxBy { distanceMap[it] ?: Int.MAX_VALUE }.value.toLong()
    }

    fun createCoordinates(
        topLeftCorder: Node,
        rightOfCorner: Node,
        bottomOfCorner: Node,
        graph: Graph
    ): Map<Node, Coordinate> {
        val coordinates = mutableMapOf<Node, Coordinate>()
        coordinates[topLeftCorder] = Coordinate(0, 0)
        coordinates[rightOfCorner] = Coordinate(0, 1)
        coordinates[bottomOfCorner] = Coordinate(1, 0)
        val queue = ArrayDeque<Node>()
        queue.addAll(
            (graph.adjacentNodes(rightOfCorner) + graph.adjacentNodes(bottomOfCorner))
                .toSet()
                .filter { coordinates[it] == null }
        )
        while (queue.isNotEmpty()) {
            val currentNode = queue.removeFirst()
            val adjacentNodesWithCoordinates = graph.adjacentNodes(currentNode).filter { coordinates[it] != null }
            if (adjacentNodesWithCoordinates.size == 1) {
                if (coordinates[adjacentNodesWithCoordinates[0]]?.x == 0) {
                    coordinates[currentNode] =
                        Coordinate(coordinates[adjacentNodesWithCoordinates[0]]?.y?.plus(1) ?: 0, 0)
                } else {
                    coordinates[currentNode] =
                        Coordinate(0, coordinates[adjacentNodesWithCoordinates[0]]?.x?.plus(1) ?: 0)
                }
            } else {
                coordinates[currentNode] = Coordinate(
                    adjacentNodesWithCoordinates.maxOf { coordinates[it]?.y ?: 0 },
                    adjacentNodesWithCoordinates.maxOf { coordinates[it]?.x ?: 0 })
            }
            // add all adjacent nodes that still need coordinates
            queue.addAll((graph.adjacentNodes(currentNode)).filter { coordinates[it] == null && !queue.contains(it) })
        }
        return coordinates
    }

    fun part2(input: List<String>): String {
        val graph = createGraph(input)
        // figure out coordinates
        val corners = graph.nodes.filter { graph.adjacentNodes(it).size == 2 }
        println("corners: $corners")

        val coordinate1 = Coordinate(30, 47)
        val coordinate2 = Coordinate(59,29)
        val coordinate3 = Coordinate(35,56)
        val corner = corners[0]
        val adjacentToTopLeftCorner = graph.adjacentNodes(corner)
        val coordinates = createCoordinates(
            topLeftCorder = corner,
            rightOfCorner = adjacentToTopLeftCorner.first(),
            bottomOfCorner = adjacentToTopLeftCorner.last(),
            graph = graph
        )
        // translate so it matches 1
        val delta = coordinate1 - coordinates[Node(1)]!!
        println("translate by $delta")
        val coordinatesAfterTranslation = coordinates.mapValues { it.value.copy(y = it.value.y + delta.y, x = it.value.x + delta.x ) }
        var tmpCoordinates = coordinatesAfterTranslation
        while (tmpCoordinates[Node(2)] != coordinate2 || tmpCoordinates[Node(3)] != coordinate3) {
            println("rotate clockwise")
            tmpCoordinates = coordinatesAfterTranslation
                // move coordinate 1 to 0/0
                .mapValues {
                    it.value.copy(y = it.value.y - coordinate1.y, x = it.value.x - coordinate1.x )
                }
                // rotate clockwise
                .mapValues { it.value.copy(y = it.value.y, x = - it.value.x ) }
                // move coordinate 1 back to its original position
                .mapValues { it.value.copy(y = it.value.y + coordinate1.y, x = it.value.x + coordinate1.x ) }
            println("coordinate1 after rotation: ${tmpCoordinates[Node(1)]}")
            println("coordinate2 after rotation: ${tmpCoordinates[Node(2)]}")
            println("coordinate3 after rotation: ${tmpCoordinates[Node(3)]}")
        }
        val targetCoordinate = tmpCoordinates[Node(2026)]!!
        return "${targetCoordinate.x},${targetCoordinate.y}"
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    check(part1(readInput("Day06_test")) == 6L)

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day06")
    part1(input).println()

    part2(input).println()
}
