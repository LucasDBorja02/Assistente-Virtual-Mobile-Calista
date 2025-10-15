package com.radium.calista.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface EventoDao {
    @Query("SELECT * FROM eventos ORDER BY data, hora")
    fun getEventos(): Flow<List<EventoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(evento: EventoEntity)

    @Update
    suspend fun update(evento: EventoEntity)

    @Delete
    suspend fun delete(evento: EventoEntity)
}
