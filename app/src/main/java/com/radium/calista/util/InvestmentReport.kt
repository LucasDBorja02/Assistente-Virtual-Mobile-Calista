package com.radium.calista.utils

import android.content.Context
import android.os.Environment
import com.itextpdf.text.Document
import com.itextpdf.text.Element
import com.itextpdf.text.Paragraph
import com.itextpdf.text.pdf.PdfPTable
import com.itextpdf.text.pdf.PdfWriter
import com.radium.calista.data.InvestmentEntity
import java.io.File
import java.io.FileOutputStream

object InvestmentReport {
    fun generate(context: Context, investimentos: List<InvestmentEntity>): File {
        val doc = Document()
        val file = File(
            context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS),
            "Relatorio_Investimentos.pdf"
        )
        PdfWriter.getInstance(doc, FileOutputStream(file))
        doc.open()

        doc.add(Paragraph("📊 Relatório de Investimentos"))
        doc.add(Paragraph(" "))

        val table = PdfPTable(5)
        table.addCell("Título")
        table.addCell("Valor")
        table.addCell("Data Aplicação")
        table.addCell("Data Lucro")
        table.addCell("Status")

        investimentos.forEach {
            table.addCell(it.titulo)
            table.addCell("R$ ${it.valor}")
            table.addCell(it.dataAplicacao)
            table.addCell(it.dataLucro ?: "-")
            table.addCell(if (it.finalizado) "Finalizado" else "Ativo")
        }

        doc.add(table)
        doc.add(Paragraph(" "))
        val total = investimentos.sumOf { it.valor }
        val lucro = investimentos.sumOf { it.lucroPrevisto ?: 0.0 }
        doc.add(Paragraph("💰 Total Investido: R$ $total"))
        doc.add(Paragraph("📈 Lucro Previsto: R$ $lucro"))

        doc.close()
        return file
    }
}
