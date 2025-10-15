package com.radium.calista.models

import java.time.LocalDateTime

data class Evento(
    val id: Int,
    val titulo: String,
    val descricao: String,
    val dataHora: LocalDateTime
)
