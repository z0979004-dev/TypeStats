package com.typestats.app

import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent as AndroidKeyEvent
import android.view.View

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
            e.printStackTrace()
        }
    }
}
