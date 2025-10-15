package com.radium.calista.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InvestmentDao {
    @Query("SELECT * FROM investimentos ORDER BY id DESC")
    fun getInvestments(): Flow<List<InvestmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(investment: InvestmentEntity)

    @Update
    suspend fun update(investment: InvestmentEntity)

    @Delete
    suspend fun delete(investment: InvestmentEntity)

    @Query("DELETE FROM investimentos")
    suspend fun clearAll()

    @Query("SELECT * FROM investimentos ORDER BY id DESC")
    fun getInvestmentsNow(): List<InvestmentEntity>

}
