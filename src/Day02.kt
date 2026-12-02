fun main() {
    // sequence: roygbv
    val sequence = "roygbvroygbv"
    fun distance(start: Char, end: Char): Int {
        val startIndex = sequence.indexOfFirst { it == start }
        val endIndex = sequence.substring(startIndex + 1).indexOfFirst { it == end } + startIndex
        return endIndex - startIndex + 1
    }

    fun part1(input: List<String>): Int {
        return input[0]
            .fold('r' to 0) { pair, next -> next to pair.second + distance(pair.first, next) }
            .second
    }

    fun part2(input: List<String>): Int {
        val program = input[0]
        return program.toCharArray().sortedByDescending { char ->
            when (char) {
                'r' -> 5
                'v' -> 4
                'b' -> 3
                'g' -> 2
                'y' -> 1
                'o' -> 0
                else -> 0
            }
        }.also { println("sorted: $it") }.fold('r' to 0) { pair, next -> next to pair.second + distance(pair.first, next) }
            .second
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    check(part1(listOf("roygbv")) == 11)
    check(part1(listOf("vbgyor")) == 30)
    check(part1(listOf("vvvvvv")) == 35)

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day02")
    part1(input).println()

    check(part2(listOf("vrvbvg")) == 33)
    check(part2(listOf("groovyyoyo")) == 55)
    check(part2(listOf("roygbvroygbvroygbv")) == 103)
//    check(part2(testInput) == 193050)
    part2(input).println()
}
