package com.radium.calista.ui.notas

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.radium.calista.data.NotaEntity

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
            .padding(vertical = 6.dp),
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
            Column {
                Text(nota.titulo, color = Color.White)
                nota.conteudo?.let {
                    Text(it, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }

                // Mostrar arquivos anexados com nomes (limitado a 2)
                if (nota.midias.isNotEmpty()) {
                    val nomesArquivos = nota.midias.map { midia ->
                        midia.nome?.takeIf { it.isNotBlank() }
                            ?: Uri.parse(midia.uri).lastPathSegment.orEmpty()
                    }

                    val exibicao = if (nomesArquivos.size > 2) {
                        "${nomesArquivos.take(2).joinToString(", ")} +${nomesArquivos.size - 2}"
                    } else {
                        nomesArquivos.joinToString(", ")
                    }

                    Text(
                        "📎 ${nota.midias.size} arquivos: $exibicao",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Botão de 3 pontinhos no canto superior
            Row(
                modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd)
            ) {
                IconButton(onClick = onDetalhes) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "Detalhes",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
