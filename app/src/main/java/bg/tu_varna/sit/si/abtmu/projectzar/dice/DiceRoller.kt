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
    return sidesPerDie.map { sides ->
        DieResult(sides = sides, value = rollDie(sides, random))
    }
}

/** Both the table and quick mode display the exact results passed to storage. */
internal suspend fun rollAndSave(
    sides: List<Int>,
    save: suspend (Long, List<DieResult>) -> Long
): RollHistoryEntry {
    val time = System.currentTimeMillis()
    val results = rollDice(sides)
    val id = save(time, results)
    return RollHistoryEntry(id, time, results)
}
