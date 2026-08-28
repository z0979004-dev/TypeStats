package com.typestats.app

import kotlin.math.sqrt

/**
 * Одна пауза между нажатиями, попадает в таблицу "Пауза / Длительность / Количество"
 */
data class PauseEntry(
    val durationMs: Long,
    val startIndex: Int
)

data class GroupedPause(
    val durationMs: Long,
    val count: Int
)

/**
 * Итоговый набор посчитанных метрик — соответствует списку "Параметр / Значение" из оригинала.
 */
data class TypingStats(
    val symbols: Int = 0,
    val totalTimeMs: Long = 0,
    val minPauseMs: Long = 0,
    val maxPauseMs: Long = 0,
    val avgPauseMs: Double = 0.0,
    val avgHoldMs: Double = 0.0,
    val speedSpm: Double = 0.0,      // символов в минуту
    val speedWpm: Double = 0.0,      // слов в минуту (условно 5 символов = слово)
    val speedNetto: Double = 0.0,    // скорость без учёта пауз-разрывов
    val speedBrutto: Double = 0.0,   // скорость по общему времени включая паузы
    val speedBruttoPlus: Double = 0.0,
    val speedBruttoX: Double = 0.0,
    val correctionLoss: Double = 0.0, // % потерь времени/символов от исправлений
    val arrhythmia: Double = 0.0,     // коэффициент вариации интервалов (неравномерность)
    val corrections: Int = 0,
    val pauses: List<GroupedPause> = emptyList(),
    val timeline: List<KeyEvent> = emptyList()
)

object StatsEngine {

    // Пауза короче этого порога не считается "разрывом", входит в непрерывный набор текста
    private const val BREAK_PAUSE_MS = 2000L

    fun compute(events: List<KeyEvent>): TypingStats {
        if (events.isEmpty()) return TypingStats()

        val sorted = events.sortedBy { it.timestampMs }
        val symbols = sorted.count { !it.isBackspace }
        val corrections = sorted.count { it.isBackspace }

        val totalTimeMs = sorted.last().timestampMs - sorted.first().timestampMs

        // Интервалы между последовательными нажатиями
        val intervals = mutableListOf<Long>()
        for (i in 1 until sorted.size) {
            intervals.add(sorted[i].timestampMs - sorted[i - 1].timestampMs)
        }

        val minPause = intervals.minOrNull() ?: 0
        val maxPause = intervals.maxOrNull() ?: 0
        val avgPause = if (intervals.isNotEmpty()) intervals.average() else 0.0

        val holds = sorted.mapNotNull { if (it.holdMs >= 0) it.holdMs else null }
        val avgHold = if (holds.isNotEmpty()) holds.average() else 0.0

        val totalSeconds = totalTimeMs / 1000.0
        val totalMinutes = totalSeconds / 60.0

        val speedSpm = if (totalMinutes > 0) symbols / totalMinutes else 0.0
        val speedWpm = speedSpm / 5.0

        // Нетто — время печати без учёта длинных пауз (разрывов > BREAK_PAUSE_MS)
        val activeIntervals = intervals.filter { it <= BREAK_PAUSE_MS }
        val activeTimeMs = activeIntervals.sum()
        val activeMinutes = activeTimeMs / 60000.0
        val speedNetto = if (activeMinutes > 0) symbols / activeMinutes else 0.0

        // Брутто — по полному времени включая все паузы
        val speedBrutto = speedSpm
        // Брутто+ учитывает исправления как дополнительную "работу"
        val speedBruttoPlus = if (totalMinutes > 0) (symbols + corrections) / totalMinutes else 0.0
        // БруттоX — экспериментальная метрика: чистая скорость минус штраф за исправления
        val speedBruttoX = if (totalMinutes > 0) (symbols - corrections * 0.5) / totalMinutes else 0.0

        // Потери от исправлений: доля нажатий, потраченных на backspace
        val correctionLoss = if (sorted.isNotEmpty()) {
            (corrections.toDouble() / sorted.size) * 100.0
        } else 0.0

        // Аритмия — коэффициент вариации интервалов (std/mean), в процентах
        val arrhythmia = if (intervals.size > 1 && avgPause > 0) {
            val variance = intervals.map { (it - avgPause) * (it - avgPause) }.average()
            val std = sqrt(variance)
            (std / avgPause) * 100.0
        } else 0.0

        // Группировка пауз для таблицы: округляем до ближайших 50мс и считаем количество повторов
        val grouped = intervals
            .groupBy { (it / 50) * 50 }
            .map { (bucket, list) -> GroupedPause(bucket, list.size) }
            .sortedBy { it.durationMs }

        return TypingStats(
            symbols = symbols,
            totalTimeMs = totalTimeMs,
            minPauseMs = minPause,
            maxPauseMs = maxPause,
            avgPauseMs = avgPause,
            avgHoldMs = avgHold,
            speedSpm = speedSpm,
            speedWpm = speedWpm,
            speedNetto = speedNetto,
            speedBrutto = speedBrutto,
            speedBruttoPlus = speedBruttoPlus,
            speedBruttoX = speedBruttoX,
            correctionLoss = correctionLoss,
            arrhythmia = arrhythmia,
            corrections = corrections,
            pauses = grouped,
            timeline = sorted
        )
    }
}
