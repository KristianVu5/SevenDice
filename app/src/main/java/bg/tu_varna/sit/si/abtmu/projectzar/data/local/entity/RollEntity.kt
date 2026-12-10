package bg.tu_varna.sit.si.abtmu.projectzar.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rolls")
data class RollEntity(

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "roll_id")
    val rollId: Long = 0L,

    @ColumnInfo(name = "rolled_at")
    val rolledAt: Long
)

