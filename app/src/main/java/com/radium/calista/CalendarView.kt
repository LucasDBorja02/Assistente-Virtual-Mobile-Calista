package com.radium.calista

import android.graphics.Color
import android.widget.CalendarView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.radium.calista.data.EventoEntity
import org.threeten.bp.LocalDate

@Composable
fun CalendarView(
    eventos: List<EventoEntity>,
    onDateClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { context ->
            CalendarView(context).apply {
                // Clique em uma data
                setOnDateChangeListener { _, year, month, dayOfMonth ->
                    val data = LocalDate.of(year, month + 1, dayOfMonth)
                    onDateClick(data)
                }
            }
        },
        modifier = modifier,
        update = { calendarView ->
            // ⚠️ Limitação: CalendarView padrão do Android não tem suporte nativo
            // para pintar dias diferentes. É preciso customizar via decorators
            // (com libs como MaterialCalendarView).
            //
            // 👉 Como alternativa rápida, você pode mudar o `setDate` para o
            // próximo evento, mas não dá para colorir cada dia individual aqui.
        }
    )
}
