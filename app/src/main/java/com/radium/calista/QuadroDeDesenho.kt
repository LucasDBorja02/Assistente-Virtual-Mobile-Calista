package com.radium.calista

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable   // 👈 IMPORT NECESSÁRIO
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File

// Cada traço é uma camada independente
data class Stroke(val points: List<Offset>, val color: Color, val strokeWidth: Float)

@Composable
fun QuadroDeDesenho(
    onSave: (String) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var currentColor by remember { mutableStateOf(Color.Black) }
    var strokeWidth by remember { mutableStateOf(6f) }
    var isEraser by remember { mutableStateOf(false) }

    val strokes = remember { mutableStateListOf<Stroke>() } // Camadas ativas
    val undoneStrokes = remember { mutableStateListOf<Stroke>() } // Para refazer
    var currentPath by remember { mutableStateOf(mutableListOf<Offset>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D0D))
            .padding(8.dp)
    ) {
        // 🔹 Barra de ferramentas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { isEraser = false; currentColor = Color.Black }) {
                Icon(Icons.Default.Brush, contentDescription = "Caneta", tint = if (!isEraser) Color.White else Color.Gray)
            }
            IconButton(onClick = { isEraser = true }) {
                Icon(Icons.Default.Delete, contentDescription = "Borracha", tint = if (isEraser) Color.White else Color.Gray)
            }
            IconButton(onClick = { strokes.clear(); undoneStrokes.clear() }) {
                Icon(Icons.Default.Clear, contentDescription = "Limpar", tint = Color.Red)
            }

            // Desfazer
            IconButton(
                onClick = {
                    if (strokes.isNotEmpty()) {
                        val removed = strokes.removeAt(strokes.lastIndex) // ✅ CORRIGIDO
                        undoneStrokes.add(removed)
                    }
                },
                enabled = strokes.isNotEmpty()
            ) {
                Icon(Icons.Default.Undo, contentDescription = "Desfazer", tint = if (strokes.isNotEmpty()) Color.White else Color.Gray)
            }

            // Refazer
            IconButton(
                onClick = {
                    if (undoneStrokes.isNotEmpty()) {
                        val restored = undoneStrokes.removeAt(undoneStrokes.lastIndex) // ✅ CORRIGIDO
                        strokes.add(restored)
                    }
                },
                enabled = undoneStrokes.isNotEmpty()
            ) {
                Icon(Icons.Default.Redo, contentDescription = "Refazer", tint = if (undoneStrokes.isNotEmpty()) Color.White else Color.Gray)
            }

            // Ajuste de pincel
            IconButton(onClick = { if (strokeWidth > 2) strokeWidth -= 2 }) {
                Icon(Icons.Default.Remove, contentDescription = "Diminuir Pincel", tint = Color.White)
            }
            Text("${strokeWidth.toInt()}px", color = Color.White)
            IconButton(onClick = { if (strokeWidth < 30) strokeWidth += 2 }) {
                Icon(Icons.Default.Add, contentDescription = "Aumentar Pincel", tint = Color.White)
            }
        }

        Spacer(Modifier.height(8.dp))

        // 🔹 Paleta de cores
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf(Color.Black, Color.Red, Color.Green, Color.Blue, Color.Magenta, Color.Cyan).forEach { cor ->
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(cor, CircleShape)
                        .border(
                            width = if (currentColor == cor && !isEraser) 3.dp else 1.dp,
                            color = if (currentColor == cor && !isEraser) Color.White else Color.Gray,
                            shape = CircleShape
                        )
                        .clickable {
                            currentColor = cor
                            isEraser = false
                        }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // 🔹 Área de desenho
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.White)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset -> currentPath.add(offset) },
                        onDrag = { change, _ -> currentPath.add(change.position) },
                        onDragEnd = {
                            if (currentPath.isNotEmpty()) {
                                strokes.add(
                                    Stroke(
                                        points = currentPath.toList(),
                                        color = if (isEraser) Color.White else currentColor,
                                        strokeWidth = strokeWidth
                                    )
                                )
                                currentPath.clear()
                                undoneStrokes.clear() // Limpa refazer quando novo traço é criado
                            }
                        }
                    )
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                // Traços salvos (camadas)
                strokes.forEach { stroke ->
                    for (i in 1 until stroke.points.size) {
                        drawLine(
                            color = stroke.color,
                            start = stroke.points[i - 1],
                            end = stroke.points[i],
                            strokeWidth = stroke.strokeWidth
                        )
                    }
                }
                // Traço atual
                for (i in 1 until currentPath.size) {
                    drawLine(
                        color = if (isEraser) Color.White else currentColor,
                        start = currentPath[i - 1],
                        end = currentPath[i],
                        strokeWidth = strokeWidth
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // 🔹 Botões de ação
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(onClick = onCancel) {
                Text("Cancelar", color = Color.White)
            }
            Button(
                onClick = {
                    // Salvar como PNG
                    val bmp = Bitmap.createBitmap(800, 800, Bitmap.Config.ARGB_8888)
                    val canvas = android.graphics.Canvas(bmp)
                    strokes.forEach { stroke ->
                        val paint = android.graphics.Paint().apply {
                            color = stroke.color.toArgb()
                            strokeWidth = stroke.strokeWidth
                            style = android.graphics.Paint.Style.STROKE
                            isAntiAlias = true
                        }
                        for (i in 1 until stroke.points.size) {
                            canvas.drawLine(
                                stroke.points[i - 1].x,
                                stroke.points[i - 1].y,
                                stroke.points[i].x,
                                stroke.points[i].y,
                                paint
                            )
                        }
                    }
                    val file = File(
                        context.cacheDir,
                        "desenho_${System.currentTimeMillis()}.png"
                    )
                    file.outputStream().use { out ->
                        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    onSave(file.absolutePath)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8A2BE2))
            ) {
                Icon(Icons.Default.Save, contentDescription = "Salvar", tint = Color.White)
                Spacer(Modifier.width(4.dp))
                Text("Salvar", color = Color.White)
            }
        }
    }
}
