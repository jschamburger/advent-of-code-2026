fun main() {

    fun append(value: Int): (Int) -> Int {
        return { displayed ->
            when (displayed) {
                0 -> value
                else -> (displayed.toString() + value.toString()).toInt()
            }
        }
    }

    fun multiply(value: Int): (Int) -> Int = { displayed -> displayed * value }

    fun divide(value: Int): (Int) -> Int = { displayed -> displayed / value }

    fun replace(search: Int, replace: Int): (Int) -> Int =
        { displayed -> displayed.toString().replace(search.toString(), replace.toString()).toInt() }

    fun oct(): (Int) -> Int = { displayed -> displayed.toString(8).toInt() }

    fun backspace(): (Int) -> Int = { displayed ->
        when {
            displayed.toString().length == 1 -> 0
            else -> displayed.toString().substring(0, displayed.toString().length - 1).toInt()
        }
    }

    val regexAppend = Regex("\\[(\\d+)]")
    val regexMultiply = Regex("\\[\\*(\\d+)]")
    val regexDivide = Regex("\\[/(\\d+)]")
    val regexReplace = Regex("\\[(\\d+)->(\\d+)]")
    val regexOct = Regex("\\[oct]")
    val regexBackspace = Regex("\\[bksp]")

    fun parseOperations(input: String): List<(Int) -> Int> {
        val operations = input.split(" ").map {
            val append = regexAppend.matchEntire(it)
            val multiply = regexMultiply.matchEntire(it)
            val divide = regexDivide.matchEntire(it)
            val replace = regexReplace.matchEntire(it)
            val oct = regexOct.matchEntire(it)
            val backspace = regexBackspace.matchEntire(it)
            return@map when {
                append != null -> append(append.groupValues[1].toInt())
                multiply != null -> multiply(multiply.groupValues[1].toInt())
                divide != null -> divide(divide.groupValues[1].toInt())
                replace != null -> replace(replace.groupValues[1].toInt(), replace.groupValues[2].toInt())
                oct != null -> oct()
                backspace != null -> backspace()
                else -> error("Did not match!")
            }
        }
        return operations
    }

    fun part1(input: List<String>): Long {
        val operations = parseOperations(input[0])
        val combinations = operations.flatMap { first ->
            operations.flatMap { second ->
                operations.map { third ->
                    Triple(first, second, third)
                }
            }
        }
        return combinations.map { (first, second, third) ->
            third(second(first(0)))
        }.toSet().sum().toLong()
    }

    fun part2(input: List<String>): Long {
        val operations = parseOperations(input[0])
        val operationsQueue = ArrayDeque<List<(Int) -> Int>>()
        // start with single operations
        operations.forEach { operationsQueue.add(listOf(it)) }
        val resultValues = mutableSetOf<Int>()
        while (operationsQueue.isNotEmpty()) {
            // apply all operations in order
            val operationsList = operationsQueue.removeFirst()
            val result = operationsList.fold(0) { acc, function -> function(acc)}
            // try any combination until over 10000
            if (result < 10000) {
                // if not over 9999, add result to set and add all options with one more operation
                // crucial: add those options only if the result was not seen before
                if (resultValues.add(result)) {
                    operations.forEach { operation -> operationsQueue.add(operationsList + operation) }
                }
            }
        }
        return resultValues.sum().toLong()
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    check(part1(readInput("Day05_test")) == 4268L)

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day05")
    part1(input).println()

    check(part2(readInput("Day05_test")) == 35332647L)

    part2(input).println()
}
