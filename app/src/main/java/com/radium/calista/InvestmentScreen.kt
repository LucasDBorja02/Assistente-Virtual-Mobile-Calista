package com.radium.calista

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.livedata.observeAsState
import com.itextpdf.text.*
import com.itextpdf.text.pdf.PdfPTable
import com.itextpdf.text.pdf.PdfWriter
import com.radium.calista.data.InvestmentEntity
import com.radium.calista.viewmodel.InvestmentViewModel
import com.radium.calista.ui.InvestmentCharts
import java.io.File
import java.io.FileOutputStream
import java.util.*
import androidx.core.content.FileProvider

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvestmentScreen(vm: InvestmentViewModel = viewModel()) {
    val investimentos by vm.investments.observeAsState(emptyList())
    val context = LocalContext.current

    // Filtros
    var filtroMes by remember { mutableStateOf(Calendar.getInstance().get(Calendar.MONTH) + 1) }
    var filtroAno by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR)) }

    // Estados do formulário
    var titulo by remember { mutableStateOf("") }
    var valor by remember { mutableStateOf("") }
    var dataAplicacao by remember { mutableStateOf("") }
    var dataLucro by remember { mutableStateOf("") }
    var lucroPrevisto by remember { mutableStateOf("") }

    // DatePickers
    val calendar = Calendar.getInstance()
    val datePickerAplicacao = DatePickerDialog(
        context,
        { _, year, month, day ->
            dataAplicacao = "%04d-%02d-%02d".format(year, month + 1, day)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )
    val datePickerLucro = DatePickerDialog(
        context,
        { _, year, month, day ->
            dataLucro = "%04d-%02d-%02d".format(year, month + 1, day)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // Filtrar
    val investimentosFiltrados = investimentos.filter { inv ->
        try {
            val partes = inv.dataAplicacao.split("-")
            val ano = partes[0].toInt()
            val mes = partes[1].toInt()
            ano == filtroAno && mes == filtroMes
        } catch (_: Exception) {
            true
        }
    }.reversed()

    // 📊 Resumo
    val totalInvestido = investimentosFiltrados.sumOf { it.valor }
    val totalLucroPrevisto = investimentosFiltrados.sumOf { it.lucroPrevisto ?: 0.0 }
    val totalFinalizados = investimentosFiltrados.count { it.finalizado }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Investimentos", color = Color.White) },
                actions = {
                    IconButton(onClick = { vm.clearInvestments() }) {
                        Icon(Icons.Default.Delete, contentDescription = "Limpar", tint = Color.Red)
                    }
                    IconButton(onClick = {
                        val file = generateInvestmentReport(context, investimentosFiltrados)
                        sharePdf(context, file)
                    }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Exportar PDF", tint = Color(0xFF03DAC6))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D0D0D))
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFF0D0D0D)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 🔎 Filtros
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Seleção de Mês
                    var expandedMes by remember { mutableStateOf(false) }
                    val nomesMeses = listOf("Jan","Fev","Mar","Abr","Mai","Jun","Jul","Ago","Set","Out","Nov","Dez")

                    ExposedDropdownMenuBox(
                        expanded = expandedMes,
                        onExpandedChange = { expandedMes = !expandedMes },
                        modifier = Modifier.weight(1f).padding(end = 4.dp)
                    ) {
                        OutlinedTextField(
                            value = "${filtroMes} - ${nomesMeses[filtroMes - 1]}",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Mês") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMes) },
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedMes,
                            onDismissRequest = { expandedMes = false }
                        ) {
                            nomesMeses.forEachIndexed { index, nome ->
                                DropdownMenuItem(
                                    text = { Text(nome) },
                                    onClick = {
                                        filtroMes = index + 1
                                        expandedMes = false
                                    }
                                )
                            }
                        }
                    }

                    // Seleção de Ano
                    var expandedAno by remember { mutableStateOf(false) }
                    val anoAtual = Calendar.getInstance().get(Calendar.YEAR)
                    val anos = (anoAtual - 5..anoAtual + 5).toList()

                    ExposedDropdownMenuBox(
                        expanded = expandedAno,
                        onExpandedChange = { expandedAno = !expandedAno },
                        modifier = Modifier.weight(1f).padding(start = 4.dp)
                    ) {
                        OutlinedTextField(
                            value = filtroAno.toString(),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Ano") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedAno) },
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedAno,
                            onDismissRequest = { expandedAno = false }
                        ) {
                            anos.forEach { ano ->
                                DropdownMenuItem(
                                    text = { Text(ano.toString()) },
                                    onClick = {
                                        filtroAno = ano
                                        expandedAno = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 📊 Resumo
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Resumo", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("💰 Total Investido: R$ $totalInvestido", color = Color(0xFF03DAC6))
                        Text("📈 Lucro Previsto: R$ $totalLucroPrevisto", color = Color.Green)
                        Text("✅ Finalizados: $totalFinalizados / ${investimentosFiltrados.size}", color = Color.Gray)
                    }
                }
            }

            // 📌 Formulário
            item {
                Column {
                    OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Título") })
                    OutlinedTextField(
                        value = valor,
                        onValueChange = { valor = it },
                        label = { Text("Valor Investido") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = dataAplicacao,
                        onValueChange = {},
                        label = { Text("Data Aplicação") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        trailingIcon = {
                            IconButton(onClick = { datePickerAplicacao.show() }) {
                                Icon(Icons.Default.DateRange, contentDescription = "Selecionar Data")
                            }
                        }
                    )
                    OutlinedTextField(
                        value = dataLucro,
                        onValueChange = {},
                        label = { Text("Data Lucro") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        trailingIcon = {
                            IconButton(onClick = { datePickerLucro.show() }) {
                                Icon(Icons.Default.DateRange, contentDescription = "Selecionar Data")
                            }
                        }
                    )
                    OutlinedTextField(
                        value = lucroPrevisto,
                        onValueChange = { lucroPrevisto = it },
                        label = { Text("Lucro Previsto (opcional)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(onClick = {
                            if (titulo.isNotBlank() && valor.isNotBlank() && dataAplicacao.isNotBlank()) {
                                vm.addInvestment(
                                    titulo,
                                    valor.toDoubleOrNull() ?: 0.0,
                                    dataAplicacao,
                                    dataLucro.ifBlank { null },
                                    lucroPrevisto.toDoubleOrNull()
                                )
                                titulo = ""; valor = ""; dataAplicacao = ""; dataLucro = ""; lucroPrevisto = ""
                            }
                        }) {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Salvar")
                        }
                        OutlinedButton(onClick = {
                            titulo = ""; valor = ""; dataAplicacao = ""; dataLucro = ""; lucroPrevisto = ""
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Limpar")
                            Spacer(Modifier.width(6.dp))
                            Text("Limpar")
                        }
                    }
                }
            }

            // 📊 Gráficos
            if (investimentosFiltrados.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(16.dp))
                    InvestmentCharts(investimentosFiltrados)
                }
            }

            // 📌 Lista
            items(investimentosFiltrados) { inv ->
                InvestmentItem(inv, vm)
            }
        }
    }
}

@Composable
fun InvestmentItem(inv: InvestmentEntity, vm: InvestmentViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(4.dp),
        colors = CardDefaults.cardColors(containerColor = if (inv.finalizado) Color(0xFF2E7D32) else Color(0xFF1E1E1E)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(inv.titulo, color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text("Valor: R$ ${inv.valor}", color = Color(0xFF03DAC6))
                Text("Aplicado em: ${inv.dataAplicacao}", color = Color.Gray)
                inv.dataLucro?.let { Text("Lucro em: $it", color = Color.Gray) }
                inv.lucroPrevisto?.let { Text("Lucro Previsto: R$ $it", color = Color.Green) }
                Text(if (inv.finalizado) "✅ Finalizado" else "⏳ Ativo", color = if (inv.finalizado) Color.Green else Color.Yellow)
            }
            Row {
                if (!inv.finalizado) {
                    IconButton(onClick = { vm.updateInvestment(inv.copy(finalizado = true)) }) {
                        Icon(Icons.Default.Check, contentDescription = "Finalizar", tint = Color.Green)
                    }
                }
                IconButton(onClick = { vm.deleteInvestment(inv) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = Color.Red)
                }
            }
        }
    }
}

// 📄 Gera PDF
fun generateInvestmentReport(context: android.content.Context, investimentos: List<InvestmentEntity>): File {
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

    val title = Paragraph("📊 Relatório de Investimentos\n\n",
        Font(Font.FontFamily.HELVETICA, 20f, Font.BOLD, BaseColor(3, 218, 198)))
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

// 📤 Compartilhar PDF
fun sharePdf(context: android.content.Context, file: File) {
    try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider", // mesmo authorities do Manifest
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "Compartilhar Relatório"))
    } catch (e: Exception) {
        e.printStackTrace()
        android.widget.Toast.makeText(
            context,
            "Erro ao compartilhar PDF: ${e.message}",
            android.widget.Toast.LENGTH_LONG
        ).show()
    }
}
