package bg.tu_varna.sit.si.abtmu.projectzar.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Transaction
import bg.tu_varna.sit.si.abtmu.projectzar.data.local.entity.RollEntity
import bg.tu_varna.sit.si.abtmu.projectzar.data.local.entity.RollResultEntity
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class NewRollResult(
    val typeId: Int,
    val faceValue: Int
)

data class RollHistoryRow(
    val rollId: Long,
    val rolledAt: Long,
    val dieNumber: Int,
    val sides: Int,
    val faceValue: Int
)

data class DiceCountRow(val sides: Int, val diceCount: Long, val totalRolls: Long)

private const val ROLL_ROWS = """
    SELECT
        r.roll_id AS rollId,
        r.rolled_at AS rolledAt,
        rr.die_number AS dieNumber,
        dt.sides AS sides,
        rr.face_value AS faceValue
    FROM rolls AS r
    JOIN roll_results AS rr ON rr.roll_id = r.roll_id
    JOIN dice_types AS dt ON dt.type_id = rr.type_id
"""

@Dao
abstract class RollDao {
    @Query(
        """
        SELECT dt.sides, COUNT(rr.roll_id) AS diceCount,
               (SELECT COUNT(*) FROM rolls) AS totalRolls
        FROM dice_types AS dt
        LEFT JOIN roll_results AS rr ON rr.type_id = dt.type_id
        GROUP BY dt.type_id, dt.sides
        ORDER BY dt.sides
        """
    )
    abstract fun observeStatistics(): Flow<List<DiceCountRow>>

    @Query(ROLL_ROWS + " ORDER BY r.rolled_at DESC, r.roll_id DESC, rr.die_number ASC")
    abstract fun observeRollHistory(): Flow<List<RollHistoryRow>>

    @Query(ROLL_ROWS + " WHERE r.roll_id = :rollId ORDER BY rr.die_number")
    abstract suspend fun getRollResults(rollId: Long): List<RollHistoryRow>

    @Insert
    protected abstract  suspend fun insertRoll(roll: RollEntity): Long

    @Insert
    protected abstract  suspend fun insertResults(result: List<RollResultEntity>)

    @Transaction
    open suspend fun saveRoll(
        rolledAt: Long,
        result: List<NewRollResult>
    ): Long {
        require(result.isNotEmpty()) { "Хвърлянето трябва да съдържа поне един зар."}

        val rollId = insertRoll(RollEntity(rolledAt = rolledAt))

        val rows = result.mapIndexed { index, result ->
            RollResultEntity(
                rollId = rollId,
                dieNumber = index + 1,
                typeId = result.typeId,
                faceValue = result.faceValue
            )
        }

        insertResults(rows)
        return rollId
    }
}
