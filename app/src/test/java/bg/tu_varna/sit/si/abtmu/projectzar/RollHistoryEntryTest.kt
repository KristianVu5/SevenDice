package bg.tu_varna.sit.si.abtmu.projectzar

import bg.tu_varna.sit.si.abtmu.projectzar.dice.DieResult
import bg.tu_varna.sit.si.abtmu.projectzar.dice.RollHistoryEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class RollHistoryEntryTest {

    @Test
    fun totalAddsTheValueOfEveryDie() {
        val entry = RollHistoryEntry(
            rollId = 12L,
            rolledAt = 0L,
            results = listOf(
                DieResult(sides = 6, value = 4),
                DieResult(sides = 6, value = 4),
                DieResult(sides = 20, value = 17)
            )
        )

        val actualTotal = entry.total

        assertEquals(25, actualTotal)
    }
}