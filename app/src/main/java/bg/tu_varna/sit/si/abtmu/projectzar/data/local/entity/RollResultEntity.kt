package bg.tu_varna.sit.si.abtmu.projectzar.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "roll_results",
    primaryKeys = ["roll_id", "die_number"],
    foreignKeys = [
        ForeignKey(
            entity = RollEntity::class,
            parentColumns = ["roll_id"],
            childColumns = ["roll_id"],
            onDelete = ForeignKey.CASCADE
        ),

        ForeignKey(
            entity = DiceTypeEntity::class,
            parentColumns = ["type_id"],
            childColumns = ["type_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],

    indices = [
        Index(value = ["type_id"])
    ]
)
data class RollResultEntity(

    @ColumnInfo(name = "roll_id")
    val rollId: Long,

    @ColumnInfo(name = "die_number")
    val dieNumber: Int,

    @ColumnInfo(name = "type_id")
    val typeId: Int,

    @ColumnInfo(name = "face_value")
    val faceValue: Int
)
