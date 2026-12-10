package bg.tu_varna.sit.si.abtmu.projectzar.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import bg.tu_varna.sit.si.abtmu.projectzar.data.local.entity.DiceTypeEntity

@Dao
interface DiceTypeDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(diceTypes: List<DiceTypeEntity>)

    @Query("SELECT * FROM dice_types ORDER BY sides ASC")
    suspend fun getAll(): List<DiceTypeEntity>

    @Query("SELECT type_id FROM dice_types WHERE sides = :sides")
    suspend fun getTypeBySides(sides: Int): Int?
}