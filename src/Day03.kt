fun main() {

    fun <T> elementPairs(list: List<T>): List<Pair<T, T>> = sequence {
        for (i in 0 until list.size - 1)
            for (j in i + 1 until list.size)
                yield(list[i] to list[j])
    }.toList()

    fun Matrix<Char>.filterTreeCoordinates() =
        this.coordinates()
            .filter { this[it.y][it.x] == '#' }

    fun part1(input: List<String>): Long {
        val matrix = createMatrix(input)
        val treeCoordinates = matrix.filterTreeCoordinates()
        return treeCoordinates
            .groupBy { it.y } // {0=[0, 4], 4=[0, 4]}
            .mapValues { value -> value.value.map { it.x } }
            // generate horizontal lines
            .map { elementPairs(it.value).map { line -> line to it.key } }
            .flatten() // [((0, 4), 0), ((0, 4), 4)]
            .groupBy { it.first }
            // generate vertical lines and filter only those that have the same length as the horizontal ones
            .mapValues { entry -> elementPairs(entry.value.map { pair -> pair.second }).filter { it.second - it.first == entry.key.second - entry.key.first } } // {(0, 4)=[(0, 4)]}
            .values
            .flatten() // [(0, 4)]
            .size.toLong()
    }

    fun part2(input: List<String>): Long {
        val matrix = createMatrix(input)
        val treeCoordinates = matrix.filterTreeCoordinates()
        val squares = mutableSetOf<Set<Coordinate>>()
        treeCoordinates.forEachIndexed { index, firstCorner ->
            println("coordinate ${index+1} of ${treeCoordinates.size}: $firstCorner")
            // find second corner
            treeCoordinates.subList(index + 1, treeCoordinates.size).forEach { secondCorner ->
                // find third corner
                val deltaY = secondCorner.x - firstCorner.x
                val deltaX = firstCorner.y - secondCorner.y
                val thirdCorner = Coordinate(y = firstCorner.y + deltaY, x = firstCorner.x + deltaX)
                // find fourth corner
                val fourthCorner = Coordinate(y = secondCorner.y + deltaY, x = secondCorner.x + deltaX)
                if (treeCoordinates.contains(thirdCorner) && treeCoordinates.contains(fourthCorner)) {
                    squares.add(setOf(firstCorner, secondCorner, thirdCorner, fourthCorner))
                }
            }
        }
        return squares.size.toLong()
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    check(part1(readInput("Day03_test1_0")) == 1L)
    check(part1(readInput("Day03_test1_1")) == 1L)
    check(part1(readInput("Day03_test1_2")) == 1L)
    check(part1(readInput("Day03_test1_3")) == 1L)
    check(part1(readInput("Day03_test2_0")) == 2L)
    check(part1(readInput("Day03_test2_1")) == 2L)
    check(part1(readInput("Day03_test2_2")) == 2L)
    check(part1(readInput("Day03_test2_3")) == 2L)
    check(part1(readInput("Day03_test5")) == 5L)
    check(part1(readInput("Day03_test30")) == 30L)

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day03")
    part1(input).println()

    check(part2(readInput("Day03_2_test1_0")) == 1L)
    check(part2(readInput("Day03_2_test1_1")) == 1L)
    check(part2(readInput("Day03_2_test1_2")) == 1L)
    check(part2(readInput("Day03_2_test1_3")) == 1L)
    check(part2(readInput("Day03_2_test5")) == 5L)
    check(part2(readInput("Day03_2_test6_0")) == 6L)
    check(part2(readInput("Day03_2_test6_1")) == 6L)
    check(part2(readInput("Day03_2_test5")) == 5L)
    check(part2(readInput("Day03_2_test196")) == 196L)

    part2(input).println()
}
