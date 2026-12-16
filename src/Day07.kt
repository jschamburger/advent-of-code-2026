import com.microsoft.z3.Context
import com.microsoft.z3.RealExpr

sealed class Instruction(open val id: String) {
    data class At(override val id: String, val x: Int, val y: Int) : Instruction(id)
    data class From(override val id: String, val deltaX: Int, val deltaY: Int, val from: String) : Instruction(id)
    data class Between(override val id: String, val one: String, val two: String) : Instruction(id)
}

data class Position(val x: Int, val y: Int)

fun main() {

    fun calculateActualPosition(id: String, instructions: Set<Instruction>): Position {
        return instructions.find { it.id == id }?.let {
            when (it) {
                is Instruction.At -> Position(it.x, it.y)
                is Instruction.Between -> {
                    val onePosition = calculateActualPosition(it.one, instructions)
                    val twoPosition = calculateActualPosition(it.two, instructions)
                    Position(
                        x = (onePosition.x + twoPosition.x) / 2,
                        y = (onePosition.y + twoPosition.y) / 2,
                    )
                }

                is Instruction.From -> {
                    val fromPosition = calculateActualPosition(it.from, instructions)
                    Position(
                        x = calculateActualPosition(it.from, instructions).x + it.deltaX,
                        y = fromPosition.y + it.deltaY,
                    )
                }
            }
        } ?: error("Unknown position $id")
    }

    val outerRegex = Regex("(\\w*) is (.*)")
    val innerRegexAt = Regex("at (\\d+),(\\d+)")
    val innerRegexFrom = Regex("([+-]\\d+),([+-]\\d+) from (.*)")
    val innerRegexBetween = Regex("between (\\w*) and (\\w*)")

    fun parseInstructions(input: List<String>): Set<Instruction> = input.map { line ->
        val matchOuter = outerRegex.matchEntire(line) ?: error("Invalid input")
        val id = matchOuter.destructured.component1()
        val second = matchOuter.destructured.component2()
        val matchAt = innerRegexAt.matchEntire(second)
        val matchFrom = innerRegexFrom.matchEntire(second)
        val matchBetween = innerRegexBetween.matchEntire(second)
        val instruction = if (matchAt != null) {
            Instruction.At(
                id = id,
                x = matchAt.destructured.component1().toInt(),
                y = matchAt.destructured.component2().toInt()
            )
        } else if (matchFrom != null) {
            Instruction.From(
                id = id,
                deltaX = matchFrom.destructured.component1().toInt(),
                deltaY = matchFrom.destructured.component2().toInt(),
                from = matchFrom.destructured.component3()
            )
        } else if (matchBetween != null) {
            Instruction.Between(
                id = id,
                one = matchBetween.destructured.component1(),
                two = matchBetween.destructured.component2(),
            )
        } else {
            error("Invalid input")
        }
        instruction
    }.toSet()

    fun part1(input: List<String>): String {
        val instructions = parseInstructions(input)
        return calculateActualPosition("SHOVEL", instructions = instructions).let { "${it.x},${it.y}" }
    }

    fun nameX(name: String): String = name + "_X"
    fun nameY(name: String): String = name + "_Y"

    fun part2(input: List<String>): String {
        val instructions = parseInstructions(input)

        val variables = mutableMapOf<String, RealExpr>()

        val context = Context()
        fun getOrCreate(name: String): RealExpr {
            return variables[name] ?: context.mkRealConst(name)
        }

        // create linear equation system and solve it using Z3
        val solver = context.mkOptimize()
        with(context) {
            instructions.forEachIndexed { index, instruction ->
                when (instruction) {
                    is Instruction.At -> {
                        solver.Add(mkEq(getOrCreate(nameX(instruction.id)), mkReal(instruction.x)))
                        solver.Add(mkEq(getOrCreate(nameY(instruction.id)), mkReal(instruction.y)))
                    }

                    is Instruction.From -> {
                        solver.Add(
                            mkEq(
                                getOrCreate(nameX(instruction.id)),
                                mkAdd(getOrCreate(nameX(instruction.from)), mkReal(instruction.deltaX))
                            )
                        )
                        solver.Add(
                            mkEq(
                                getOrCreate(nameY(instruction.id)),
                                mkAdd(getOrCreate(nameY(instruction.from)), mkReal(instruction.deltaY))
                            )
                        )
                    }

                    is Instruction.Between -> {
                        solver.Add(
                            mkEq(
                                mkMul(getOrCreate(nameX(instruction.id)), mkReal(2)),
                                mkAdd(getOrCreate(nameX(instruction.one)), getOrCreate(nameX(instruction.two))),
                            )
                        )
                        solver.Add(
                            mkEq(
                                mkMul(getOrCreate(nameY(instruction.id)), mkReal(2)),
                                mkAdd(getOrCreate(nameY(instruction.one)), getOrCreate(nameY(instruction.two))),
                            )
                        )
                    }
                }
            }
        }
        val positionX = getOrCreate(nameX("X"))
        val positionY = getOrCreate(nameY("X"))
        solver.Check()
        val posX = (solver.model.evaluate(positionX, false))
        val posY = (solver.model.evaluate(positionY, false))

        return "$posX,$posY"
    }

    // Or read a large test input from the `src/Day01_test.txt` file:
    check(part1(readInput("Day07_test")) == "10185,13797")

    // Read the input from the `src/Day01.txt` file.
    val input = readInput("Day07")
    part1(input).println()

    part2(input).println()
}
