package com.hastakalashop.ui.components

import android.graphics.Color
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

@Composable
fun ArtisanPerformanceBarChart(dataMap: Map<String, Double>, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            BarChart(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                description.isEnabled = false
                legend.isEnabled = false
                setDrawGridBackground(false)
                
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.setDrawGridLines(false)
                xAxis.granularity = 1f
                
                axisLeft.axisMinimum = 0f
                axisRight.isEnabled = false
            }
        },
        update = { chart ->
            val entries = dataMap.entries.mapIndexed { index, entry ->
                BarEntry(index.toFloat(), entry.value.toFloat())
            }
            
            val labels = dataMap.keys.toList()
            chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            
            val dataSet = BarDataSet(entries, "Performance").apply {
                color = Color.parseColor("#4CAF50") // Material Green
                valueTextSize = 10f
            }
            
            chart.data = BarData(dataSet)
            chart.invalidate()
        }
    )
}

@Composable
fun ProductSalesBarChart(dataMap: Map<String, Int>, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            BarChart(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                description.isEnabled = false
                legend.isEnabled = false
                setDrawGridBackground(false)
                
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.setDrawGridLines(false)
                xAxis.granularity = 1f
                
                axisLeft.axisMinimum = 0f
                axisRight.isEnabled = false
            }
        },
        update = { chart ->
            val entries = dataMap.entries.mapIndexed { index, entry ->
                BarEntry(index.toFloat(), entry.value.toFloat())
            }
            
            val labels = dataMap.keys.toList()
            chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            
            val dataSet = BarDataSet(entries, "Sales").apply {
                color = Color.parseColor("#FF9800") // Material Orange
                valueTextSize = 10f
            }
            
            chart.data = BarData(dataSet)
            chart.invalidate()
        }
    )
}

@Composable
fun DailySalesLineChart(dataMap: Map<String, Double>, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            LineChart(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                description.isEnabled = false
                legend.isEnabled = false
                setDrawGridBackground(false)
                
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.setDrawGridLines(false)
                xAxis.granularity = 1f
                
                axisLeft.axisMinimum = 0f
                axisRight.isEnabled = false
            }
        },
        update = { chart ->
            val entries = dataMap.entries.mapIndexed { index, entry ->
                Entry(index.toFloat(), entry.value.toFloat())
            }
            
            val labels = dataMap.keys.toList()
            chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            
            val dataSet = LineDataSet(entries, "Income").apply {
                color = Color.parseColor("#2196F3") // Material Blue
                setCircleColor(Color.parseColor("#2196F3"))
                valueTextSize = 10f
                lineWidth = 2f
                circleRadius = 4f
                mode = LineDataSet.Mode.CUBIC_BEZIER
            }
            
            chart.data = LineData(dataSet)
            chart.invalidate()
        }
    )
}
