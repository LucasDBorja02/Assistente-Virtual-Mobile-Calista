package com.radium.calista.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    @Query("SELECT * FROM financas ORDER BY timestamp DESC")
    fun getAll(): Flow<List<FinanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(finance: FinanceEntity)

    @Delete
    suspend fun delete(finance: FinanceEntity)

    @Query("DELETE FROM financas")
    suspend fun clearAll()

    @Update
    suspend fun update(finance: FinanceEntity)

}
