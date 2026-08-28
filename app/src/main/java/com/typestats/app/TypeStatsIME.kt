package com.typestats.app

import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent as AndroidKeyEvent
import android.view.View

/**
 * Сервис клавиатуры. Рисует KeyboardView, ловит нажатия символов,
 * отправляет их в редактируемое поле (через InputConnection) и одновременно
 * логирует таймстампы в KeyEventStore для последующего расчёта статистики.
 */
class TypeStatsIME : InputMethodService() {

    private var lastEventTime: Long = 0L
    private var shiftOn = false

    override fun onCreateInputView(): View {
        return KeyboardView(
            context = this,
            onChar = { ch -> handleChar(ch) },
            onBackspace = { handleBackspace() },
            onSpace = { handleChar(' ') },
            onEnter = { handleEnter() },
            onShiftToggle = { shiftOn = !shiftOn; shiftOn },
            onOpenStats = { openStatsScreen() }
        )
    }

    private fun handleChar(ch: Char) {
        val ic = currentInputConnection ?: return
        ic.commitText(ch.toString(), 1)
        logEvent(ch, isBackspace = false)
        // Shift сбрасывается после одной буквы, как обычно на мобильных клавиатурах
        if (shiftOn) {
            shiftOn = false
        }
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        ic.deleteSurroundingText(1, 0)
        logEvent(null, isBackspace = true)
    }

    private fun handleEnter() {
        val ic = currentInputConnection ?: return
        ic.sendKeyEvent(AndroidKeyEvent(AndroidKeyEvent.ACTION_DOWN, AndroidKeyEvent.KEYCODE_ENTER))
        ic.sendKeyEvent(AndroidKeyEvent(AndroidKeyEvent.ACTION_UP, AndroidKeyEvent.KEYCODE_ENTER))
        logEvent('\n', isBackspace = false)
    }

    private fun logEvent(char: Char?, isBackspace: Boolean) {
        val now = System.currentTimeMillis()
        // holdMs здесь не измеряем по down/up физической клавиши (это программные кнопки),
        // вместо этого используем -1 как "неизвестно" — движок статистики это учитывает.
        KeyEventStore.addEvent(
            KeyEvent(
                timestampMs = now,
                holdMs = -1,
                char = char,
                isBackspace = isBackspace
            )
        )
        lastEventTime = now
    }

    private fun openStatsScreen() {
        try {
            val intent = Intent(applicationContext, StatsActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            applicationContext.startActivity(intent)
        } catch (e: Exception) {
            // Не даём приложению падать из-за проблем со стартом активности из сервиса клавиатуры
            e.printStackTrace()
        }
    }
}
