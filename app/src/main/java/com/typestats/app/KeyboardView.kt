package com.typestats.app

import android.content.Context
import android.graphics.Color
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout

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
    private val rowsLower = listOf(
        "йцукенгшщзхъ",
        "фывапролджэ",
        "ячсмитьбю"
    )
    private val rowsUpper = listOf(
        "ЙЦУКЕНГШЩЗХЪ",
        "ФЫВАПРОЛДЖЭ",
        "ЯЧСМИТЬБЮ"
    )

    private val letterButtons = mutableListOf<MutableList<Button>>()
    private var shiftButton: Button? = null

    init {
        orientation = VERTICAL
        setBackgroundColor(Color.parseColor("#D6D9DD"))
        setPadding(dp(3), dp(8), dp(3), dp(8))

        for (rowIndex in rowsLower.indices) {
            val row = LinearLayout(context)
            row.orientation = HORIZONTAL
            row.gravity = Gravity.CENTER
            val rowParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
            rowParams.bottomMargin = dp(6)
            row.layoutParams = rowParams

            val rowButtons = mutableListOf<Button>()
            for (ch in rowsLower[rowIndex]) {
                val btn = makeKey(ch.toString())
                val index = rowsLower[rowIndex].indexOf(ch)
                btn.setOnClickListener {
                    val current = if (shiftOn) rowsUpper[rowIndex][index] else rowsLower[rowIndex][index]
                    onChar(current)
                }
                row.addView(btn)
                rowButtons.add(btn)
            }
            letterButtons.add(rowButtons)
            addView(row)
        }

        val ctrlRow1 = LinearLayout(context)
        ctrlRow1.orientation = HORIZONTAL
        ctrlRow1.gravity = Gravity.CENTER
        val ctrlParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        ctrlParams.bottomMargin = dp(6)
        ctrlRow1.layoutParams = ctrlParams

        val shiftBtn = makeKey("⇧", widthWeight = 1.5f)
        shiftBtn.setOnClickListener {
            shiftOn = onShiftToggle()
            updateShiftVisual()
        }
        ctrlRow1.addView(shiftBtn)
        this.shiftButton = shiftBtn

        val commaBtn = makeKey(",")
        commaBtn.setOnClickListener { onChar(',') }
        ctrlRow1.addView(commaBtn)

        val dotBtn = makeKey(".")
        dotBtn.setOnClickListener { onChar('.') }
        ctrlRow1.addView(dotBtn)

        val backspaceBtn = makeKey("⌫", widthWeight = 1.5f)
        backspaceBtn.setOnClickListener { onBackspace() }
        ctrlRow1.addView(backspaceBtn)

        addView(ctrlRow1)

        val ctrlRow2 = LinearLayout(context)
        ctrlRow2.orientation = HORIZONTAL
        ctrlRow2.gravity = Gravity.CENTER
        ctrlRow2.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)

        val statsBtn = makeKey("📊", widthWeight = 1.3f)
        statsBtn.setOnClickListener { onOpenStats() }
        ctrlRow2.addView(statsBtn)

        val spaceBtn = makeKey("Пробел", widthWeight = 4f)
        spaceBtn.setOnClickListener { onSpace() }
        ctrlRow2.addView(spaceBtn)

        val enterBtn = makeKey("⏎", widthWeight = 1.3f)
        enterBtn.setOnClickListener { onEnter() }
        ctrlRow2.addView(enterBtn)

        addView(ctrlRow2)
    }

    private fun updateShiftVisual() {
        shiftButton?.setBackgroundColor(
            if (shiftOn) Color.parseColor("#9AA5B1") else Color.parseColor("#FFFFFF")
        )
    }

    private fun makeKey(label: String, widthWeight: Float = 1f): Button {
        val btn = Button(context)
        btn.text = label
        btn.isAllCaps = false
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
        btn.setTextColor(Color.BLACK)
        btn.stateListAnimator = null
        btn.background = makeKeyBackground()
        val params = LayoutParams(0, dp(58), widthWeight)
        params.marginStart = dp(3)
        params.marginEnd = dp(3)
        btn.layoutParams = params
        btn.setPadding(0, 0, 0, 0)
        btn.elevation = dp(1).toFloat()
        return btn
    }

    private fun makeKeyBackground(): android.graphics.drawable.Drawable {
        val normal = android.graphics.drawable.GradientDrawable()
        normal.setColor(Color.WHITE)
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
