package bg.tu_varna.sit.si.abtmu.projectzar.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import bg.tu_varna.sit.si.abtmu.projectzar.dice.MAX_DICE_PER_TYPE
import bg.tu_varna.sit.si.abtmu.projectzar.dice.rollDice
import bg.tu_varna.sit.si.abtmu.projectzar.dice.supportedDiceSides

private const val FACES_KEY = "faces"
private const val ROLL_COUNT_KEY = "rollCount"

class RollViewModel(private val savedState: SavedStateHandle) : ViewModel(){
    init {
        // Older versions allowed unlimited quantities.
        val trimmedSides = supportedDiceSides.filter { (savedState.get<Int>(quantityKey(it)) ?: 0) > MAX_DICE_PER_TYPE }
        if (trimmedSides.isNotEmpty()) {
            trimmedSides.forEach { savedState[quantityKey(it)] = MAX_DICE_PER_TYPE }
            prepareTable()
        }
    }

    val sidesPerDie: List<Int>
        get() = buildList {
           for (sides in supportedDiceSides) {
               repeat(quantityFor(sides).value) {
                   add(sides)
               }
           }
        }

    val faces = savedState.getStateFlow(FACES_KEY, intArrayOf())

    fun prepareTable() {
        savedState[FACES_KEY] = IntArray(sidesPerDie.size) { 1 }
        savedState[ROLL_COUNT_KEY] = 0
    }
    val rollCount = savedState.getStateFlow(ROLL_COUNT_KEY,0)

    private fun quantityKey(sides: Int): String = "quantity_$sides"

    fun quantityFor(sides: Int) = savedState.getStateFlow(quantityKey(sides), 0)

    fun setQuantity(sides: Int, quantity: Int) {
        require(quantity >= 0) { "Количеството трябва да е поне нула."}
        savedState[quantityKey(sides)] = quantity.coerceAtMost(MAX_DICE_PER_TYPE)
    }
    fun roll() {
        val results = rollDice(sidesPerDie)
        savedState[FACES_KEY] = results.map { it.value }.toIntArray()
        savedState[ROLL_COUNT_KEY] = rollCount.value + 1
    }
}
