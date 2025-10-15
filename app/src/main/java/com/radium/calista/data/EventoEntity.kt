package com.radium.calista.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime

@Entity(tableName = "eventos")
data class EventoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // Identificador único autogerado pelo Room

    val titulo: String,
    val descricao: String?,
    val data: LocalDate,
    val hora: LocalTime?,
    val urgencia: String? // "NORMAL", "URGENTE", "MUITO_URGENTE"
)
