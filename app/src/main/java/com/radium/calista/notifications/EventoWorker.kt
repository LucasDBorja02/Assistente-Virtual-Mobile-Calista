package com.radium.calista.notifications

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class EventoWorker(
    private val context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val titulo = inputData.getString("titulo") ?: "Evento"
        val descricao = inputData.getString("descricao") ?: ""
        val id = inputData.getInt("id", 0)

        // Dispara a notificação usando o helper
        NotificationHelper.showNotification(
            context,
            "Lembrete: $titulo",
            descricao,
            id
        )

        return Result.success()
    }
}
