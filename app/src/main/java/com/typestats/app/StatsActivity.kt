package com.typestats.app

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class StatsActivity : AppCompatActivity() {

    private lateinit var graphView: GraphView
    private lateinit var tableParams: TableLayout
    private lateinit var tablePauses: TableLayout

    private val listener: () -> Unit = { runOnUiThread { render() } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)

        graphView = findViewById(R.id.graphView)
        tableParams = findViewById(R.id.tableParams)
        tablePauses = findViewById(R.id.tablePauses)

        findViewById<Button>(R.id.btnRefresh).setOnClickListener { render() }
        findViewById<Button>(R.id.btnClear).setOnClickListener {
            KeyEventStore.clear()
            render()
        }

        render()
    }

    override fun onResume() {
        super.onResume()
        KeyEventStore.addListener(listener)
        render()
    }

    override fun onPause() {
        super.onPause()
        KeyEventStore.removeListener(listener)
    }

    private fun render() {
        val stats = StatsEngine.compute(KeyEventStore.getEvents())
        renderParams(stats)
        renderPauses(stats)
        renderGraph(stats)
    }

    private fun renderParams(stats: TypingStats) {
        tableParams.removeAllViews()
        val rows = listOf(
            "Символов" to stats.symbols.toString(),
            "Общее время" to formatDuration(stats.totalTimeMs),
            "min пауза" to "${stats.minPauseMs} мс",
            "max пауза" to "${stats.maxPauseMs} мс",
            "Средняя пауза" to fmt(stats.avgPauseMs) + " мс",
            "Среднее время удержания" to fmt(stats.avgHoldMs) + " мс",
            "Скорость spm" to fmt(stats.speedSpm),
            "Скорость wpm" to fmt(stats.speedWpm),
            "Скорость нетто" to fmt(stats.speedNetto),
            "Скорость брутто" to fmt(stats.speedBrutto),
            "Скорость брутто+" to fmt(stats.speedBruttoPlus),
            "Скорость бруттоX" to fmt(stats.speedBruttoX),
            "Потери от исправлений" to fmt(stats.correctionLoss) + " %",
            "Аритмия" to fmt(stats.arrhythmia) + " %",
            "Исправлений" to stats.corrections.toString()
        )
        for ((name, value) in rows) {
            tableParams.addView(makeRow(name, value))
        }
    }

    private fun renderPauses(stats: TypingStats) {
        tablePauses.removeAllViews()
        // Заголовок
        val header = TableRow(this)
        header.addView(makeCell("Пауза", bold = true))
        header.addView(makeCell("Длит.", bold = true))
        header.addView(makeCell("Кол-во", bold = true))
        tablePauses.addView(header)

        for (p in stats.pauses) {
            val row = TableRow(this)
            row.addView(makeCell("${p.durationMs} мс"))
            row.addView(makeCell("${p.durationMs} мс"))
            row.addView(makeCell(p.count.toString()))
            tablePauses.addView(row)
        }
    }

    private fun renderGraph(stats: TypingStats) {
        // Строим точки: скользящая скорость (симв/мин) по окну из нескольких последних событий
        val events = stats.timeline
        if (events.size < 2) {
            graphView.setData(emptyList())
            return
        }
        val windowSize = 5
        val points = mutableListOf<Float>()
        for (i in events.indices) {
            val start = maxOf(0, i - windowSize)
            val windowEvents = events.subList(start, i + 1)
            if (windowEvents.size < 2) {
                points.add(0f)
                continue
            }
            val dtMs = windowEvents.last().timestampMs - windowEvents.first().timestampMs
            val count = windowEvents.size
            val speed = if (dtMs > 0) (count / (dtMs / 60000.0)) else 0.0
            points.add(speed.toFloat())
        }
        graphView.setData(points)
    }

    private fun makeRow(name: String, value: String): TableRow {
        val row = TableRow(this)
        row.addView(makeCell(name))
        row.addView(makeCell(value))
        return row
    }

    private fun makeCell(text: String, bold: Boolean = false): TextView {
        val tv = TextView(this)
        tv.text = text
        tv.setPadding(dp(8), dp(6), dp(8), dp(6))
        tv.textSize = 13f
        tv.setTextColor(Color.BLACK)
        if (bold) tv.setTypeface(tv.typeface, android.graphics.Typeface.BOLD)
        tv.layoutParams = TableRow.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return tv
    }

    private fun fmt(value: Double): String = String.format(Locale.US, "%.1f", value)

    private fun formatDuration(ms: Long): String {
        val totalSec = ms / 1000
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    private fun dp(value: Int): Int {
        val density = resources.displayMetrics.density
        return (value * density).toInt()
    }
}
