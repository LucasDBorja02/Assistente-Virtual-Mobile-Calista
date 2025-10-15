package com.radium.calista.ui

import android.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.utils.ColorTemplate
import com.radium.calista.data.InvestmentEntity

@Composable
fun InvestmentCharts(investimentos: List<InvestmentEntity>) {
    val barEntries = investimentos.mapIndexed { index, inv ->
        BarEntry(
            index.toFloat(),
            floatArrayOf(
                inv.valor.toFloat(),
                (inv.lucroPrevisto ?: 0.0).toFloat()
            )
        )
    }

    if (barEntries.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                "Nenhum dado disponível para gerar gráficos",
                color = androidx.compose.ui.graphics.Color.Gray
            )
        }
        return
    }

    Column(Modifier.fillMaxWidth().padding(8.dp)) {
        // BAR CHART
        AndroidView(
            modifier = Modifier.fillMaxWidth().height(250.dp),
            factory = { context -> BarChart(context) },
            update = { chart ->
                val dataSet = BarDataSet(barEntries, "Valor vs Lucro").apply {
                    stackLabels = arrayOf("Valor", "Lucro Previsto")
                    colors = listOf(
                        ColorTemplate.COLORFUL_COLORS[0],
                        ColorTemplate.COLORFUL_COLORS[1]
                    )
                }
                chart.data = BarData(dataSet)
                chart.description.isEnabled = false
                chart.legend.isEnabled = true
                if (chart.data != null && chart.data.entryCount > 0) {
                    chart.invalidate()
                }
            }
        )
    }
}
