package com.typestats.app

import android.content.Context
import android.graphics.Color
import android.util.TypedValue
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout

/**
 * Клавиатура ЙЦУКЕН в классической компоновке (как Gboard/SwiftKey):
 * 3 ровных ряда букв во всю ширину, Shift/Backspace встроены в третий ряд букв,
 * снизу один общий ряд со знаками препинания, пробелом, Enter и кнопкой статистики.
 */
class KeyboardView(
    context: Context,
    private val onChar: (Char) -> Unit,
    private val onBackspace: () -> Unit,
    private val onSpace: () -> Unit,
    private val onEnter: () -> Unit,
    private val onShiftToggle: () -> Boolean,
    private val onOpenStats: () -> Unit
) : LinearLayout(context) {

    private var shiftOn = false

    private val row1Lower = "йцукенгшщзхъ"
    private val row1Upper = "ЙЦУКЕНГШЩЗХЪ"
    private val row2Lower = "фывапролджэ"
    private val row2Upper = "ФЫВАПРОЛДЖЭ"
    private val row3Lower = "ячсмитьбю"
    private val row3Upper = "ЯЧСМИТЬБЮ"

    private val allLetterButtons = mutableListOf<Pair<Button, Int>>() // кнопка + индекс в своём ряду
    private val row1Buttons = mutableListOf<Button>()
    private val row2Buttons = mutableListOf<Button>()
    private val row3Buttons = mutableListOf<Button>()
    private var shiftButton: Button? = null

    init {
        orientation = VERTICAL
        setBackgroundColor(Color.parseColor("#D6D9DD"))
        setPadding(dp(3), dp(8), dp(3), dp(8))

        // Ряд 1: й ц у к е н г ш щ з х ъ
        addRow { row ->
            for ((i, ch) in row1Lower.withIndex()) {
                val btn = makeKey(ch.toString())
                btn.setOnClickListener { onChar(if (shiftOn) row1Upper[i] else row1Lower[i]) }
                row.addView(btn)
                row1Buttons.add(btn)
            }
        }

        // Ряд 2: ф ы в а п р о л д ж э
        addRow { row ->
            for ((i, ch) in row2Lower.withIndex()) {
                val btn = makeKey(ch.toString())
                btn.setOnClickListener { onChar(if (shiftOn) row2Upper[i] else row2Lower[i]) }
                row.addView(btn)
                row2Buttons.add(btn)
            }
        }

        // Ряд 3: Shift, я ч с м и т ь б ю, Backspace — всё в одном ряду
        addRow { row ->
            val shiftBtn = makeKey("⇧", widthWeight = 1.5f)
            shiftBtn.setOnClickListener {
                shiftOn = onShiftToggle()
                updateShiftVisual()
            }
            row.addView(shiftBtn)
            shiftButton = shiftBtn

            for ((i, ch) in row3Lower.withIndex()) {
                val btn = makeKey(ch.toString())
                btn.setOnClickListener { onChar(if (shiftOn) row3Upper[i] else row3Lower[i]) }
                row.addView(btn)
                row3Buttons.add(btn)
            }

            val backspaceBtn = makeKey("⌫", widthWeight = 1.5f)
            backspaceBtn.setOnClickListener { onBackspace() }
            row.addView(backspaceBtn)
        }

        // Нижний ряд: статистика, запятая, пробел, точка, Enter — всё вместе
        addRow(marginBottom = false) { row ->
            val statsBtn = makeKey("📊", widthWeight = 1.2f)
            statsBtn.setOnClickListener { onOpenStats() }
            row.addView(statsBtn)

            val commaBtn = makeKey(",", widthWeight = 1f)
            commaBtn.setOnClickListener { onChar(',') }
            row.addView(commaBtn)

            val spaceBtn = makeKey("Пробел", widthWeight = 4f)
            spaceBtn.setOnClickListener { onSpace() }
            row.addView(spaceBtn)

            val dotBtn = makeKey(".", widthWeight = 1f)
            dotBtn.setOnClickListener { onChar('.') }
            row.addView(dotBtn)

            val enterBtn = makeKey("⏎", widthWeight = 1.5f)
            enterBtn.setOnClickListener { onEnter() }
            row.addView(enterBtn)
        }
    }

    private inline fun addRow(marginBottom: Boolean = true, build: (LinearLayout) -> Unit) {
        val row = LinearLayout(context)
        row.orientation = HORIZONTAL
        row.gravity = Gravity.CENTER
        val params = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        if (marginBottom) params.bottomMargin = dp(6)
        row.layoutParams = params
        build(row)
        addView(row)
    }

    private fun updateShiftVisual() {
        shiftButton?.background = makeKeyBackground(highlighted = shiftOn)
    }

    private fun makeKey(label: String, widthWeight: Float = 1f): Button {
        val btn = Button(context)
        btn.text = label
        btn.isAllCaps = false
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
        btn.setTextColor(Color.BLACK)
        btn.stateListAnimator = null
        btn.background = makeKeyBackground()
        val params = LayoutParams(0, dp(56), widthWeight)
        params.marginStart = dp(2)
        params.marginEnd = dp(2)
        btn.layoutParams = params
        btn.setPadding(0, 0, 0, 0)
        btn.elevation = dp(1).toFloat()
        return btn
    }

    private fun makeKeyBackground(highlighted: Boolean = false): android.graphics.drawable.Drawable {
        val normal = android.graphics.drawable.GradientDrawable()
        normal.setColor(if (highlighted) Color.parseColor("#9AA5B1") else Color.WHITE)
        normal.cornerRadius = dp(6).toFloat()

        val pressed = android.graphics.drawable.GradientDrawable()
        pressed.setColor(Color.parseColor("#C7D4E8"))
        pressed.cornerRadius = dp(6).toFloat()

        val states = android.graphics.drawable.StateListDrawable()
        states.addState(intArrayOf(android.R.attr.state_pressed), pressed)
        states.addState(intArrayOf(), normal)
        return states
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics
        ).toInt()
    }
}
