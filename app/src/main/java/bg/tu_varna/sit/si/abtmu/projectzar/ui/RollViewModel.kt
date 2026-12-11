package bg.tu_varna.sit.si.abtmu.projectzar.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bg.tu_varna.sit.si.abtmu.projectzar.dice.DieResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import bg.tu_varna.sit.si.abtmu.projectzar.dice.MAX_DICE_PER_TYPE
import bg.tu_varna.sit.si.abtmu.projectzar.dice.rollDice
import bg.tu_varna.sit.si.abtmu.projectzar.dice.supportedDiceSides
import bg.tu_varna.sit.si.abtmu.projectzar.dice.RollHistoryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

private const val FACES_KEY = "faces"
private const val ROLL_COUNT_KEY = "rollCount"

class RollViewModel(
    private val savedState: SavedStateHandle,
    historyFlow: Flow<List<RollHistoryEntry>>,
    private val saveRoll: suspend (Long, List<DieResult>) -> Long
) : ViewModel() {
    private val saveMutex = Mutex()
    private var tableVersion = 0L
    private val mutableSaveFailed = MutableStateFlow(false)
    val saveFailed = mutableSaveFailed.asStateFlow()
    val rollHistory: StateFlow<List<RollHistoryEntry>> = historyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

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
        tableVersion++
        mutableSaveFailed.value = false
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
        val sides = sidesPerDie
        if (sides.isEmpty()) return

        val rolledAt = System.currentTimeMillis()
        val results = rollDice(sides)
        val versionAtRoll = tableVersion
        viewModelScope.launch {
            saveMutex.withLock {
                try {
                    saveRoll(rolledAt, results)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    if (versionAtRoll == tableVersion) mutableSaveFailed.value = true
                    return@withLock
                }

                // A new selection may have opened while Room was writing this roll.
                if (versionAtRoll == tableVersion) {
                    mutableSaveFailed.value = false
                    savedState[FACES_KEY] = results.map { it.value }.toIntArray()
                    savedState[ROLL_COUNT_KEY] = rollCount.value + 1
                }
            }
        }
    }
}
