package com.radium.calista.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "financas")
data class FinanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val descricao: String,
    val valor: Double,
    val tipo: String, // "entrada" ou "saida"
    val categoria: String = "Outros", // 👈 valor padrão
    val timestamp: Long = System.currentTimeMillis()
)
