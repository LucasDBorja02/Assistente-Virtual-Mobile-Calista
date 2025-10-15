package com.radium.calista

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.radium.calista.data.NotaEntity
import com.radium.calista.viewmodel.NotasViewModel
import androidx.compose.runtime.livedata.observeAsState
import com.radium.calista.ui.notas.NotaDetalhesDialog
import androidx.compose.foundation.Image
import coil.compose.rememberAsyncImagePainter


@Composable
fun NotepadScreen(vm: NotasViewModel = viewModel()) {
    val notas by vm.notas.observeAsState(emptyList())
    var showDialog by remember { mutableStateOf(false) }
    var notaSelecionada by remember { mutableStateOf<NotaEntity?>(null) }
    var showDetalhes by remember { mutableStateOf<NotaEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    notaSelecionada = null
                    showDialog = true
                },
                containerColor = Color(0xFF8A2BE2),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nova Nota")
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
            Text("Bloco de Notas", style = MaterialTheme.typography.titleMedium, color = Color.White)

            Spacer(Modifier.height(12.dp))

            if (notas.isEmpty()) {
                Text("Nenhuma nota criada", color = Color.Gray)
            } else {
                LazyColumn {
                    items(notas) { nota ->
                        NotaCard(
                            nota,
                            onDelete = { vm.deleteNota(nota) },
                            onDetalhes = { showDetalhes = nota },
                            onEdit = {
                                notaSelecionada = nota
                                showDialog = true
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDialog) {
        NovaNotaDialog(
            notaInicial = notaSelecionada,
            onDismiss = {
                showDialog = false
                notaSelecionada = null
            },
            onSave = { nota ->
                if (notaSelecionada == null) {
                    vm.addNota(nota)
                } else {
                    vm.updateNota(nota.copy(id = notaSelecionada!!.id))
                }
                showDialog = false
                notaSelecionada = null
            }
        )
    }

    showDetalhes?.let { nota ->
        NotaDetalhesDialog(
            nota = nota,
            onClose = { showDetalhes = null },
            onDelete = {
                vm.deleteNota(nota)
                showDetalhes = null
            },
            onEdit = {
                showDetalhes = null
                notaSelecionada = nota
                showDialog = true
            }
        )
    }
}

@Composable
fun NotaCard(
    nota: NotaEntity,
    onDelete: () -> Unit,
    onDetalhes: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .heightIn(min = 100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF1E1E1E), Color(0xFF2E2E2E))),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Título
                Text(
                    nota.titulo,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Conteúdo
                nota.conteudo?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        it,
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 👉 Mostrar miniatura do desenho
                nota.desenho?.let { path ->
                    Spacer(Modifier.height(8.dp))
                    Image(
                        painter = rememberAsyncImagePainter(model = Uri.parse(path)),
                        contentDescription = "Miniatura do desenho",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .padding(2.dp)
                    )
                }

                // Anexos
                if (nota.midias.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "📎 ${nota.midias.size} arquivo(s)",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Botão de opções
            var expanded by remember { mutableStateOf(false) }
            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Opções", tint = Color.White)
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(text = { Text("Detalhes") }, onClick = {
                        expanded = false; onDetalhes()
                    })
                    DropdownMenuItem(text = { Text("Editar") }, onClick = {
                        expanded = false; onEdit()
                    })
                    DropdownMenuItem(text = { Text("Excluir", color = Color.Red) }, onClick = {
                        expanded = false; onDelete()
                    })
                }
            }
        }
    }
}
