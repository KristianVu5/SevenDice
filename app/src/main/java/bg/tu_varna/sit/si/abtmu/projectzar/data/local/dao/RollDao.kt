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

@Dao
abstract class RollDao {

    @Query(
        """
    SELECT
        r.roll_id AS rollId,
        r.rolled_at AS rolledAt,
        rr.die_number AS dieNumber,
        dt.sides AS sides,
        rr.face_value AS faceValue
    FROM rolls AS r
    JOIN roll_results AS rr ON rr.roll_id = r.roll_id
    JOIN dice_types AS dt ON dt.type_id = rr.type_id
    ORDER BY r.rolled_at DESC, r.roll_id DESC, rr.die_number ASC
    """
    )
    abstract fun observeRollHistory(): Flow<List<RollHistoryRow>>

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