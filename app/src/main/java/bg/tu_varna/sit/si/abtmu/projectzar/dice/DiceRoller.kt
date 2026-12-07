package bg.tu_varna.sit.si.abtmu.projectzar.dice

import kotlin.random.Random

fun rollDie(sides: Int, random: Random = Random.Default): Int {
    require(sides > 0) { "Броят на страните трябва да е положителен." }
    return (1..sides).random(random)
}

fun rollDice(
    sidesPerDie: List<Int>,
    random: Random = Random.Default
): List<DieResult> {
    return sidesPerDie.map {sides ->
        DieResult(sides = sides, value = rollDie(sides, random))
    }
}