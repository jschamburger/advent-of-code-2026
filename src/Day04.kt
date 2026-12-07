import kotlin.math.ceil
import kotlin.to

fun main() {

    fun minSequenceLength(barcode: String): Long {
        // start with length 1 -> repeatedly increase by 1 until we find a match
        (1..barcode.length).forEach { length ->
            // take sequence of appropriate length
            var sequence = barcode.substring(0, length)
            // repeat sequence to see if it matches
            val numberOfRepetitions = ceil(barcode.length.toFloat() / sequence.length.toFloat()).toInt()
            val doesItMatch = (0 until numberOfRepetitions).all { i ->
                val start = i * sequence.length
                val end = (start + sequence.length).coerceAtMost(barcode.length)
                val barcodePart = barcode.substring(start, end)
                // check if it matches and replace question marks
                barcodePart.forEachIndexed { index, charInBarcode ->
                    when (val charInSequence = sequence[index]) {
                        // replace ? with correct char
                        '?' -> if (charInBarcode != '?') sequence =
                            sequence.replaceRange(index..index, charInBarcode.toString())

                        else -> if (charInBarcode != '?' && charInBarcode != charInSequence) return@all false
                    }
                }
                return@all true
            }
            if (doesItMatch) {
                return length.toLong()
            }
        }
        return barcode.length.toLong()
    }

    fun part1(input: List<String>): Long {
        return input.map { barcode ->
            return@map minSequenceLength(barcode)
        }.sum()
    }

    fun part2(input: List<String>): Long {
        return minSequenceLength(input.joinToString(""))
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    check(part1(readInput("Day04_test")) == 16L)

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day04")
    part1(input).println()

    check(part2(readInput("Day04_test2")) == 16L)

    part2(input).println()
}
