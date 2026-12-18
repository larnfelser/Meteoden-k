package cz.utb.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MestoDao {

    @Query("SELECT * FROM mesta ORDER BY _id")
    fun sledujMesta(): Flow<List<MestoEntity>>

    @Query("SELECT * FROM mesta ORDER BY _id")
    fun vsechnaMesta(): List<MestoEntity>

    @Query("SELECT * FROM mesta WHERE _id = :id")
    fun najdiMesto(id: Long): MestoEntity?

    @Insert
    fun vlozMesto(mesto: MestoEntity): Long

    @Query("DELETE FROM mesta WHERE _id = :id")
    fun smazMesto(id: Long): Int

    @Query("UPDATE mesta SET teplota = :teplota WHERE _id = :id")
    suspend fun aktualizujTeplotu(id: Long, teplota: Double?)
}