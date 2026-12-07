package bg.tu_varna.sit.si.abtmu.projectzar

import bg.tu_varna.sit.si.abtmu.projectzar.dice.rollDice
import bg.tu_varna.sit.si.abtmu.projectzar.dice.rollDie
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiceRollerTest {

    @Test
    fun twentySidedDieProducesAllTwentyFaces() {
        val random = Random(42)

        val results = List(200) {
            rollDie(sides = 20, random = random)
        }

        assertEquals((1..20).toSet(), results.toSet())
    }

    @Test
    fun mixedRollKeepsEachDieAndItsResult() {
        val results = rollDice(listOf(6, 6, 20), Random(42))

        assertEquals(listOf(6, 6, 20), results.map { it.sides })
        assertTrue(results.all { it.value in 1..it.sides })
    }
}