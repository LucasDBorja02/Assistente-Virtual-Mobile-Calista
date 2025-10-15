package com.radium.calista.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notas")
data class NotaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val conteudo: String? = null,
    val midias: List<MidiaEntity> = emptyList(),
    val desenho: String? = null
)
