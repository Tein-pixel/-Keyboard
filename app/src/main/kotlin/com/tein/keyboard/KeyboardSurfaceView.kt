package com.tein.keyboard

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.view.MotionEvent
import android.view.View

private data class KeyboardKey(
    val label: String,
    val value: String = label,
    val action: String = "CHAR",
    val weight: Float = 1f
)

class KeyboardSurfaceView(context: Context) : View(context) {
    var onKeyAction: ((String, String) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private val settings = KeyboardPrefs.prefs(context)
    private var shifted = true
    private var symbolsMode = false
    private var clipboardMode = false
    private var emojiMode = false
    private var privacyMode = false
    private var clipboardItems: List<String> = emptyList()
    private var pressedKey: KeyboardKey? = null
    private var pressScale = 1f

    private val panelPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val emojis = listOf(
        "😀", "😁", "😂", "🤣", "😊", "😍", "🥰", "😎",
        "🙂", "😉", "😅", "😭", "😴", "🤔", "🙄", "😇",
        "👍", "👎", "👏", "🙏", "🔥", "✨", "❤️", "💯",
        "🎉", "😻", "🤝", "💙", "✅", "⭐", "☀️", "🌙"
    )

    init {
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        isFocusable = true
        isClickable = true
    }

    private fun dp(value: Float) = value * density
    private fun prefBool(key: String, default: Boolean) = settings.getBoolean(key, default)
    private fun prefInt(key: String, default: Int) = settings.getInt(key, default)
    private fun prefString(key: String, default: String) = settings.getString(key, default) ?: default
    private fun toolbarVisible(): Boolean =
        prefBool(KeyboardPrefs.TOOLBAR, false) || (!privacyMode && prefBool(KeyboardPrefs.CLIPBOARD, false))

    private fun alpha(color: Int, amount: Int): Int =
        (color and 0x00FFFFFF) or (amount.coerceIn(0, 255) shl 24)

    fun refresh() {
        requestLayout()
        invalidate()
    }

    fun setPrivacyMode(enabled: Boolean) {
        privacyMode = enabled
        if (enabled) {
            clipboardMode = false
            clipboardItems = emptyList()
        }
        invalidate()
    }

    fun setClipboardItems(items: List<String>) {
        clipboardItems = if (privacyMode) emptyList() else items
        invalidate()
    }

    fun setShifted(enabled: Boolean) {
        shifted = enabled
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val save = canvas.save()
        canvas.scale(pressScale, pressScale, width / 2f, height / 2f)

        val palette = ThemePalettes.get(prefString(KeyboardPrefs.THEME, KeyboardPrefs.DEFAULT_THEME))
        val transparency = prefInt(KeyboardPrefs.TRANSPARENCY, 0).coerceIn(0, 85)
        val panelAlpha = (Color.alpha(palette.background) * (255 - transparency * 1.8f) / 255f).toInt().coerceIn(40, 255)
        val inset = dp(3f)
        val panel = RectF(inset, inset, width - inset, height - inset)

        panelPaint.shader = null
        panelPaint.color = alpha(palette.background, panelAlpha)
        canvas.drawRoundRect(panel, dp(18f), dp(18f), panelPaint)

        if (palette.glass || prefString(KeyboardPrefs.KEY_STYLE, "Filled") == "Glass") {
            panelPaint.shader = LinearGradient(
                0f, panel.top, 0f, panel.bottom,
                intArrayOf(alpha(Color.WHITE, 44), alpha(Color.WHITE, 4), alpha(palette.accent, 16)),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(panel, dp(18f), dp(18f), panelPaint)
            panelPaint.shader = null
            linePaint.color = alpha(Color.WHITE, 100)
            linePaint.style = Paint.Style.STROKE
            linePaint.strokeWidth = dp(1f)
            canvas.drawRoundRect(panel, dp(18f), dp(18f), linePaint)
            linePaint.style = Paint.Style.FILL
        }

        when {
            clipboardMode -> drawClipboard(canvas, palette)
            emojiMode -> drawEmojiPanel(canvas, palette)
            else -> drawKeyboard(canvas, palette)
        }
        canvas.restoreToCount(save)
    }

    private fun drawKeyboard(canvas: Canvas, palette: ThemePalette) {
        val toolbarHeight = if (toolbarVisible()) dp(32f) else 0f
        if (toolbarHeight > 0f) drawToolbar(canvas, palette, toolbarHeight)

        val rows = buildRows()
        val top = dp(7f) + toolbarHeight
        val bottom = dp(7f)
        val gap = dp(5f)
        val rowHeight = (height - top - bottom - gap * (rows.size - 1)) / rows.size
        var y = top

        rows.forEach { row ->
            val totalWeight = row.sumOf { it.weight.toDouble() }.toFloat()
            val availableWidth = width - dp(12f) - gap * (row.size - 1)
            var x = dp(6f)
            row.forEach { key ->
                val keyWidth = availableWidth * key.weight / totalWeight
                drawKey(canvas, RectF(x, y, x + keyWidth, y + rowHeight), key, palette)
                x += keyWidth + gap
            }
            y += rowHeight + gap
        }
    }

    private fun buildRows(): List<List<KeyboardKey>> {
        val rows = mutableListOf<List<KeyboardKey>>()
        if (prefBool(KeyboardPrefs.NUMBER_ROW, false) && !symbolsMode) {
            rows.add("1234567890".map { KeyboardKey(it.toString()) })
        }

        if (symbolsMode) {
            rows.add("1234567890".map { KeyboardKey(it.toString()) })
            rows.add(listOf("@", "#", "\$", "%", "&", "-", "+", "(", ")").map { KeyboardKey(it) })
            rows.add(listOf("=", "/", ":", ";", "!", "?", "'", "*").map { KeyboardKey(it) })
        } else {
            rows.add("qwertyuiop".map { KeyboardKey(it.toString()) })
            rows.add("asdfghjkl".map { KeyboardKey(it.toString()) })
            val third = mutableListOf(KeyboardKey("⇧", action = "SHIFT", weight = 1.45f))
            "zxcvbnm".forEach { third.add(KeyboardKey(it.toString())) }
            third.add(KeyboardKey("⌫", action = "DELETE", weight = 1.45f))
            rows.add(third)
        }

        val bottom = mutableListOf<KeyboardKey>()
        bottom.add(KeyboardKey(if (symbolsMode) "ABC" else "?123", action = "MODE", weight = 1.35f))
        bottom.add(KeyboardKey(",", value = ",", weight = 0.75f))
        if (prefBool(KeyboardPrefs.EMOJI, false) && !privacyMode) {
            bottom.add(KeyboardKey("☺", action = "EMOJI", weight = 0.8f))
        }
        bottom.add(KeyboardKey("English (US)", action = "SPACE", weight = 4.1f))
        bottom.add(KeyboardKey(".", value = ".", weight = 0.75f))
        bottom.add(KeyboardKey("↵", action = "ENTER", weight = 1.35f))
        rows.add(bottom)
        return rows
    }

    private fun drawToolbar(canvas: Canvas, palette: ThemePalette, toolbarHeight: Float) {
        val y = toolbarHeight / 2f + dp(5f)
        textPaint.color = alpha(palette.text, 220)
        textPaint.textSize = dp(15f)
        textPaint.textAlign = Paint.Align.CENTER
        var x = dp(25f)
        if (!privacyMode && prefBool(KeyboardPrefs.CLIPBOARD, false)) {
            canvas.drawText("▤", x, y, textPaint)
            x += dp(48f)
        }
        if (prefBool(KeyboardPrefs.EMOJI, false) && !privacyMode) {
            canvas.drawText("☺", x, y, textPaint)
        }
        canvas.drawText("⚙", width - dp(25f), y, textPaint)
    }

    private fun drawKey(canvas: Canvas, rect: RectF, key: KeyboardKey, palette: ThemePalette) {
        val style = prefString(KeyboardPrefs.KEY_STYLE, "Filled")
        val shape = prefString(KeyboardPrefs.SHAPE, "Rounded")
        val radius = when (shape) {
            "Pill" -> rect.height() / 2f
            "Squircle" -> dp(13f)
            "Square" -> dp(3f)
            "Flat" -> dp(4f)
            else -> dp(9f)
        }
        val special = key.action != "CHAR" && key.action != "SPACE"
        val fill = if (special) palette.keyAlt else palette.key
        keyPaint.shader = null
        keyPaint.style = Paint.Style.FILL
        keyPaint.color = if (style == "Minimal") alpha(fill, 75) else alpha(fill, 230)

        if (style == "Glass" || palette.glass) {
            keyPaint.shader = LinearGradient(
                rect.left, rect.top, rect.left, rect.bottom,
                intArrayOf(alpha(Color.WHITE, 112), alpha(fill, 120), alpha(fill, 72)),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(rect, radius, radius, keyPaint)
            keyPaint.shader = null
        } else if (style == "Outline") {
            keyPaint.color = alpha(fill, 18)
            canvas.drawRoundRect(rect, radius, radius, keyPaint)
            keyPaint.style = Paint.Style.STROKE
            keyPaint.strokeWidth = dp(1f)
            keyPaint.color = alpha(palette.outline, 220)
            canvas.drawRoundRect(rect, radius, radius, keyPaint)
            keyPaint.style = Paint.Style.FILL
        } else {
            canvas.drawRoundRect(rect, radius, radius, keyPaint)
        }

        if (pressedKey == key) {
            keyPaint.color = alpha(palette.accent, 65)
            canvas.drawRoundRect(rect, radius, radius, keyPaint)
        }

        textPaint.color = palette.text
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = dp(
            if (key.action == "SPACE") 9f
            else if (special) 14f
            else prefInt(KeyboardPrefs.TEXT_SIZE, 18).toFloat()
        )
        val label = when {
            key.action == "CHAR" && shifted -> key.label.uppercase()
            key.action == "SPACE" -> "English (US)"
            else -> key.label
        }
        val metrics = textPaint.fontMetrics
        val baseline = rect.centerY() - (metrics.ascent + metrics.descent) / 2f
        canvas.drawText(label, rect.centerX(), baseline, textPaint)
    }

    private fun drawClipboard(canvas: Canvas, palette: ThemePalette) {
        drawPanelHeader(canvas, palette, "Clipboard", "Clear")
        if (clipboardItems.isEmpty()) {
            drawCentered(canvas, "Belum ada teks tersalin", height / 2f, palette.text, 13f)
            return
        }
        val startY = dp(48f)
        val rowHeight = dp(43f)
        clipboardItems.take(5).forEachIndexed { index, item ->
            val y = startY + index * rowHeight
            if (y + rowHeight < height) {
                keyPaint.color = alpha(palette.key, 150)
                canvas.drawRoundRect(
                    RectF(dp(8f), y, width - dp(8f), y + rowHeight - dp(3f)),
                    dp(8f), dp(8f), keyPaint
                )
                textPaint.color = palette.text
                textPaint.textAlign = Paint.Align.LEFT
                textPaint.textSize = dp(12f)
                canvas.drawText(item.replace("\n", " ").take(70), dp(18f), y + rowHeight / 2f + dp(4f), textPaint)
            }
        }
    }

    private fun drawEmojiPanel(canvas: Canvas, palette: ThemePalette) {
        drawPanelHeader(canvas, palette, "Emoji", "ABC")
        val startY = dp(48f)
        val cellWidth = width / 8f
        val cellHeight = dp(46f)
        emojis.forEachIndexed { index, emoji ->
            val row = index / 8
            val col = index % 8
            val x = col * cellWidth + cellWidth / 2f
            val y = startY + row * cellHeight + cellHeight / 2f + dp(8f)
            if (y < height) {
                textPaint.textAlign = Paint.Align.CENTER
                textPaint.textSize = dp(23f)
                textPaint.color = palette.text
                canvas.drawText(emoji, x, y, textPaint)
            }
        }
    }

    private fun drawPanelHeader(canvas: Canvas, palette: ThemePalette, title: String, action: String) {
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.textSize = dp(14f)
        textPaint.color = palette.text
        canvas.drawText(title, dp(14f), dp(29f), textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.color = palette.accent
        canvas.drawText(action, width - dp(14f), dp(29f), textPaint)
    }

    private fun drawCentered(canvas: Canvas, text: String, y: Float, color: Int, size: Float) {
        textPaint.color = color
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = dp(size)
        canvas.drawText(text, width / 2f, y, textPaint)
    }

    private fun keyBounds(): List<Pair<KeyboardKey, RectF>> {
        val toolbarHeight = if (toolbarVisible()) dp(32f) else 0f
        val rows = buildRows()
        val top = dp(7f) + toolbarHeight
        val bottom = dp(7f)
        val gap = dp(5f)
        val rowHeight = (height - top - bottom - gap * (rows.size - 1)) / rows.size
        var y = top
        val result = mutableListOf<Pair<KeyboardKey, RectF>>()

        rows.forEach { row ->
            val totalWeight = row.sumOf { it.weight.toDouble() }.toFloat()
            val availableWidth = width - dp(12f) - gap * (row.size - 1)
            var x = dp(6f)
            row.forEach { key ->
                val keyWidth = availableWidth * key.weight / totalWeight
                result.add(key to RectF(x, y, x + keyWidth, y + rowHeight))
                x += keyWidth + gap
            }
            y += rowHeight + gap
        }
        return result
    }

    private fun dispatchHit(x: Float, y: Float) {
        val toolbarHeight = if (toolbarVisible()) dp(32f) else 0f
        if (toolbarHeight > 0f && y < toolbarHeight) {
            if (!privacyMode && prefBool(KeyboardPrefs.CLIPBOARD, false) && x < dp(48f)) {
                onKeyAction?.invoke("CLIPBOARD", "")
            } else if (prefBool(KeyboardPrefs.EMOJI, false) && !privacyMode && x < dp(98f)) {
                onKeyAction?.invoke("EMOJI", "")
            } else if (x > width - dp(55f)) {
                onKeyAction?.invoke("SETTINGS", "")
            } else {
                onKeyAction?.invoke("NEXT", "")
            }
            return
        }

        if (clipboardMode) {
            if (y < dp(43f)) {
                if (x > width * 0.72f) {
                    onKeyAction?.invoke("CLEAR_CLIPBOARD", "")
                } else {
                    clipboardMode = false
                    invalidate()
                }
                return
            }
            val index = ((y - dp(48f)) / dp(43f)).toInt()
            clipboardItems.getOrNull(index)?.let {
                onKeyAction?.invoke("PASTE", it)
                clipboardMode = false
                invalidate()
            }
            return
        }

        if (emojiMode) {
            if (y < dp(43f)) {
                emojiMode = false
                invalidate()
                return
            }
            val col = (x / (width / 8f)).toInt().coerceIn(0, 7)
            val row = ((y - dp(48f)) / dp(46f)).toInt()
            emojis.getOrNull(row * 8 + col)?.let { onKeyAction?.invoke("CHAR", it) }
            return
        }

        keyBounds().firstOrNull { it.second.contains(x, y) }?.first?.let { key ->
            when (key.action) {
                "CHAR" -> {
                    val output = if (shifted && key.value.length == 1) key.value.uppercase() else key.value
                    onKeyAction?.invoke("CHAR", output)
                    shifted = false
                }
                "SHIFT" -> {
                    shifted = !shifted
                    invalidate()
                }
                "DELETE" -> onKeyAction?.invoke("DELETE", "")
                "MODE" -> {
                    symbolsMode = !symbolsMode
                    invalidate()
                }
                "SPACE" -> onKeyAction?.invoke("SPACE", " ")
                "ENTER" -> onKeyAction?.invoke("ENTER", "")
                "EMOJI" -> {
                    emojiMode = true
                    invalidate()
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                pressedKey = keyBounds().firstOrNull { it.second.contains(event.x, event.y) }?.first
                invalidate()
                return true
            }
            MotionEvent.ACTION_UP -> {
                dispatchHit(event.x, event.y)
                pressedKey = null
                animatePress()
                invalidate()
                performClick()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                pressedKey = null
                invalidate()
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun animatePress() {
        if (!prefBool(KeyboardPrefs.ANIMATIONS, true)) return
        ValueAnimator.ofFloat(1f, 0.985f, 1f).apply {
            duration = 105L
            addUpdateListener {
                pressScale = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun toggleClipboard(items: List<String>) {
        clipboardItems = if (privacyMode) emptyList() else items
        clipboardMode = !clipboardMode && !privacyMode
        emojiMode = false
        invalidate()
    }

    fun toggleEmoji() {
        if (privacyMode || !prefBool(KeyboardPrefs.EMOJI, false)) return
        emojiMode = !emojiMode
        clipboardMode = false
        invalidate()
    }

    fun updateHeight() {
        val params = layoutParams ?: return
        params.height = (KeyboardPrefs.heightDp(context) * density).toInt()
        layoutParams = params
        invalidate()
    }
}
