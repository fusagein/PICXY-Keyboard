package com.picxy.keyboard

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView

/**
 * PICXY Keyboard — a fully native InputMethodService with programmatic
 * Android views (no third-party IME SDKs), styled with the PICXY monochrome palette:
 * letters #151515 · modifiers #202020 · labels #F4F4F0 · background #080808.
 */
class PicxyKeyboardService : InputMethodService() {

    private var shift = false
    private var symbols = false
    private lateinit var root: LinearLayout
    private val letterViews = mutableListOf<Pair<TextView, String>>()

    private val letterRows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("z", "x", "c", "v", "b", "n", "m")
    )
    private val symbolRows = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("-", "/", ":", ";", "(", ")", "$", "&", "@", "\""),
        listOf("+", "=", "*", "#", "%", "?", "!", "'", ".")
    )

    override fun onCreateInputView(): View {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#080808"))
            setPadding(dp(6), dp(10), dp(6), dp(10))
        }
        buildLayout()
        return root
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        shift = false
        symbols = false
        buildLayout()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun bg(color: String, radius: Float = 12f): GradientDrawable =
        GradientDrawable().apply {
            setColor(Color.parseColor(color))
            setCornerRadius(radius * resources.displayMetrics.density)
        }

    private fun haptic(view: View) {
        view.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
    }

    private fun commit(text: String) {
        currentInputConnection?.commitText(text, 1)
    }

    private fun backspace() {
        currentInputConnection?.deleteSurroundingText(1, 0)
    }

    private fun enter() {
        val ic = currentInputConnection ?: return
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
        ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
    }

    private fun charKey(label: String, isLetter: Boolean): TextView {
        val t = TextView(this).apply {
            text = if (isLetter && shift) label.uppercase() else label
            textSize = 20f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#F4F4F0"))
            background = bg("#151515")
        }
        if (isLetter) letterViews += t to label
        val lp = LinearLayout.LayoutParams(0, dp(50), 1f).apply { setMargins(dp(3), dp(3), dp(3), dp(3)) }
        t.layoutParams = lp
        t.setOnClickListener { v ->
            haptic(v)
            commit(if (isLetter && shift) label.uppercase() else label)
            if (isLetter && shift) {
                shift = false
                refreshLetterCase()
            }
        }
        return t
    }

    private fun refreshLetterCase() {
        for ((view, base) in letterViews) {
            view.text = if (shift) base.uppercase() else base
        }
    }

    private fun specialKey(
        label: String,
        color: String,
        weight: Float = 1f,
        onClick: () -> Unit,
        onLongClick: (() -> Unit)? = null
    ): TextView {
        val t = TextView(this).apply {
            text = label
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#F4F4F0"))
            background = bg(color)
        }
        val lp = LinearLayout.LayoutParams(0, dp(50), weight).apply { setMargins(dp(3), dp(3), dp(3), dp(3)) }
        t.layoutParams = lp
        t.setOnClickListener { v ->
            haptic(v)
            onClick()
        }
        if (onLongClick != null) {
            t.setOnLongClickListener { v ->
                haptic(v)
                onLongClick()
                true
            }
        }
        return t
    }

    private fun row(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    }

    private fun buildLayout() {
        root.removeAllViews()
        letterViews.clear()
        val rows = if (!symbols) letterRows else symbolRows

        // Row 1 — full width
        root.addView(row().apply {
            rows[0].forEach { ch -> addView(charKey(ch, isLetter = !symbols)) }
        })

        // Row 2 — centered with optional side padding for shorter rows
        root.addView(row().apply {
            if (!symbols && rows[1].size < 10) {
                addView(spacer(0.5f))
            }
            rows[1].forEach { ch -> addView(charKey(ch, isLetter = !symbols)) }
            if (!symbols && rows[1].size < 10) {
                addView(spacer(0.5f))
            }
        })

        // Row 3 — shift/symbols + letters + backspace (letters) or plain symbols
        root.addView(row().apply {
            if (!symbols) {
                addView(specialKey("⇧", if (shift) "#F4F4F0" else "#202020") {
                    shift = !shift
                    refreshLetterCase()
                    // recolor shift key
                    val key = (this.getChildAt(0) as TextView)
                    key.background = bg(if (shift) "#F4F4F0" else "#202020")
                    key.setTextColor(if (shift) Color.parseColor("#080808") else Color.parseColor("#F4F4F0"))
                })
                rows[2].forEach { ch -> addView(charKey(ch, isLetter = true)) }
                addView(specialKey("⌫", "#202020", onClick = { backspace() }, onLongClick = { backspace() }))
            } else {
                addView(specialKey("ABC", "#202020") {
                    symbols = false
                    shift = false
                    buildLayout()
                })
                rows[2].forEach { ch -> addView(charKey(ch, isLetter = false)) }
                addView(specialKey("⌫", "#202020", onClick = { backspace() }, onLongClick = { backspace() }))
            }
        })

        // Row 4 — mode, space, punctuation, enter
        root.addView(row().apply {
            addView(specialKey(if (!symbols) "123" else "?123", "#202020") {
                symbols = !symbols
                shift = false
                buildLayout()
            })
            addView(specialKey(",", "#202020") { commit(",") })
            addView(specialKey("space", "#151515", weight = 4f) { commit(" ") })
            addView(specialKey(".", "#202020") { commit(".") })
            addView(specialKey("⏎", "#202020") { enter() })
        })
    }

    private fun spacer(weight: Float): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(0, dp(50), weight)
    }
}
