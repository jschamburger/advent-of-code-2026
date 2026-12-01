fun main() {
    fun part1(input: List<String>): Int {
        return input
            .asSequence()
            .map { it.toInt() }
            .groupBy { it }
            .map { (number, list) -> number to list.size }
            .sortedByDescending { it.second }
            .take(3)
            .fold(1) { acc, entry -> acc * entry.first }
    }

    fun part2(input: List<String>): Int {
        return input
            .asSequence()
            .map { it.toInt() }
            .groupBy { it }
            .map { (number, list) -> number to list.size }
            .sortedBy { it.second }
            .take(3)
            .fold(1) { acc, entry -> acc * entry.first }
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day01_test")
    check(part1(testInput) == 186276)

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day01")
    part1(input).println()

    check(part2(testInput) == 193050)
    part2(input).println()
}
