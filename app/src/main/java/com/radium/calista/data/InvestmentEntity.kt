package com.radium.calista.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "investimentos")
data class InvestmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,          // Ex.: "Tesouro Selic"
    val valor: Double,           // Valor investido
    val dataAplicacao: String,   // Data da aplicação (yyyy-MM-dd)
    val dataLucro: String?,      // Data prevista de lucro/resgate
    val lucroPrevisto: Double?,  // Lucro esperado
    val finalizado: Boolean = false // Se já resgatou ou não
)
