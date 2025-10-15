package com.radium.calista

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.radium.calista.data.NotaEntity
import com.radium.calista.data.MidiaEntity

@Composable
fun NovaNotaDialog(
    notaInicial: NotaEntity? = null,
    onDismiss: () -> Unit,
    onSave: (NotaEntity) -> Unit
) {
    var titulo by remember { mutableStateOf(notaInicial?.titulo ?: "") }
    var conteudo by remember { mutableStateOf(notaInicial?.conteudo ?: "") }
    var midias by remember { mutableStateOf(notaInicial?.midias ?: emptyList()) }
    var desenhoPath by remember { mutableStateOf(notaInicial?.desenho) }
    var showDraw by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        midias = midias + uris.map { MidiaEntity(it.toString(), null) }
    }

    if (showDraw) {
        QuadroDeDesenho(
            onSave = {
                desenhoPath = it
                showDraw = false
            },
            onCancel = { showDraw = false }
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                Button(
                    onClick = {
                        onSave(
                            NotaEntity(
                                id = notaInicial?.id ?: 0,
                                titulo = titulo,
                                conteudo = conteudo,
                                midias = midias,
                                desenho = desenhoPath
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8A2BE2))
                ) {
                    Text(if (notaInicial == null) "Salvar" else "Atualizar", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismiss) {
                    Text("Cancelar", color = Color.White)
                }
            },
            title = {
                Text(
                    if (notaInicial == null) "Nova Nota" else "Editar Nota",
                    color = Color.White
                )
            },
            text = {
                LazyColumn( // 👈 usa apenas LazyColumn
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 200.dp, max = 500.dp) // altura limitada p/ scroll
                ) {
                    item {
                        OutlinedTextField(
                            value = titulo,
                            onValueChange = { titulo = it },
                            label = { Text("Título") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))

                        OutlinedTextField(
                            value = conteudo,
                            onValueChange = { conteudo = it },
                            label = { Text("Texto") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 220.dp) // 🔹 aumentei o mínimo de 120 → 220
                        )



                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { launcher.launch(arrayOf("*/*")) }) {
                            Text("Adicionar Arquivos")
                        }
                    }

                    if (midias.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(12.dp))
                            Text("Arquivos adicionados:", color = Color.White)
                        }

                        items(midias) { midia ->
                            var nomeCustom by remember { mutableStateOf(midia.nome ?: "") }
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    "Arquivo: ${Uri.parse(midia.uri).lastPathSegment}",
                                    color = Color.Gray
                                )
                                OutlinedTextField(
                                    value = nomeCustom,
                                    onValueChange = {
                                        nomeCustom = it
                                        midias = midias.map {
                                            if (it.uri == midia.uri) it.copy(nome = nomeCustom) else it
                                        }
                                    },
                                    label = { Text("Nome (opcional)") },
                                    singleLine = true
                                )
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { showDraw = true }) {
                            Icon(Icons.Default.Draw, contentDescription = "Desenhar")
                            Spacer(Modifier.width(4.dp))
                            Text("Quadro de Desenho")
                        }
                        Spacer(Modifier.height(60.dp)) // espaço para não cobrir os botões
                    }
                }
            },
            containerColor = Color(0xFF1E1E1E)
        )
    }
}
