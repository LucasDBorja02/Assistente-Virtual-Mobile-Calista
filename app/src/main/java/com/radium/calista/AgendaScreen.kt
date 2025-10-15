package com.radium.calista

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.radium.calista.data.EventoEntity
import com.radium.calista.viewmodel.AgendaViewModel
import io.github.boguszpawlowski.composecalendar.SelectableCalendar
import io.github.boguszpawlowski.composecalendar.rememberSelectableCalendarState
import org.threeten.bp.LocalDate
import org.threeten.bp.LocalTime
import org.threeten.bp.format.DateTimeFormatter
import java.util.*
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward

enum class Urgencia { NORMAL, URGENTE, MUITO_URGENTE }

@Composable
fun AgendaCalendar(
    eventos: List<EventoEntity>,
    onDateClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val state = rememberSelectableCalendarState()

    Column(modifier = modifier) {
        // Cabeçalho customizado
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                state.monthState.currentMonth = state.monthState.currentMonth.minusMonths(1)
            }) {
                Icon(
                    Icons.Filled.ArrowBack,
                    contentDescription = "Mês anterior",
                    tint = Color.White
                )
            }
            Text(
                text = "${state.monthState.currentMonth.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${state.monthState.currentMonth.year}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            IconButton(onClick = {
                state.monthState.currentMonth = state.monthState.currentMonth.plusMonths(1)
            }) {
                Icon(
                    Icons.Filled.ArrowForward,
                    contentDescription = "Próximo mês",
                    tint = Color.White
                )
            }
        }

        // Dias da semana
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf("Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb").forEach {
                Text(it, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
            }
        }

        // Calendário
        SelectableCalendar(
            calendarState = state,
            monthHeader = {}, // remove cabeçalho padrão
            daysOfWeekHeader = {},
            dayContent = { dayState ->
                val dataJava = dayState.date
                val data = LocalDate.of(dataJava.year, dataJava.monthValue, dataJava.dayOfMonth)
                val evento = eventos.find { it.data == data }

                val cor = when (evento?.urgencia) {
                    "NORMAL" -> Color(0xFF8A2BE2)
                    "URGENTE" -> Color(0xFFFFC107)
                    "MUITO_URGENTE" -> Color(0xFFE53935)
                    else -> Color.Transparent
                }

                val hoje = LocalDate.now()
                val textColor = if (data == hoje) Color.Cyan else Color.White // dia atual em azul

                Column(
                    modifier = Modifier
                        .size(42.dp)
                        .clickable { onDateClick(data) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = data.dayOfMonth.toString(),
                        color = textColor
                    )
                    if (evento != null) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(cor, CircleShape)
                        )
                    }
                }
            }
        )
    } // ✅ fecha Column do calendário
}

@Composable
fun AgendaScreen(vm: AgendaViewModel = viewModel()) {
    val eventos by vm.eventos.observeAsState(emptyList())
    var showDialog by remember { mutableStateOf(false) }
    var dataSelecionada by remember { mutableStateOf<LocalDate?>(null) }
    var eventoSelecionado by remember { mutableStateOf<EventoEntity?>(null) }
    var editandoEvento by remember { mutableStateOf<EventoEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = Color(0xFF8A2BE2),
                contentColor = Color.White
            ) {
                Text("+", style = MaterialTheme.typography.titleLarge)
            }
        },
        containerColor = Color(0xFF0D0D0D)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFF0D0D0D))
                .padding(16.dp)
        ) {
            Text(
                "Agenda",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )

            AgendaCalendar(
                eventos = eventos,
                onDateClick = { dataSelecionada = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            val eventosFiltrados = if (dataSelecionada != null) {
                eventos.filter { it.data == dataSelecionada }
            } else eventos

            if (eventosFiltrados.isEmpty()) {
                Text(
                    "Nenhum evento para este dia",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            } else {
                LazyColumn {
                    items(eventosFiltrados) { evento ->
                        val corGradiente = when (evento.urgencia) {
                            "NORMAL" -> listOf(Color(0xFF1E1E1E), Color(0xFF2E2E2E))
                            "URGENTE" -> listOf(Color(0xFFFFC107), Color(0xFFFFA000))
                            "MUITO_URGENTE" -> listOf(Color(0xFFE53935), Color(0xFFB71C1C))
                            else -> listOf(Color(0xFF1E1E1E), Color(0xFF2E2E2E))
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        Brush.horizontalGradient(corGradiente),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column {
                                        Text(
                                            evento.titulo,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White
                                        )
                                        if (!evento.descricao.isNullOrBlank()) {
                                            Text(
                                                evento.descricao!!,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.LightGray
                                            )
                                        }
                                        val dataHoraTexto = if (evento.hora != null) {
                                            "⏰ ${evento.data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))} ${evento.hora}"
                                        } else {
                                            "📅 ${evento.data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}"
                                        }
                                        Text(
                                            dataHoraTexto,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }
                                    IconButton(onClick = { eventoSelecionado = evento }) {
                                        Icon(
                                            Icons.Default.MoreVert,
                                            contentDescription = "Opções",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        NovoEventoDialog(
            onDismiss = { showDialog = false },
            onSave = { titulo, descricao, data, hora, urgencia ->
                vm.addEvento(
                    EventoEntity(
                        titulo = titulo,
                        descricao = descricao,
                        data = data,
                        hora = hora,
                        urgencia = urgencia?.name
                    )
                )
                showDialog = false
            }
        )
    }

    if (editandoEvento != null) {
        NovoEventoDialog(
            evento = editandoEvento,
            onDismiss = { editandoEvento = null },
            onSave = { titulo, descricao, data, hora, urgencia ->
                vm.updateEvento(
                    editandoEvento!!.copy(
                        titulo = titulo,
                        descricao = descricao,
                        data = data,
                        hora = hora,
                        urgencia = urgencia?.name
                    )
                )
                editandoEvento = null
            }
        )
    }

    if (eventoSelecionado != null) {
        AlertDialog(
            onDismissRequest = { eventoSelecionado = null },
            confirmButton = {},
            title = {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Informações do Evento", color = Color.White)
                    IconButton(onClick = { eventoSelecionado = null }) {
                        Icon(Icons.Default.Close, contentDescription = "Fechar", tint = Color.White)
                    }
                }
            },
            text = {
                Column {
                    Text("Título: ${eventoSelecionado!!.titulo}", color = Color.White)
                    if (!eventoSelecionado!!.descricao.isNullOrBlank()) {
                        Text("Descrição: ${eventoSelecionado!!.descricao}", color = Color.LightGray)
                    }
                    Text("Data: ${eventoSelecionado!!.data.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))}", color = Color.White)
                    eventoSelecionado!!.hora?.let {
                        Text("Hora: $it", color = Color.White)
                    }
                    Text("Urgência: ${eventoSelecionado!!.urgencia ?: "NORMAL"}", color = Color.White)

                    Spacer(Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                editandoEvento = eventoSelecionado
                                eventoSelecionado = null
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8A2BE2))
                        ) {
                            Text("Editar", color = Color.White)
                        }
                        OutlinedButton(
                            onClick = {
                                vm.deleteEvento(eventoSelecionado!!)
                                eventoSelecionado = null
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFE53935)
                            )
                        ) {
                            Text("Excluir")
                        }
                    }
                }
            },
            containerColor = Color(0xFF1E1E1E)
        )
    }
}

@Composable
fun NovoEventoDialog(
    onDismiss: () -> Unit,
    onSave: (String, String?, LocalDate, LocalTime?, Urgencia?) -> Unit,
    evento: EventoEntity? = null
) {
    val context = LocalContext.current
    var titulo by remember { mutableStateOf(evento?.titulo ?: "") }
    var descricao by remember { mutableStateOf(evento?.descricao ?: "") }
    var data by remember { mutableStateOf(evento?.data) }
    var hora by remember { mutableStateOf(evento?.hora) }
    var urgencia by remember { mutableStateOf(evento?.urgencia?.let { Urgencia.valueOf(it) }) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    if (titulo.isNotBlank() && data != null) {
                        onSave(titulo, descricao, data!!, hora, urgencia)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8A2BE2))
            ) { Text("Salvar", color = Color.White) }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancelar", color = Color.White) }
        },
        title = { Text(if (evento == null) "Novo Evento" else "Editar Evento", color = Color.White) },
        text = {
            Column {
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = { Text("Título") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color(0xFF8A2BE2),
                        unfocusedIndicatorColor = Color.Gray,
                        cursorColor = Color(0xFF8A2BE2),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                OutlinedTextField(
                    value = descricao,
                    onValueChange = { descricao = it },
                    label = { Text("Descrição (opcional)") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color(0xFF8A2BE2),
                        unfocusedIndicatorColor = Color.Gray,
                        cursorColor = Color(0xFF8A2BE2),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    val hoje = Calendar.getInstance()
                    DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            data = LocalDate.of(year, month + 1, dayOfMonth)
                        },
                        data?.year ?: hoje.get(Calendar.YEAR),
                        data?.monthValue?.minus(1) ?: hoje.get(Calendar.MONTH),
                        data?.dayOfMonth ?: hoje.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }) {
                    Text(data?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) ?: "Selecionar Data")
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    val agora = Calendar.getInstance()
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            hora = LocalTime.of(hour, minute)
                        },
                        hora?.hour ?: agora.get(Calendar.HOUR_OF_DAY),
                        hora?.minute ?: agora.get(Calendar.MINUTE),
                        true
                    ).show()
                }) {
                    Text(hora?.toString() ?: "Selecionar Hora (opcional)")
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Nível de urgência:", color = Color.White)
                Row {
                    FilterChip(
                        selected = urgencia == Urgencia.NORMAL,
                        onClick = { urgencia = Urgencia.NORMAL },
                        label = { Text("Normal") }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = urgencia == Urgencia.URGENTE,
                        onClick = { urgencia = Urgencia.URGENTE },
                        label = { Text("Urgente") }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = urgencia == Urgencia.MUITO_URGENTE,
                        onClick = { urgencia = Urgencia.MUITO_URGENTE },
                        label = { Text("Muito urgente") }
                    )
                }
            }
        },
        containerColor = Color(0xFF1E1E1E)
    )
}
