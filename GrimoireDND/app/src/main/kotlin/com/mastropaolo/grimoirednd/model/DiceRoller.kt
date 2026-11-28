package com.mastropaolo.grimoirednd.model

import kotlin.random.Random

enum class RollMode(val label: String) {
    NORMAL("Normale"),
    ADVANTAGE("Vantaggio"),
    DISADVANTAGE("Svantaggio")
}

data class DiceRollResult(
    val id: Long = System.nanoTime(),
    val title: String,
    val formula: String,
    val mode: RollMode,
    val rolls: List<Int>,
    val keptRolls: List<Int>,
    val modifier: Int,
    val total: Int,
    val isNat20: Boolean = false,
    val isNat1: Boolean = false
)

object DiceRoller {
    private val termRegex = Regex("""([+-]?)(\d*)d(\d+)|([+-]?\d+)""", RegexOption.IGNORE_CASE)

    fun rollD20(title: String, modifier: Int, mode: RollMode = RollMode.NORMAL): DiceRollResult {
        val r1 = Random.nextInt(1, 21)
        val (rolls, kept) = when (mode) {
            RollMode.NORMAL -> listOf(r1) to listOf(r1)
            RollMode.ADVANTAGE -> {
                val r2 = Random.nextInt(1, 21)
                listOf(r1, r2) to listOf(maxOf(r1, r2))
            }
            RollMode.DISADVANTAGE -> {
                val r2 = Random.nextInt(1, 21)
                listOf(r1, r2) to listOf(minOf(r1, r2))
            }
        }
        val d20 = kept.first()
        val modStr = if (modifier == 0) "" else formatSigned(modifier)
        return DiceRollResult(
            title = title,
            formula = "1d20$modStr",
            mode = mode,
            rolls = rolls,
            keptRolls = kept,
            modifier = modifier,
            total = d20 + modifier,
            isNat20 = d20 == 20,
            isNat1 = d20 == 1
        )
    }

    fun rollFormula(title: String, rawFormula: String, mode: RollMode = RollMode.NORMAL): DiceRollResult {
        val cleaned = rawFormula.replace(" ", "").trim()
        if (cleaned.isEmpty()) return rollD20(title, 0, mode)

        // Pure signed modifier like "+9" -> treat as 1d20+9
        val pureMod = cleaned.toIntOrNull()
        if (pureMod != null) {
            return rollD20(title, pureMod, mode)
        }

        // Single d20 expression with advantage/disadvantage
        val singleD20 = Regex("""^1?d20([+-]\d+)?$""", RegexOption.IGNORE_CASE).matchEntire(cleaned)
        if (singleD20 != null) {
            val mod = singleD20.groupValues[1].toIntOrNull() ?: 0
            return rollD20(title, mod, mode)
        }

        val allRolls = mutableListOf<Int>()
        var diceSum = 0
        var modSum = 0
        var matchedAny = false

        for (match in termRegex.findAll(cleaned)) {
            matchedAny = true
            val dieSidesStr = match.groupValues[3]
            if (dieSidesStr.isNotEmpty()) {
                val sign = if (match.groupValues[1] == "-") -1 else 1
                val count = (match.groupValues[2].toIntOrNull() ?: 1).coerceIn(1, 50)
                val sides = dieSidesStr.toIntOrNull()?.coerceIn(2, 1000) ?: 6
                repeat(count) {
                    val roll = Random.nextInt(1, sides + 1)
                    allRolls.add(roll * sign)
                    diceSum += roll * sign
                }
            } else {
                val flat = match.groupValues[4].toIntOrNull() ?: 0
                modSum += flat
            }
        }

        if (!matchedAny) return rollD20(title, 0, mode)

        return DiceRollResult(
            title = title,
            formula = cleaned,
            mode = RollMode.NORMAL,
            rolls = allRolls,
            keptRolls = allRolls,
            modifier = modSum,
            total = diceSum + modSum
        )
    }

    fun rollMultiple(title: String, count: Int, sides: Int, modifier: Int = 0): DiceRollResult {
        val safeCount = count.coerceIn(1, 30)
        val safeSides = sides.coerceIn(2, 1000)
        val rolls = List(safeCount) { Random.nextInt(1, safeSides + 1) }
        val modStr = if (modifier == 0) "" else formatSigned(modifier)
        return DiceRollResult(
            title = title,
            formula = "${safeCount}d${safeSides}$modStr",
            mode = RollMode.NORMAL,
            rolls = rolls,
            keptRolls = rolls,
            modifier = modifier,
            total = rolls.sum() + modifier,
            isNat20 = safeCount == 1 && safeSides == 20 && rolls.first() == 20,
            isNat1 = safeCount == 1 && safeSides == 20 && rolls.first() == 1
        )
    }
}
