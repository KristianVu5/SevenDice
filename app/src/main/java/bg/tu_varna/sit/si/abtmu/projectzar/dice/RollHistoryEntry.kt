package bg.tu_varna.sit.si.abtmu.projectzar.dice

data class RollHistoryEntry(
    val rollId: Long,
    val rolledAt: Long,
    val results: List<DieResult>
) {
    val total: Int get() = results.sumOf { it.value }
    val quantities by lazy { results.groupingBy { it.sides }.eachCount() }
    val canReuse: Boolean get() = quantities.isValidSelection()
}

internal fun Map<Int, Int>.isValidSelection(): Boolean =
    isNotEmpty() && all { (sides, count) ->
        sides in supportedDiceSides && count in 1..MAX_DICE_PER_TYPE
    }

sealed interface HistoryDeletion {
    data class Single(val id: Long) : HistoryDeletion

    // Keep rolls added after the confirmation dialog opened.
    data class All(val lastId: Long) : HistoryDeletion
}
