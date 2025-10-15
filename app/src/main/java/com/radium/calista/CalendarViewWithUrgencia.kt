package com.radium.calista

import android.widget.CalendarView
import android.graphics.Color
import android.graphics.PorterDuff
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.radium.calista.data.EventoEntity
import org.threeten.bp.LocalDate

@Composable
fun CalendarViewWithUrgencia(
    eventos: List<EventoEntity>,
    onDateClick: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { context ->
            CalendarView(context).apply {
                setBackgroundColor(android.graphics.Color.parseColor("#0D0D0D"))
                setDate(System.currentTimeMillis(), false, true)

                setOnDateChangeListener { _, year, month, dayOfMonth ->
                    val data = LocalDate.of(year, month + 1, dayOfMonth)
                    onDateClick(data)
                }
            }
        },
        modifier = modifier
    )
}
