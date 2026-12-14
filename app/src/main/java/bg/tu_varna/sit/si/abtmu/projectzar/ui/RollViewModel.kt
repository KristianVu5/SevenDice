package bg.tu_varna.sit.si.abtmu.projectzar.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bg.tu_varna.sit.si.abtmu.projectzar.dice.DieResult
import bg.tu_varna.sit.si.abtmu.projectzar.dice.HistoryDeletion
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
import bg.tu_varna.sit.si.abtmu.projectzar.dice.RollStatistics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.stateIn

private const val FACES_KEY = "faces"
private const val ROLL_COUNT_KEY = "rollCount"
private const val LAST_ROLL_ID_KEY = "lastRollId"

enum class DeletionState { Idle, Deleting, Failed }

class RollViewModel(
    private val savedState: SavedStateHandle,
    historyFlow: Flow<List<RollHistoryEntry>>,
    statisticsFlow: Flow<RollStatistics>,
    val getRoll: suspend (Long) -> RollHistoryEntry?,
    private val deleteHistory: suspend (HistoryDeletion) -> Unit,
    private val saveRoll: suspend (Long, List<DieResult>) -> Long
) : ViewModel() {
    private val saveMutex = Mutex()
    private var tableVersion = 0L
    private val mutableSaveFailed = MutableStateFlow(false)
    val saveFailed = mutableSaveFailed.asStateFlow()
    private val mutableDeletion = MutableStateFlow(DeletionState.Idle)
    val deletion = mutableDeletion.asStateFlow()
    private val statisticsAttempt = MutableStateFlow(0)
    private val historyAttempt = MutableStateFlow(0)
    val statistics = observeWithRetry(statisticsFlow, statisticsAttempt)
    val rollHistory = observeWithRetry(historyFlow, historyAttempt)

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun <T> observeWithRetry(
        source: Flow<T>,
        attempts: StateFlow<Int>
    ): StateFlow<ReadState<T>> = attempts.flatMapLatest {
        source.map<T, ReadState<T>> { ReadState.Loaded(it) }
            .onStart { emit(ReadState.Loading) }
            .catch { failure ->
                if (failure is CancellationException || failure !is Exception) throw failure
                emit(ReadState.ReadError)
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReadState.Loading)

    fun retryStatistics() {
        if (statistics.value == ReadState.ReadError) statisticsAttempt.update { it + 1 }
    }

    fun retryRollHistory() {
        if (rollHistory.value == ReadState.ReadError) historyAttempt.update { it + 1 }
    }

    fun deleteConfirmed(target: HistoryDeletion) {
        if (deletion.value == DeletionState.Deleting) return
        mutableDeletion.value = DeletionState.Deleting
        viewModelScope.launch {
            try {
                saveMutex.withLock {
                    deleteHistory(target)
                    val lastId = lastRollId.value
                    if (lastId != null && when (target) {
                        is HistoryDeletion.Single -> lastId == target.id
                        is HistoryDeletion.All -> lastId <= target.lastId
                    }) savedState[LAST_ROLL_ID_KEY] = null
                }
                mutableDeletion.value = DeletionState.Idle
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableDeletion.value = DeletionState.Failed
            }
        }
    }

    fun reuseDice(entry: RollHistoryEntry) {
        require(entry.canReuse)
        for (sides in supportedDiceSides) {
            setQuantity(sides, entry.quantities[sides] ?: 0)
        }
        prepareTable()
    }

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
    val lastRollId = savedState.getStateFlow<Long?>(LAST_ROLL_ID_KEY, null)

    fun prepareTable() {
        tableVersion++
        mutableSaveFailed.value = false
        savedState[FACES_KEY] = IntArray(sidesPerDie.size) { 1 }
        savedState[ROLL_COUNT_KEY] = 0
        savedState[LAST_ROLL_ID_KEY] = null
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
                val rollId = try {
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
                    savedState[LAST_ROLL_ID_KEY] = rollId
                    savedState[ROLL_COUNT_KEY] = rollCount.value + 1
                }
            }
        }
    }
}
