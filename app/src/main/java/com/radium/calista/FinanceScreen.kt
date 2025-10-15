package com.radium.calista.ui

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.radium.calista.data.FinanceEntity
import com.radium.calista.util.FinanceReport
import com.radium.calista.viewmodel.FinanceViewModel
import androidx.compose.runtime.livedata.observeAsState
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState


// 🔹 Resumo financeiro mais organizado
@Composable
fun FinanceSummary(totalEntradas: Double, totalSaidas: Double, saldo: Double) {
    val corSaldo = if (saldo >= 0) Color(0xFF4CAF50) else Color(0xFFFF5252)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Entradas", color = Color.Gray, fontWeight = FontWeight.Medium)
                Text(
                    NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(totalEntradas),
                    color = Color(0xFF03DAC6),
                    fontWeight = FontWeight.Bold
                )
            }

            Divider(
                color = Color.DarkGray,
                modifier = Modifier
                    .height(40.dp)
                    .width(1.dp)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Saídas", color = Color.Gray, fontWeight = FontWeight.Medium)
                Text(
                    NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(totalSaidas),
                    color = Color(0xFFFF5252),
                    fontWeight = FontWeight.Bold
                )
            }

            Divider(
                color = Color.DarkGray,
                modifier = Modifier
                    .height(40.dp)
                    .width(1.dp)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Saldo", color = Color.Gray, fontWeight = FontWeight.Medium)
                Text(
                    NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(saldo),
                    color = corSaldo,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(vm: FinanceViewModel = viewModel()) {
    val financas by vm.financas.observeAsState(emptyList())
    var descricao by remember { mutableStateOf("") }
    var valor by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("entrada") }
    var categoria by remember { mutableStateOf("Outros") }
    var filtroCategoria by remember { mutableStateOf("Todos") }
    var showMonthDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    // 🔹 Lista de categorias customizável
    var categorias by rememberSaveable {
        mutableStateOf(mutableListOf("Salário", "Alimentação", "Transporte", "Lazer", "Contas Fixas", "Outros"))
    }

    // Totais
    val totalEntradas = financas.filter { it.tipo == "entrada" }.sumOf { it.valor }
    val totalSaidas = financas.filter { it.tipo == "saida" }.sumOf { it.valor }
    val saldo = totalEntradas - totalSaidas

    // Lista de meses disponíveis
    val sdfMes = SimpleDateFormat("MMMM yyyy", Locale("pt", "BR"))
    val mesesDisponiveis = financas.map { sdfMes.format(Date(it.timestamp)) }.distinct().sortedDescending()

    // Filtragem por categoria
    val financasFiltradas = if (filtroCategoria == "Todos") financas
    else financas.filter { it.categoria == filtroCategoria }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Finanças", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E1E1E)
                ),
                actions = {
                    IconButton(onClick = { showMonthDialog = true }) {
                        Icon(
                            Icons.Default.PictureAsPdf,
                            contentDescription = "Exportar PDF",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (descricao.isNotBlank() && valor.isNotBlank()) {
                        vm.addFinance(tipo, descricao, valor.toDoubleOrNull() ?: 0.0, categoria)
                        descricao = ""
                        valor = ""
                        categoria = "Outros"
                    }
                },
                containerColor = Color(0xFF8A2BE2)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar", tint = Color.White)
            }
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0D0D0D))
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                FinanceSummary(totalEntradas, totalSaidas, saldo)
            }

            // Campo descrição
            item {
                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = { Text("Descrição") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = textFieldColors()
                )
            }

            // Campo valor
            item {
                OutlinedTextField(
                    value = valor,
                    onValueChange = { valor = it },
                    label = { Text("Valor") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = textFieldColors()
                )
            }

            // Categoria
            item {
                CategoriaDropdown(
                    selected = categoria,
                    options = categorias,
                    onSelected = { categoria = it },
                    onManage = { showCategoryDialog = true }
                )
            }

            // Botões de tipo
            item {
                Row {
                    Button(
                        onClick = { tipo = "entrada" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (tipo == "entrada") Color(0xFF03DAC6) else Color(0xFF1E1E1E)),
                        modifier = Modifier.weight(1f)
                    ) { Text("Entrada") }

                    Spacer(Modifier.width(8.dp))

                    Button(
                        onClick = { tipo = "saida" },
                        colors = ButtonDefaults.buttonColors(containerColor = if (tipo == "saida") Color(0xFFFF5252) else Color(0xFF1E1E1E)),
                        modifier = Modifier.weight(1f)
                    ) { Text("Saída") }
                }
            }

            // Filtro de categoria
            item {
                CategoriaDropdown(
                    selected = filtroCategoria,
                    options = listOf("Todos") + categorias,
                    onSelected = { filtroCategoria = it }
                )
            }

            // Lista agrupada de lançamentos
            val grouped = financasFiltradas.groupBy { sdfMes.format(Date(it.timestamp)) }
            grouped.forEach { (mes, lista) ->
                item {
                    Text(
                        text = mes.replaceFirstChar { it.uppercase() },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                items(lista) { f ->
                    FinanceItem(f, onDelete = { vm.removeFinance(f) }, vm = vm)
                }
            }
        }
    }

    // 🔹 Dialog para escolher o mês do relatório
    if (showMonthDialog) {
        AlertDialog(
            onDismissRequest = { showMonthDialog = false },
            title = { Text("Escolher mês para exportar") },
            text = {
                Column {
                    mesesDisponiveis.forEach { mes ->
                        Text(
                            text = mes.replaceFirstChar { it.uppercase() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showMonthDialog = false
                                    exportarPdf(context, mes, financas)
                                }
                                .padding(8.dp),
                            color = Color.White
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }

    // 🔹 Gerenciar categorias
    if (showCategoryDialog) {
        CategoryManagerDialog(
            categorias = categorias,
            onUpdate = { categorias = it.toMutableList() },
            onDismiss = { showCategoryDialog = false }
        )
    }
}

// 🔹 Aqui entra o FinanceItem completo
@Composable
fun FinanceItem(finance: FinanceEntity, onDelete: () -> Unit, vm: FinanceViewModel = viewModel()) {
    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
    val currency = NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(finance.valor)

    var showEditDialog by remember { mutableStateOf(false) }
    var descricaoEdit by remember { mutableStateOf(finance.descricao) }
    var valorEdit by remember { mutableStateOf(finance.valor.toString()) }
    var tipoEdit by remember { mutableStateOf(finance.tipo) }
    var categoriaEdit by remember { mutableStateOf(finance.categoria) }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Editar lançamento") },
            text = {
                Column {
                    OutlinedTextField(
                        value = descricaoEdit,
                        onValueChange = { descricaoEdit = it },
                        label = { Text("Descrição") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = textFieldColors()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = valorEdit,
                        onValueChange = { valorEdit = it },
                        label = { Text("Valor") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = textFieldColors()
                    )
                    Spacer(Modifier.height(8.dp))
                    CategoriaDropdown(
                        selected = categoriaEdit,
                        options = listOf("Salário", "Alimentação", "Transporte", "Lazer", "Contas Fixas", "Outros"),
                        onSelected = { categoriaEdit = it }
                    )
                    Spacer(Modifier.height(8.dp))
                    Row {
                        Button(
                            onClick = { tipoEdit = "entrada" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (tipoEdit == "entrada") Color(0xFF03DAC6) else Color(0xFF1E1E1E)
                            ),
                            modifier = Modifier.weight(1f)
                        ) { Text("Entrada") }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { tipoEdit = "saida" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (tipoEdit == "saida") Color(0xFFFF5252) else Color(0xFF1E1E1E)
                            ),
                            modifier = Modifier.weight(1f)
                        ) { Text("Saída") }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.updateFinance(
                        finance.copy(
                            descricao = descricaoEdit,
                            valor = valorEdit.toDoubleOrNull() ?: finance.valor,
                            tipo = tipoEdit,
                            categoria = categoriaEdit
                        )
                    )
                    showEditDialog = false
                }) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { showEditDialog = true }, // 👈 abre edição ao clicar
        colors = CardDefaults.cardColors(
            containerColor = if (finance.tipo == "entrada") Color(0xFF1B5E20) else Color(0xFFB71C1C)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(finance.descricao, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                Text(currency, color = Color.White)
                Text("Categoria: ${finance.categoria}", color = Color.Cyan, style = MaterialTheme.typography.bodySmall)
                Text(sdf.format(Date(finance.timestamp)), color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = { onDelete() }) {
                Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = Color.White)
            }
        }
    }
}

// 🔹 exportar PDF
private fun exportarPdf(context: android.content.Context, mes: String, financas: List<FinanceEntity>) {
    val sdfMes = SimpleDateFormat("MMMM yyyy", Locale("pt", "BR"))
    val listaSelecionada = financas.filter { sdfMes.format(Date(it.timestamp)) == mes }

    val file = FinanceReport.exportToPdf(context, mes, listaSelecionada)

    if (file != null) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Compartilhar relatório PDF"))
    } else {
        Toast.makeText(context, "Nenhum lançamento encontrado em $mes", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun CategoriaDropdown(selected: String, options: List<String>, onSelected: (String) -> Unit, onManage: (() -> Unit)? = null) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text("Categoria") },
            modifier = Modifier.fillMaxWidth(),
            colors = textFieldColors(),
            trailingIcon = {
                Row {
                    if (onManage != null) {
                        IconButton(onClick = { onManage() }) {
                            Icon(Icons.Default.Add, contentDescription = "Gerenciar categorias", tint = Color.White)
                        }
                    }
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Expandir", tint = Color.White)
                    }
                }
            }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun CategoryManagerDialog(categorias: List<String>, onUpdate: (List<String>) -> Unit, onDismiss: () -> Unit) {
    var novaCategoria by remember { mutableStateOf("") }
    var editando by remember { mutableStateOf<String?>(null) }
    var textoEdicao by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text("Gerenciar Categorias") },
        text = {
            Column {
                categorias.forEach { cat ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (editando == cat) {
                            OutlinedTextField(
                                value = textoEdicao,
                                onValueChange = { textoEdicao = it },
                                modifier = Modifier.weight(1f),
                                colors = textFieldColors()
                            )
                            TextButton(onClick = {
                                onUpdate(categorias.map { if (it == cat) textoEdicao else it })
                                editando = null
                            }) { Text("Salvar") }
                        } else {
                            Text(cat, color = Color.White)
                            Row {
                                TextButton(onClick = {
                                    editando = cat
                                    textoEdicao = cat
                                }) { Text("Editar") }
                                TextButton(onClick = {
                                    onUpdate(categorias.filter { it != cat })
                                }) { Text("Excluir", color = Color.Red) }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = novaCategoria,
                    onValueChange = { novaCategoria = it },
                    label = { Text("Nova categoria") },
                    colors = textFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (novaCategoria.isNotBlank() && !categorias.contains(novaCategoria)) {
                    onUpdate(categorias + novaCategoria)
                    novaCategoria = ""
                }
            }) { Text("Adicionar") }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) { Text("Fechar") }
        }
    )
}

@Composable
fun SummaryItem(label: String, value: Double, color: Color) {
    val currency = NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(value)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color.Gray)
        Text(currency, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun textFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color(0xFF1E1E1E),
    unfocusedContainerColor = Color(0xFF1E1E1E),
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White
)
