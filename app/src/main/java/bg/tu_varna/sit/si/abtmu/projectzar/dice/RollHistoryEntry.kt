package bg.tu_varna.sit.si.abtmu.projectzar.dice

    data class RollHistoryEntry(
        val rollId: Long,
        val rolledAt:Long,
        val results: List<DieResult>
    ) {
        val total: Int
            get() = results.sumOf { die -> die.value }
    }
