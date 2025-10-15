package com.radium.calista.worker

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.radium.calista.data.AppDatabase
import com.radium.calista.utils.generateInvestmentReport
import java.util.*

class InvestmentReportWorker(appContext: Context, params: WorkerParameters) :
    Worker(appContext, params) {

    override fun doWork(): Result {
        return try {
            val dao = AppDatabase.getDatabase(applicationContext).investmentDao()
            val investimentos = dao.getInvestmentsNow() // vamos criar essa função no DAO
            val file = generateInvestmentReport(applicationContext, investimentos)
            // Aqui apenas gera e salva o PDF. Pode-se adicionar envio automático se quiser.
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
