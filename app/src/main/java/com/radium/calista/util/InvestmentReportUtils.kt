package com.radium.calista.utils

import android.content.Context
import android.graphics.BitmapFactory
import android.os.Environment
import com.itextpdf.text.*
import com.itextpdf.text.pdf.PdfPTable
import com.itextpdf.text.pdf.PdfWriter
import com.radium.calista.data.InvestmentEntity
import java.io.File
import java.io.FileOutputStream

fun generateInvestmentReport(context: Context, investimentos: List<InvestmentEntity>): File {
    val doc = Document()
    val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Relatorio_Investimentos.pdf")
    PdfWriter.getInstance(doc, FileOutputStream(file))
    doc.open()

    try {
        val logoStream = context.resources.openRawResource(
            context.resources.getIdentifier("ic_launcher", "mipmap", context.packageName)
        )
        val bmp = BitmapFactory.decodeStream(logoStream)
        val stream = java.io.ByteArrayOutputStream()
        bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, stream)
        val image = Image.getInstance(stream.toByteArray())
        image.scaleAbsolute(80f, 80f)
        image.alignment = Element.ALIGN_CENTER
        doc.add(image)
    } catch (_: Exception) {}

    val title = Paragraph(
        "📊 Relatório de Investimentos\n\n",
        Font(Font.FontFamily.HELVETICA, 20f, Font.BOLD, BaseColor(3, 218, 198))
    )
    title.alignment = Element.ALIGN_CENTER
    doc.add(title)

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
    doc.add(Paragraph("\n"))
    val total = investimentos.sumOf { it.valor }
    val lucro = investimentos.sumOf { it.lucroPrevisto ?: 0.0 }
    doc.add(Paragraph("💰 Total Investido: R$ $total"))
    doc.add(Paragraph("📈 Lucro Previsto: R$ $lucro"))
    doc.close()
    return file
}
