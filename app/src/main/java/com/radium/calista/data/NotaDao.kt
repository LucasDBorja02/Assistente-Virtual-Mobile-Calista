package com.radium.calista.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NotaDao {
    @Query("SELECT * FROM notas ORDER BY id DESC")
    fun getNotas(): Flow<List<NotaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(nota: NotaEntity)

    @Update
    suspend fun update(nota: NotaEntity)

    @Delete
    suspend fun delete(nota: NotaEntity)
}
