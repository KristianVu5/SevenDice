package bg.tu_varna.sit.si.abtmu.projectzar.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "dice_types",
    indices = [
        Index(value = ["sides"], unique = true)
    ]
)

data class DiceTypeEntity(

    @PrimaryKey
    @ColumnInfo(name = "type_id")
    val typeId: Int,

    @ColumnInfo(name = "sides")
    val sides: Int
)
