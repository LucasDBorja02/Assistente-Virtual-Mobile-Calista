package com.radium.calista.util

import android.content.Context
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.radium.calista.data.FinanceEntity
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

object FinanceReport {

    fun exportToPdf(context: Context, month: String, financas: List<FinanceEntity>): File? {
        if (financas.isEmpty()) return null

        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
        val page = pdfDocument.startPage(pageInfo)

        val canvas = page.canvas
        val paint = android.graphics.Paint().apply {
            textSize = 14f
            isFakeBoldText = false
        }

        val bold = android.graphics.Paint().apply {
            textSize = 16f
            isFakeBoldText = true
        }

        var y = 40

        // Cabeçalho
        canvas.drawText("Relatório Financeiro - $month", 40f, y.toFloat(), bold)
        y += 40

        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
        val currency = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

        var totalEntradas = 0.0
        var totalSaidas = 0.0

        financas.forEach { f ->
            val linha = "${sdf.format(Date(f.timestamp))}  -  ${f.descricao}  (${f.tipo})"
            val valor = currency.format(f.valor)

            canvas.drawText(linha, 40f, y.toFloat(), paint)
            canvas.drawText(valor, 420f, y.toFloat(), paint)

            if (f.tipo == "entrada") totalEntradas += f.valor else totalSaidas += f.valor
            y += 25
        }

        y += 30
        canvas.drawText("Entradas: ${currency.format(totalEntradas)}", 40f, y.toFloat(), bold)
        y += 25
        canvas.drawText("Saídas: ${currency.format(totalSaidas)}", 40f, y.toFloat(), bold)
        y += 25
        canvas.drawText("Saldo: ${currency.format(totalEntradas - totalSaidas)}", 40f, y.toFloat(), bold)

        pdfDocument.finishPage(page)

        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        val file = File(dir, "relatorio_$month.pdf")

        pdfDocument.writeTo(FileOutputStream(file))
        pdfDocument.close()

        return file
    }
}
