package bg.tu_varna.sit.si.abtmu.projectzar.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import bg.tu_varna.sit.si.abtmu.projectzar.dice.rollDice

private const val FACES_KEY = "faces"
private const val ROLL_COUNT_KEY = "rollCount"

class RollViewModel(private val savedState: SavedStateHandle) : ViewModel(){
    val sidesPerDie = listOf(6, 6, 20)

    val faces = savedState.getStateFlow(
        FACES_KEY,
        IntArray(sidesPerDie.size) {1}
    )
    val rollCount = savedState.getStateFlow(ROLL_COUNT_KEY,0)

    fun roll() {
        val results = rollDice(sidesPerDie)
        savedState[FACES_KEY] = results.map { it.value }.toIntArray()
        savedState[ROLL_COUNT_KEY] = rollCount.value + 1
    }
}