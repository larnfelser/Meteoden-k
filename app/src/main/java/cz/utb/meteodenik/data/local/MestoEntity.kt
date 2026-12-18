package cz.utb.meteodenik.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "mesta")
data class MestoEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "_id")
    val id: Long = 0,
    val nazev: String,
    val sirka: Double?,
    val delka: Double?,
    val teplota: Double? = null
)