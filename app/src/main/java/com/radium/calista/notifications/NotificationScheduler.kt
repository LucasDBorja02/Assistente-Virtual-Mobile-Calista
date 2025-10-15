package com.radium.calista.notifications

import android.content.Context
import androidx.work.*
import com.radium.calista.data.EventoEntity
import org.threeten.bp.*
import java.util.concurrent.TimeUnit

fun agendarNotificacoes(context: Context, evento: EventoEntity) {
    val hora = evento.hora ?: return
    val dataHoraEvento = LocalDateTime.of(evento.data, hora)
    val agora = LocalDateTime.now()

    val lembretes = listOf(32L, 24L, 12L, 6L, 3L, 1L)

    for ((index, horas) in lembretes.withIndex()) {
        val disparo = dataHoraEvento.minusHours(horas)
        if (disparo.isAfter(agora)) {
            val delay = Duration.between(agora, disparo).toMillis()

            val work = OneTimeWorkRequestBuilder<EventoWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf(
                        "id" to (evento.id * 10 + index),
                        "titulo" to evento.titulo,
                        "descricao" to (evento.descricao ?: "")
                    )
                )
                .build()

            WorkManager.getInstance(context).enqueue(work)
        }
    }
}
