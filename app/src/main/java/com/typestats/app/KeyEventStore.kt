package com.typestats.app

/**
 * Одно зафиксированное нажатие клавиши.
 * timestampMs — время нажатия (System.currentTimeMillis)
 * holdMs — сколько мс была зажата клавиша (down -> up), -1 если неизвестно
 * char — введённый символ (для отображаемых клавиш), null для служебных (backspace и т.п.)
 * isBackspace — было ли это исправление (удаление символа)
 */
data class KeyEvent(
    val timestampMs: Long,
    val holdMs: Long,
    val char: Char?,
    val isBackspace: Boolean
)

/**
 * Глобальное хранилище событий за текущую сессию (в памяти, сбрасывается при перезапуске процесса).
 * IME-сервис пишет сюда, Activity читает и строит статистику.
 */
object KeyEventStore {

    private val events = mutableListOf<KeyEvent>()
    private val listeners = mutableListOf<() -> Unit>()

    @Synchronized
    fun addEvent(event: KeyEvent) {
        events.add(event)
        notifyListeners()
    }

    @Synchronized
    fun getEvents(): List<KeyEvent> = events.toList()

    @Synchronized
    fun clear() {
        events.clear()
        notifyListeners()
    }

    fun addListener(l: () -> Unit) {
        listeners.add(l)
    }

    fun removeListener(l: () -> Unit) {
        listeners.remove(l)
    }

    private fun notifyListeners() {
        // Копия на случай изменения списка слушателей во время обхода
        listeners.toList().forEach { it.invoke() }
    }
}
