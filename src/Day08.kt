fun main() {
    data class PasswordConfig(val seed: String, val passwordStart: Int, val passwordLength: Int)

    fun part1(input: List<String>): String {
        val passwordConfig = PasswordConfig(
            seed = input[0].split(" ").last(),
            passwordStart = input[1].split(" ").last().toInt(),
            passwordLength = input[2].split(" ").last().toInt(),
        )

        var passwordString = passwordConfig.seed
        var step = 1
        while (passwordString.length + step - 1 < passwordConfig.passwordStart + passwordConfig.passwordLength) {
            val start = 0
            val toAdd = passwordString.substring(start until step).reversed()
            passwordString = (passwordString + toAdd).substring(1 until (passwordString + toAdd).length)
            step++
        }
        val start = passwordConfig.passwordStart - step
        val password = passwordString.substring(start until start + passwordConfig.passwordLength)
        return password
    }

    fun part2(input: List<String>): String {
        val seed = input[0].split(" ").last()
        val passwordStart = input[1].split(" ").last().toLong() + 100000000000000
        val passwordLength = input[2].split(" ").last().toInt()

        val numberOfIterations = 14142136L // solved by seedlength + n * (n+1) / 2 >= 100000000000068
        val lengthAfterIterations = seed.length.toLong() + numberOfIterations * (numberOfIterations + 1) / 2
        // in the last iteration, $numberOfIterations characters are reversed and appended to the end of the string
        // find the start and end of the password within these characters before reversing and appending them
        // it's enough to generate a string of length > endOfPassword
        val startOfPassword = (numberOfIterations + lengthAfterIterations - passwordStart).toInt() + 1 // ~ 26 000 000
        val endOfPassword = startOfPassword - passwordLength

        println("startOfPassword: $startOfPassword endOfPassword: $endOfPassword")

        var passwordString = seed
        var step = 1
        while (passwordString.length.toLong() - 1L < endOfPassword) {
            val start = 0
            val toAdd = passwordString.substring(start until step).reversed()
            passwordString = (passwordString + toAdd).substring(1 until (passwordString + toAdd).length)
            step++
        }
        // retrieve the password and reverse it
        return passwordString.substring(endOfPassword until startOfPassword).reversed()
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    val testInput = readInput("Day08_test")
    check(part1(testInput) == "dceacbed")

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day08")
    part1(input).println()

    check(part2(testInput) == "edebcaac")
    part2(input).println()
}
