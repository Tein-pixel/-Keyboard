package com.tein.keyboard

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.net.Uri
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.roundToInt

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
    private var shifted = false
    private var capsLocked = false
    private var lastShiftTap = 0L
    private var keyboardLayout = "QWERTY"
    private var previewThemeName: String? = null
    private var themePreview = false
    private var suggestions: List<String> = emptyList()
    private var symbolsMode = false
    private var layoutMode = "TEXT"
    private var spacebarLabel = "English (US)"
    private var switcherAvailable = true
    private var clipboardMode = false
    private var emojiMode = false
    private var selectedEmojiCategory = 0
    private var emojiScroll = 0
    private var emojiTouchStartY = 0f
    private var emojiScrollStart = 0
    private var privacyMode = false
    private var clipboardItems: List<String> = emptyList()
    private var clipboardScroll = 0
    private var clipboardTouchStartY = 0f
    private var clipboardScrollStart = 0
    private var clipboardDragging = false
    private var emojiDragging = false
    private var touchStartX = 0f
    private var touchStartY = 0f
    private var longPressTriggered = false
    private var pressedKey: KeyboardKey? = null
    private var pressScale = 1f
    private var pressAnimator: ValueAnimator? = null
    private val interactionHandler = Handler(Looper.getMainLooper())
    private var deleteRepeatActive = false
    private var deleteWasRepeated = false
    private var deleteWordGestureActive = false
    private var spaceCursorActive = false
    private var lastSpaceCursorX = 0f
    private var longPressPopupVisible = false
    private var longPressOptions: List<String> = emptyList()
    private var longPressBounds = RectF()
    private val deleteRepeatRunnable = object : Runnable {
        override fun run() {
            if (!deleteRepeatActive) return
            deleteWasRepeated = true
            onKeyAction?.invoke("DELETE", "")
            interactionHandler.postDelayed(this, 65L)
        }
    }

    private val longPressRunnable = object : Runnable {
        override fun run() {
            val key = pressedKey ?: return
            if (key.action == "CHAR" && prefBool(KeyboardPrefs.LONG_PRESS_PREVIEW, false)) {
                val variants = accentVariants(key.value)
                if (variants.size > 1) {
                    longPressOptions = variants
                    longPressTriggered = true
                    longPressPopupVisible = true
                    invalidate()
                }
            }
        }
    }

    private val panelPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val photoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private var cachedBackgroundUri = ""
    private var cachedBackgroundBitmap: Bitmap? = null

    private val emojiCategoryIcons = listOf("◷", "☺", "✋", "🌿", "🍜", "✦")
    private val emojiGroups = listOf(
        emptyList<String>(),
        listOf(
            "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣",
            "😊", "😇", "🙂", "🙃", "😉", "😍", "🥰", "😘",
            "😎", "🤩", "🤔", "🤨", "🙄", "😴", "😭", "🥳"
        ),
        listOf(
            "👋", "🤚", "🖐️", "✋", "🖖", "👌", "🤌", "🤏",
            "✌️", "🤞", "🤟", "🤘", "🤙", "👈", "👉", "👆",
            "👇", "☝️", "👍", "👎", "✊", "👊", "👏", "🙏"
        ),
        listOf(
            "🌱", "🌿", "🍀", "🌳", "🌴", "🌵", "🌷", "🌸",
            "🌼", "🌻", "🌹", "🥀", "🌺", "🌙", "⭐", "✨",
            "☀️", "🌈", "☁️", "❄️", "🔥", "💧", "🌊", "🍃"
        ),
        listOf(
            "🍎", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇", "🍓",
            "🫐", "🍒", "🍑", "🥭", "🍍", "🥥", "🥝", "🍅",
            "🥑", "🥕", "🌽", "🥦", "🍞", "🧀", "🍕", "🍔"
        ),
        listOf(
            "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍",
            "🤎", "💔", "💕", "💞", "💖", "💗", "💯", "✅",
            "❌", "⚠️", "⭐", "✨", "🎉", "🎯", "🔔", "💡"
        )
    )

    private fun recentEmojiItems(): List<String> =
        settings.getString(KeyboardPrefs.RECENT_EMOJI, "").orEmpty()
            .split('|')
            .filter { it.isNotBlank() }
            .take(24)

    private fun emojisForSelectedCategory(): List<String> =
        if (selectedEmojiCategory == 0) recentEmojiItems()
        else emojiGroups.getOrNull(selectedEmojiCategory).orEmpty()

    private fun rememberEmoji(emoji: String) {
        val updated = (listOf(emoji) + recentEmojiItems().filter { it != emoji }).take(24)
        settings.edit()
            .putString(KeyboardPrefs.RECENT_EMOJI, updated.joinToString("|"))
            .apply()
        invalidate()
    }

    private fun visibleEmojiRows(): Int =
        ((height - dp(92f)) / dp(43f)).toInt().coerceAtLeast(1)

    init {
        isFocusable = true
        isClickable = true
        contentDescription = "Tein Keyboard"
    }

    private fun dp(value: Float) = value * density
    private fun sp(value: Float) = value * resources.displayMetrics.scaledDensity
    private fun prefBool(key: String, default: Boolean) = settings.getBoolean(key, default)
    private fun prefInt(key: String, default: Int) = settings.getInt(key, default)
    private fun prefString(key: String, default: String) = settings.getString(key, default) ?: default

    private fun toolbarVisible(): Boolean =
        prefBool(KeyboardPrefs.TOOLBAR, false) ||
            (!privacyMode && prefBool(KeyboardPrefs.CLIPBOARD, false)) ||
            (!privacyMode && prefBool(KeyboardPrefs.EMOJI, false))

    private fun smartbarVisible(): Boolean =
        toolbarVisible() || (!privacyMode && prefBool(KeyboardPrefs.SUGGESTIONS, false))

    private fun opacityFactor(): Float {
        val transparency = prefInt(KeyboardPrefs.TRANSPARENCY, 0).coerceIn(0, 90)
        return (100 - transparency) / 100f
    }

    private fun scaledAlpha(color: Int, overlayAlpha: Int, factor: Float = opacityFactor()): Int {
        val combined = (Color.alpha(color) * overlayAlpha / 255f * factor).toInt()
        return (color and 0x00FFFFFF) or (combined.coerceIn(0, 255) shl 24)
    }

    private fun contentBounds(): Pair<Float, Float> {
        val requestedScale = prefInt(KeyboardPrefs.WIDTH_SCALE, 100).coerceIn(65, 100) / 100f
        val mode = prefString(KeyboardPrefs.ONE_HANDED, "Off")
        val scale = if (mode == "Off") requestedScale else minOf(requestedScale, 0.78f)
        val contentWidth = width * scale
        val left = when (mode) {
            "Left" -> dp(4f)
            "Right" -> width - contentWidth - dp(4f)
            else -> (width - contentWidth) / 2f
        }
        return left to contentWidth
    }

    private fun accentVariants(value: String): List<String> {
        val base = value.firstOrNull()?.lowercaseChar() ?: return emptyList()
        val options = when (base) {
            'a' -> listOf("à", "á", "â", "ä", "ã", "å")
            'e' -> listOf("è", "é", "ê", "ë")
            'i' -> listOf("ì", "í", "î", "ï")
            'o' -> listOf("ò", "ó", "ô", "ö", "õ")
            'u' -> listOf("ù", "ú", "û", "ü")
            'n' -> listOf("ñ")
            'c' -> listOf("ç")
            else -> emptyList()
        }
        val original = if (value.firstOrNull()?.isUpperCase() == true) base.uppercase() else base.toString()
        val converted = options.map {
            if (value.firstOrNull()?.isUpperCase() == true) it.uppercase() else it
        }
        return listOf(original) + converted
    }

    fun refresh() {
        requestLayout()
        invalidate()
    }

    fun setPrivacyMode(enabled: Boolean) {
        privacyMode = enabled
        if (enabled) {
            clipboardMode = false
            emojiMode = false
            clipboardItems = emptyList()
            clipboardScroll = 0
            emojiScroll = 0
            emojiDragging = false
            suggestions = emptyList()
            longPressPopupVisible = false
        }
        invalidate()
    }

    fun setClipboardItems(items: List<String>) {
        clipboardItems = if (privacyMode) emptyList() else items
        clipboardScroll = 0
        invalidate()
    }

    fun setShifted(enabled: Boolean) {
        shifted = capsLocked || enabled
        invalidate()
    }

    fun setPreviewTheme(name: String?) {
        previewThemeName = name
        themePreview = name != null
        isClickable = !themePreview
        isFocusable = !themePreview
        invalidate()
    }

    fun setKeyboardLayout(layout: String) {
        keyboardLayout = layout.uppercase().takeIf {
            it in setOf("QWERTY", "AZERTY", "QWERTZ", "DVORAK", "COLEMAK")
        } ?: "QWERTY"
        invalidate()
    }

    fun setSuggestions(items: List<String>) {
        suggestions = if (privacyMode || !prefBool(KeyboardPrefs.SUGGESTIONS, false)) {
            emptyList()
        } else items.take(3)
        invalidate()
    }

    fun setLayoutMode(mode: String) {
        layoutMode = mode
        symbolsMode = false
        invalidate()
    }

    fun setSpacebarLabel(label: String) {
        spacebarLabel = label.ifBlank { "English (US)" }
        invalidate()
    }

    fun setShowSwitcher(enabled: Boolean) {
        switcherAvailable = enabled
        invalidate()
    }

    fun closeClipboardPanel() {
        clipboardMode = false
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val save = canvas.save()
        canvas.scale(pressScale, pressScale, width / 2f, height / 2f)

        val palette = ThemePalettes.resolve(
            context,
            previewThemeName ?: prefString(KeyboardPrefs.THEME, KeyboardPrefs.DEFAULT_THEME),
            prefString(KeyboardPrefs.THEME_MODE, "System")
        )
        val inset = dp(3f)
        val (contentLeft, contentWidth) = contentBounds()
        val panelLeft = if (prefString(KeyboardPrefs.ONE_HANDED, "Off") == "Off") inset else contentLeft
        val panelRight = if (prefString(KeyboardPrefs.ONE_HANDED, "Off") == "Off") width - inset else contentLeft + contentWidth
        val panel = RectF(panelLeft, inset, panelRight, height - inset)

        val hasPhotoBackground = if (themePreview) false else drawPhotoBackground(canvas, panel)

        // Built-in ambient color field keeps glass keys readable even when no
        // custom photo wallpaper has been selected.
        if (palette.glass && !hasPhotoBackground) {
            val glassSave = canvas.save()
            val glassClip = Path().apply {
                addRoundRect(panel, dp(18f), dp(18f), Path.Direction.CW)
            }
            canvas.clipPath(glassClip)
            panelPaint.shader = LinearGradient(
                panel.left, panel.top, panel.right, panel.bottom,
                intArrayOf(
                    Color.rgb(42, 104, 145),
                    Color.rgb(18, 39, 68),
                    Color.rgb(35, 35, 73)
                ),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawRect(panel, panelPaint)
            panelPaint.shader = RadialGradient(
                panel.left + panel.width() * 0.24f,
                panel.top + panel.height() * 0.28f,
                dp(132f),
                intArrayOf(
                    Color.argb(118, 111, 205, 255),
                    Color.argb(38, 91, 159, 233),
                    Color.TRANSPARENT
                ),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(
                panel.left + panel.width() * 0.24f,
                panel.top + panel.height() * 0.28f,
                dp(132f), panelPaint
            )
            panelPaint.shader = RadialGradient(
                panel.right - panel.width() * 0.18f,
                panel.bottom - panel.height() * 0.16f,
                dp(124f),
                intArrayOf(
                    Color.argb(94, 151, 126, 255),
                    Color.argb(28, 110, 117, 238),
                    Color.TRANSPARENT
                ),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(
                panel.right - panel.width() * 0.18f,
                panel.bottom - panel.height() * 0.16f,
                dp(124f), panelPaint
            )
            panelPaint.shader = null
            canvas.restoreToCount(glassSave)
        }

        panelPaint.shader = null
        panelPaint.color = scaledAlpha(palette.background, if (hasPhotoBackground) 150 else 255)
        canvas.drawRoundRect(panel, dp(18f), dp(18f), panelPaint)

        if (palette.glass || prefString(KeyboardPrefs.KEY_STYLE, "Filled") == "Glass") {
            val factor = opacityFactor()
            panelPaint.shader = LinearGradient(
                0f, panel.top, 0f, panel.bottom,
                intArrayOf(
                    scaledAlpha(Color.WHITE, 44, factor),
                    scaledAlpha(Color.WHITE, 4, factor),
                    scaledAlpha(palette.accent, 16, factor)
                ),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(panel, dp(18f), dp(18f), panelPaint)
            panelPaint.shader = null
            linePaint.color = scaledAlpha(Color.WHITE, 150, factor)
            linePaint.style = Paint.Style.STROKE
            linePaint.strokeWidth = dp(1f)
            canvas.drawRoundRect(panel, dp(18f), dp(18f), linePaint)
            linePaint.style = Paint.Style.FILL

            // A specular sweep gives the glass panel a layered, polished edge.
            panelPaint.shader = LinearGradient(
                panel.left + dp(12f), panel.top, panel.right - dp(12f), panel.top + dp(26f),
                intArrayOf(
                    scaledAlpha(Color.WHITE, 0, factor),
                    scaledAlpha(Color.WHITE, 86, factor),
                    scaledAlpha(palette.accent, 30, factor),
                    scaledAlpha(Color.WHITE, 0, factor)
                ),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(
                RectF(panel.left + dp(2f), panel.top + dp(1f), panel.right - dp(2f), panel.top + dp(27f)),
                dp(16f), dp(16f), panelPaint
            )
            panelPaint.shader = null
        }

        when {
            clipboardMode -> drawClipboard(canvas, palette)
            emojiMode -> drawEmojiPanel(canvas, palette)
            else -> drawKeyboard(canvas, palette)
        }
        if (longPressPopupVisible && longPressOptions.isNotEmpty()) {
            drawLongPressPopup(canvas, palette)
        }
        canvas.restoreToCount(save)
    }

    private fun drawKeyboard(canvas: Canvas, palette: ThemePalette) {
        val toolbarHeight = if (smartbarVisible()) dp(32f) else 0f
        if (toolbarHeight > 0f) drawToolbar(canvas, palette, toolbarHeight)

        val rows = buildRows()
        val top = dp(7f) + toolbarHeight
        val bottom = dp(7f)
        val gap = dp(prefInt(KeyboardPrefs.KEY_GAP, 5).coerceIn(2, 10).toFloat())
        val rowHeight = (height - top - bottom - gap * (rows.size - 1)) / rows.size
        var y = top

        rows.forEach { row ->
            val totalWeight = row.sumOf { it.weight.toDouble() }.toFloat()
            val (contentLeft, contentWidth) = contentBounds()
            val availableWidth = contentWidth - dp(12f) - gap * (row.size - 1)
            var x = contentLeft + dp(6f)
            row.forEach { key ->
                val keyWidth = availableWidth * key.weight / totalWeight
                drawKey(canvas, RectF(x, y, x + keyWidth, y + rowHeight), key, palette)
                x += keyWidth + gap
            }
            y += rowHeight + gap
        }
    }

    private fun charRow(value: String): List<KeyboardKey> =
        value.map { KeyboardKey(it.toString()) }

    private fun buildTextRows(): List<List<KeyboardKey>> {
        val rows = mutableListOf<List<KeyboardKey>>()
        if (prefBool(KeyboardPrefs.NUMBER_ROW, false) && !symbolsMode) {
            rows.add(charRow("1234567890"))
        }

        if (symbolsMode) {
            rows.add(charRow("1234567890"))
            rows.add(listOf("@", "#", "\$", "%", "&", "-", "+", "(", ")").map { KeyboardKey(it) })
            rows.add(listOf("=", "/", ":", ";", "!", "?", "'", "*").map { KeyboardKey(it) })
        } else {
            val alphaRows = when (keyboardLayout) {
                "AZERTY" -> listOf("azertyuiop", "qsdfghjklm", "wxcvbn")
                "QWERTZ" -> listOf("qwertzuiop", "asdfghjkl", "yxcvbnm")
                "DVORAK" -> listOf("',.pyfgcrl", "aoeuidhtns", "qjkxbmwvz")
                "COLEMAK" -> listOf("qwfpgjluy", "arstdhneio", "zxcvbkm")
                else -> listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
            }
            rows.add(charRow(alphaRows[0]))
            rows.add(charRow(alphaRows[1]))
            val third = mutableListOf(KeyboardKey(if (capsLocked) "⇪" else "⇧", action = "SHIFT", weight = 1.45f))
            alphaRows[2].forEach { third.add(KeyboardKey(it.toString())) }
            third.add(KeyboardKey("⌫", action = "DELETE", weight = 1.45f))
            rows.add(third)
        }

        val bottom = mutableListOf<KeyboardKey>()
        bottom.add(KeyboardKey(if (symbolsMode) "ABC" else "?123", action = "MODE", weight = 1.25f))
        when (layoutMode) {
            "EMAIL" -> bottom.add(KeyboardKey("@", weight = 0.8f))
            "URL" -> bottom.add(KeyboardKey("/", weight = 0.75f))
            else -> bottom.add(KeyboardKey(",", value = ",", weight = 0.7f))
        }
        if (switcherAvailable && !toolbarVisible()) bottom.add(KeyboardKey("🌐", action = "NEXT", weight = 0.7f))
        if (prefBool(KeyboardPrefs.EMOJI, false) && !privacyMode && !toolbarVisible()) {
            bottom.add(KeyboardKey("☺", action = "EMOJI", weight = 0.75f))
        }
        bottom.add(KeyboardKey(spacebarLabel, action = "SPACE", weight = 3.7f))
        when (layoutMode) {
            "EMAIL" -> bottom.add(KeyboardKey(".", value = ".", weight = 0.7f))
            "URL" -> bottom.add(KeyboardKey(".com", value = ".com", weight = 0.9f))
            else -> bottom.add(KeyboardKey(".", value = ".", weight = 0.7f))
        }
        bottom.add(KeyboardKey("↵", action = "ENTER", weight = 1.2f))
        rows.add(bottom)
        return rows
    }

    private fun buildRows(): List<List<KeyboardKey>> {
        if (layoutMode == "NUMBER") {
            val lastRow = mutableListOf(
                KeyboardKey("-", value = "-"),
                KeyboardKey(",", value = ",")
            )
            if (switcherAvailable && !toolbarVisible()) lastRow.add(KeyboardKey("🌐", action = "NEXT"))
            lastRow.add(KeyboardKey("↵", action = "ENTER"))
            return listOf(
                charRow("123"),
                charRow("456"),
                charRow("789"),
                listOf(KeyboardKey(".", value = "."), KeyboardKey("0"), KeyboardKey("⌫", action = "DELETE")),
                lastRow
            )
        }

        if (layoutMode == "PHONE") {
            val lastRow = mutableListOf(
                KeyboardKey("+"),
                KeyboardKey("⌫", action = "DELETE")
            )
            if (switcherAvailable && !toolbarVisible()) lastRow.add(KeyboardKey("🌐", action = "NEXT"))
            lastRow.add(KeyboardKey("↵", action = "ENTER"))
            return listOf(
                charRow("123"),
                charRow("456"),
                charRow("789"),
                listOf(KeyboardKey("*"), KeyboardKey("0"), KeyboardKey("#")),
                lastRow
            )
        }

        return buildTextRows()
    }

    private fun drawToolbar(canvas: Canvas, palette: ThemePalette, toolbarHeight: Float) {
        val y = toolbarHeight / 2f + dp(5f)
        textPaint.color = palette.text
        textPaint.textSize = sp(15f)
        textPaint.textAlign = Paint.Align.CENTER

        val (contentLeft, contentWidth) = contentBounds()
        val contentRight = contentLeft + contentWidth
        val showToolbar = toolbarVisible()
        if (showToolbar && !privacyMode && prefBool(KeyboardPrefs.CLIPBOARD, false)) {
            canvas.drawText("▤", contentLeft + dp(24f), y, textPaint)
        }
        if (showToolbar && !privacyMode && prefBool(KeyboardPrefs.EMOJI, false)) {
            canvas.drawText("☺", contentLeft + dp(70f), y, textPaint)
        }

        val compactSmartbar = contentWidth < dp(340f)
        val leftInset = if (!showToolbar) dp(12f) else dp(if (compactSmartbar) 100f else 104f)
        val rightInset = if (!showToolbar) dp(12f) else dp(if (switcherAvailable) {
            if (compactSmartbar) 88f else 104f
        } else {
            if (compactSmartbar) 48f else 54f
        })
        val suggestionLeft = contentLeft + leftInset
        val suggestionRight = contentRight - rightInset
        if (!privacyMode && prefBool(KeyboardPrefs.SUGGESTIONS, false) &&
            suggestions.isNotEmpty() && suggestionRight > suggestionLeft
        ) {
            val cell = (suggestionRight - suggestionLeft) / suggestions.size
            textPaint.textSize = sp(14f)
            suggestions.forEachIndexed { index, word ->
                val centerX = suggestionLeft + cell * (index + 0.5f)
                val cellRect = RectF(
                    suggestionLeft + cell * index + dp(2f),
                    dp(1f),
                    suggestionLeft + cell * (index + 1) - dp(2f),
                    toolbarHeight - dp(1f)
                )
                val savedCanvas = canvas.save()
                canvas.clipRect(cellRect)
                canvas.drawText(word, centerX, y, textPaint)
                canvas.restoreToCount(savedCanvas)
                if (index < suggestions.lastIndex) {
                    linePaint.color = scaledAlpha(palette.outline, 110)
                    linePaint.strokeWidth = dp(1f)
                    canvas.drawLine(
                        suggestionLeft + cell * (index + 1f), dp(7f),
                        suggestionLeft + cell * (index + 1f), toolbarHeight - dp(7f),
                        linePaint
                    )
                }
            }
        } else if (!privacyMode && prefBool(KeyboardPrefs.SUGGESTIONS, false)) {
            textPaint.textSize = sp(11f)
            textPaint.color = scaledAlpha(palette.text, 140)
            canvas.drawText(spacebarLabel, (suggestionLeft + suggestionRight) / 2f, y, textPaint)
        }

        if (showToolbar) {
            textPaint.color = palette.text
            textPaint.textSize = sp(16f)
            if (switcherAvailable) canvas.drawText("🌐", contentRight - dp(72f), y, textPaint)
            canvas.drawText("⚙", contentRight - dp(24f), y, textPaint)
        }
    }

    private fun drawKey(canvas: Canvas, rect: RectF, key: KeyboardKey, palette: ThemePalette) {
        val style = prefString(KeyboardPrefs.KEY_STYLE, "Filled")
        val shape = prefString(KeyboardPrefs.SHAPE, "Rounded")
        val radius = when (shape) {
            "Pill" -> rect.height() / 2f
            "Squircle" -> dp((prefInt(KeyboardPrefs.KEY_RADIUS, 13) + 4).coerceIn(6, 22).toFloat())
            "Square" -> dp(3f)
            "Flat" -> dp(4f)
            else -> dp(prefInt(KeyboardPrefs.KEY_RADIUS, 9).coerceIn(4, 18).toFloat())
        }
        val special = key.action != "CHAR" && key.action != "SPACE"
        val fill = if (special) palette.keyAlt else palette.key

        keyPaint.shader = null
        keyPaint.style = Paint.Style.FILL

        if (style == "Raised" || palette.raised) {
            keyPaint.color = scaledAlpha(Color.BLACK, 65)
            canvas.drawRoundRect(
                RectF(rect.left, rect.top + dp(2f), rect.right, rect.bottom + dp(2f)),
                radius, radius, keyPaint
            )
            keyPaint.color = scaledAlpha(fill, 250)
            canvas.drawRoundRect(rect, radius, radius, keyPaint)
            linePaint.color = scaledAlpha(Color.WHITE, 90)
            linePaint.strokeWidth = dp(1f)
            canvas.drawLine(rect.left + radius, rect.top + dp(1f), rect.right - radius, rect.top + dp(1f), linePaint)
        } else if (style == "Metal") {
            keyPaint.shader = LinearGradient(
                rect.left, rect.top, rect.left, rect.bottom,
                intArrayOf(
                    scaledAlpha(Color.WHITE, 190),
                    scaledAlpha(fill, 245),
                    scaledAlpha(Color.BLACK, 40)
                ),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(rect, radius, radius, keyPaint)
            keyPaint.shader = null
            linePaint.color = scaledAlpha(palette.outline, 180)
            linePaint.style = Paint.Style.STROKE
            linePaint.strokeWidth = dp(1f)
            canvas.drawRoundRect(rect, radius, radius, linePaint)
            linePaint.style = Paint.Style.FILL
        } else if (style == "Gradient") {
            keyPaint.shader = LinearGradient(
                rect.left, rect.top, rect.left, rect.bottom,
                intArrayOf(scaledAlpha(fill, 240), scaledAlpha(palette.accent, 170)),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(rect, radius, radius, keyPaint)
            keyPaint.shader = null
        } else if (style == "Glass" || palette.glass) {
            val factor = opacityFactor()
            keyPaint.shader = LinearGradient(
                rect.left, rect.top, rect.left, rect.bottom,
                intArrayOf(
                    scaledAlpha(Color.WHITE, 156, factor),
                    scaledAlpha(fill, 142, factor),
                    scaledAlpha(palette.accent, 92, factor),
                    scaledAlpha(fill, 86, factor)
                ),
                null, Shader.TileMode.CLAMP
            )
            canvas.drawRoundRect(rect, radius, radius, keyPaint)
            keyPaint.shader = null

            // Fine rim and top reflection keep the keys from looking flat.
            linePaint.style = Paint.Style.STROKE
            linePaint.strokeWidth = dp(0.9f)
            linePaint.color = scaledAlpha(palette.outline, 188, factor)
            canvas.drawRoundRect(rect, radius, radius, linePaint)
            linePaint.style = Paint.Style.FILL
            linePaint.color = scaledAlpha(Color.WHITE, 96, factor)
            canvas.drawLine(
                rect.left + radius * 0.8f,
                rect.top + dp(1.2f),
                rect.right - radius * 0.8f,
                rect.top + dp(1.2f),
                linePaint
            )
        } else if (style == "Outline") {
            keyPaint.color = scaledAlpha(fill, 18)
            canvas.drawRoundRect(rect, radius, radius, keyPaint)
            keyPaint.style = Paint.Style.STROKE
            keyPaint.strokeWidth = dp(1f)
            keyPaint.color = scaledAlpha(palette.outline, 220)
            canvas.drawRoundRect(rect, radius, radius, keyPaint)
            keyPaint.style = Paint.Style.FILL
        } else {
            val baseAlpha = if (style == "Minimal") 75 else 230
            keyPaint.color = scaledAlpha(fill, baseAlpha)
            canvas.drawRoundRect(rect, radius, radius, keyPaint)
        }

        if (pressedKey == key) {
            keyPaint.shader = null
            keyPaint.color = scaledAlpha(palette.accent, 95)
            canvas.drawRoundRect(rect, radius, radius, keyPaint)
        }

        textPaint.color = palette.text
        textPaint.typeface = when (prefString(KeyboardPrefs.KEY_FONT, "System")) {
            "Rounded" -> Typeface.create("sans-serif-rounded", Typeface.NORMAL)
            "Serif" -> Typeface.SERIF
            "Monospace" -> Typeface.MONOSPACE
            "Bold" -> Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            else -> Typeface.DEFAULT
        }
        textPaint.textAlign = Paint.Align.CENTER
        val baseTextSize = when {
            key.action == "SPACE" -> 9f
            key.action != "CHAR" -> 14f
            key.label.length > 2 -> 12f
            else -> prefInt(KeyboardPrefs.TEXT_SIZE, 18).toFloat()
        }
        textPaint.textSize = sp(baseTextSize * if (themePreview) 0.58f else 1f)
        val label = when {
            key.action == "CHAR" && shifted && key.value.length == 1 && key.value[0].isLetter() ->
                key.label.uppercase()
            key.action == "SPACE" -> key.label
            else -> key.label
        }
        val metrics = textPaint.fontMetrics
        val baseline = rect.centerY() - (metrics.ascent + metrics.descent) / 2f
        canvas.drawText(label, rect.centerX(), baseline, textPaint)
    }

    private fun drawPhotoBackground(canvas: Canvas, panel: RectF): Boolean {
        val uriText = prefString(KeyboardPrefs.BACKGROUND_IMAGE, "")
        if (uriText.isBlank()) {
            cachedBackgroundBitmap?.recycle()
            cachedBackgroundBitmap = null
            cachedBackgroundUri = ""
            return false
        }

        if (cachedBackgroundUri != uriText) {
            cachedBackgroundBitmap?.recycle()
            cachedBackgroundBitmap = null
            cachedBackgroundUri = uriText
            try {
                val uri = Uri.parse(uriText)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false

                var sampleSize = 1
                val largest = maxOf(bounds.outWidth, bounds.outHeight)
                while (largest / sampleSize > 1280) sampleSize *= 2

                val options = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                cachedBackgroundBitmap = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                }
            } catch (_: Exception) {
                cachedBackgroundBitmap = null
                return false
            }
        }

        val bitmap = cachedBackgroundBitmap ?: return false
        val scale = maxOf(panel.width() / bitmap.width, panel.height() / bitmap.height)
        val scaledWidth = bitmap.width * scale
        val scaledHeight = bitmap.height * scale
        val destination = RectF(
            panel.centerX() - scaledWidth / 2f,
            panel.centerY() - scaledHeight / 2f,
            panel.centerX() + scaledWidth / 2f,
            panel.centerY() + scaledHeight / 2f
        )
        val clip = Path().apply { addRoundRect(panel, dp(18f), dp(18f), Path.Direction.CW) }
        val save = canvas.save()
        canvas.clipPath(clip)
        photoPaint.alpha = 255
        canvas.drawBitmap(bitmap, null, destination, photoPaint)
        canvas.restoreToCount(save)
        return true
    }

    private fun drawLongPressPopup(canvas: Canvas, palette: ThemePalette) {
        val popupWidth = dp(38f * longPressOptions.size)
        val popupHeight = dp(42f)
        val left = (longPressBounds.centerX() - popupWidth / 2f).coerceIn(
            dp(2f), width - popupWidth - dp(2f)
        )
        val bottom = (longPressBounds.top - dp(5f)).coerceAtLeast(popupHeight + dp(2f))
        val popup = RectF(left, bottom - popupHeight, left + popupWidth, bottom)
        keyPaint.color = scaledAlpha(palette.key, 250, 1f)
        canvas.drawRoundRect(popup, dp(10f), dp(10f), keyPaint)
        linePaint.color = scaledAlpha(palette.outline, 220, 1f)
        linePaint.style = Paint.Style.STROKE
        linePaint.strokeWidth = dp(1f)
        canvas.drawRoundRect(popup, dp(10f), dp(10f), linePaint)
        linePaint.style = Paint.Style.FILL
        textPaint.color = palette.text
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = sp(17f)
        longPressOptions.forEachIndexed { index, option ->
            val x = left + (index + 0.5f) * (popupWidth / longPressOptions.size)
            canvas.drawText(option, x, popup.centerY() - (textPaint.fontMetrics.ascent + textPaint.fontMetrics.descent) / 2f, textPaint)
        }
    }

    private fun drawClipboard(canvas: Canvas, palette: ThemePalette) {
        drawPanelHeader(canvas, palette, "Clipboard", "Clear")
        if (clipboardItems.isEmpty()) {
            drawCentered(canvas, "Belum ada teks tersalin", height / 2f, palette.text, 13f)
            return
        }
        val startY = dp(48f)
        val rowHeight = dp(43f)
        val visibleRows = visibleClipboardRows()
        val maxScroll = (clipboardItems.size - visibleRows).coerceAtLeast(0)
        clipboardScroll = clipboardScroll.coerceIn(0, maxScroll)
        clipboardItems.drop(clipboardScroll).take(visibleRows).forEachIndexed { index, item ->
            val y = startY + index * rowHeight
            if (y + rowHeight < height) {
                keyPaint.color = scaledAlpha(palette.key, 150)
                canvas.drawRoundRect(
                    RectF(dp(8f), y, width - dp(8f), y + rowHeight - dp(3f)),
                    dp(8f), dp(8f), keyPaint
                )
                textPaint.color = palette.text
                textPaint.textAlign = Paint.Align.LEFT
                textPaint.textSize = sp(12f)
                canvas.drawText(item.replace("\n", " ").take(70), dp(18f), y + rowHeight / 2f + dp(4f), textPaint)
            }
        }
    }

    private fun drawEmojiPanel(canvas: Canvas, palette: ThemePalette) {
        drawPanelHeader(canvas, palette, "Emoji", "ABC")
        val tabTop = dp(46f)
        val tabHeight = dp(32f)
        val tabWidth = width / emojiCategoryIcons.size.toFloat()
        emojiCategoryIcons.forEachIndexed { index, icon ->
            val tab = RectF(
                index * tabWidth + dp(2f),
                tabTop,
                (index + 1) * tabWidth - dp(2f),
                tabTop + tabHeight
            )
            keyPaint.color = scaledAlpha(
                if (index == selectedEmojiCategory) palette.accent else palette.keyAlt,
                if (index == selectedEmojiCategory) 105 else 95
            )
            canvas.drawRoundRect(tab, dp(9f), dp(9f), keyPaint)
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.textSize = sp(17f)
            textPaint.color = palette.text
            val metrics = textPaint.fontMetrics
            val baseline = tab.centerY() - (metrics.ascent + metrics.descent) / 2f
            canvas.drawText(icon, tab.centerX(), baseline, textPaint)
        }

        val items = emojisForSelectedCategory()
        if (items.isEmpty()) {
            drawCentered(canvas, "Emoji yang dipakai akan muncul di sini", height / 2f, palette.text, 12f)
            return
        }

        val maxScrollRows = ((items.size - visibleEmojiRows() * 8).coerceAtLeast(0) + 7) / 8
        emojiScroll = emojiScroll.coerceIn(0, maxScrollRows * 8)
        val cellWidth = width / 8f
        val cellHeight = dp(43f)
        val startY = dp(86f)
        items.drop(emojiScroll).take(visibleEmojiRows() * 8).forEachIndexed { index, emoji ->
            val row = index / 8
            val col = index % 8
            val x = col * cellWidth + cellWidth / 2f
            val y = startY + row * cellHeight + cellHeight / 2f + dp(7f)
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.textSize = sp(23f)
            textPaint.color = palette.text
            canvas.drawText(emoji, x, y, textPaint)
        }
    }

    private fun drawPanelHeader(canvas: Canvas, palette: ThemePalette, title: String, action: String) {
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.textSize = sp(14f)
        textPaint.color = palette.text
        canvas.drawText(title, dp(14f), dp(29f), textPaint)
        textPaint.textAlign = Paint.Align.RIGHT
        textPaint.color = palette.accent
        canvas.drawText(action, width - dp(14f), dp(29f), textPaint)
    }

    private fun drawCentered(canvas: Canvas, text: String, y: Float, color: Int, size: Float) {
        textPaint.color = color
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = sp(size)
        canvas.drawText(text, width / 2f, y, textPaint)
    }

    private fun keyBounds(): List<Pair<KeyboardKey, RectF>> {
        val toolbarHeight = if (smartbarVisible()) dp(32f) else 0f
        val rows = buildRows()
        val top = dp(7f) + toolbarHeight
        val bottom = dp(7f)
        val gap = dp(prefInt(KeyboardPrefs.KEY_GAP, 5).coerceIn(2, 10).toFloat())
        val rowHeight = (height - top - bottom - gap * (rows.size - 1)) / rows.size
        var y = top
        val result = mutableListOf<Pair<KeyboardKey, RectF>>()

        rows.forEach { row ->
            val totalWeight = row.sumOf { it.weight.toDouble() }.toFloat()
            val (contentLeft, contentWidth) = contentBounds()
            val availableWidth = contentWidth - dp(12f) - gap * (row.size - 1)
            var x = contentLeft + dp(6f)
            row.forEach { key ->
                val keyWidth = availableWidth * key.weight / totalWeight
                result.add(key to RectF(x, y, x + keyWidth, y + rowHeight))
                x += keyWidth + gap
            }
            y += rowHeight + gap
        }
        return result
    }

    private fun visibleClipboardRows(): Int =
        ((height - dp(55f)) / dp(43f)).toInt().coerceAtLeast(1)

    private fun dispatchHit(x: Float, y: Float) {
        // Handle full-screen panels before the toolbar so their headers remain clickable.
        if (clipboardMode) {
            if (y < dp(43f)) {
                if (x > width * 0.72f) {
                    onKeyAction?.invoke("CLEAR_CLIPBOARD", "")
                } else {
                    closeClipboardPanel()
                }
                return
            }
            val row = ((y - dp(48f)) / dp(43f)).toInt()
            if (row !in 0 until visibleClipboardRows()) return
            val index = clipboardScroll + row
            clipboardItems.getOrNull(index)?.let {
                onKeyAction?.invoke("PASTE", it)
                closeClipboardPanel()
            }
            return
        }

        if (emojiMode) {
            if (y < dp(43f)) {
                emojiMode = false
                invalidate()
                return
            }
            if (y < dp(82f)) {
                selectedEmojiCategory = (x / (width / emojiCategoryIcons.size.toFloat()))
                    .toInt().coerceIn(0, emojiCategoryIcons.lastIndex)
                emojiScroll = 0
                invalidate()
                return
            }
            val col = (x / (width / 8f)).toInt().coerceIn(0, 7)
            val row = ((y - dp(86f)) / dp(43f)).toInt().coerceAtLeast(0)
            val emoji = emojisForSelectedCategory().getOrNull(emojiScroll + row * 8 + col)
            emoji?.let {
                rememberEmoji(it)
                onKeyAction?.invoke("CHAR", it)
            }
            return
        }

        val toolbarHeight = if (smartbarVisible()) dp(32f) else 0f
        if (toolbarHeight > 0f && y < toolbarHeight) {
            val (contentLeft, contentWidth) = contentBounds()
            val contentRight = contentLeft + contentWidth
            val showToolbar = toolbarVisible()
            val compactSmartbar = contentWidth < dp(340f)
            val leftInset = if (!showToolbar) dp(12f) else dp(if (compactSmartbar) 100f else 104f)
            val rightInset = if (!showToolbar) dp(12f) else dp(if (switcherAvailable) {
                if (compactSmartbar) 88f else 104f
            } else {
                if (compactSmartbar) 48f else 54f
            })
            val suggestionLeft = contentLeft + leftInset
            val suggestionRight = contentRight - rightInset

            if (showToolbar && !privacyMode && prefBool(KeyboardPrefs.CLIPBOARD, false) &&
                x >= contentLeft && x < contentLeft + dp(48f)
            ) {
                onKeyAction?.invoke("CLIPBOARD", "")
            } else if (showToolbar && !privacyMode && prefBool(KeyboardPrefs.EMOJI, false) &&
                x >= contentLeft + dp(48f) && x < contentLeft + dp(96f)
            ) {
                onKeyAction?.invoke("EMOJI", "")
            } else if (!privacyMode && suggestions.isNotEmpty() &&
                x >= suggestionLeft && x < suggestionRight
            ) {
                val cellWidth = (suggestionRight - suggestionLeft) / suggestions.size
                val index = ((x - suggestionLeft) / cellWidth).toInt().coerceIn(0, suggestions.lastIndex)
                suggestions.getOrNull(index)?.let { onKeyAction?.invoke("SUGGEST", it) }
            } else if (showToolbar && switcherAvailable &&
                x >= contentRight - dp(96f) && x <= contentRight - dp(48f)
            ) {
                onKeyAction?.invoke("NEXT", "")
            } else if (showToolbar && x > contentRight - dp(48f)) {
                onKeyAction?.invoke("SETTINGS", "")
            }
            return
        }

        keyBounds().firstOrNull { it.second.contains(x, y) }?.first?.let { key ->
            when (key.action) {
                "CHAR" -> {
                    val output = if (shifted && key.value.length == 1 && key.value[0].isLetter()) {
                        key.value.uppercase()
                    } else key.value
                    onKeyAction?.invoke("CHAR", output)
                    if (!capsLocked) shifted = false
                }
                "SHIFT" -> {
                    val now = SystemClock.uptimeMillis()
                    if (capsLocked) {
                        capsLocked = false
                        shifted = false
                    } else if (now - lastShiftTap < 420L) {
                        capsLocked = true
                        shifted = true
                    } else {
                        shifted = !shifted
                    }
                    lastShiftTap = now
                    invalidate()
                }
                "DELETE" -> onKeyAction?.invoke("DELETE", "")
                "MODE" -> {
                    symbolsMode = !symbolsMode
                    invalidate()
                }
                "SPACE" -> onKeyAction?.invoke("SPACE", " ")
                "ENTER" -> onKeyAction?.invoke("ENTER", "")
                "NEXT" -> onKeyAction?.invoke("NEXT", "")
                "EMOJI" -> {
                    emojiMode = true
                    selectedEmojiCategory = 0
                    emojiScroll = 0
                    invalidate()
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                clipboardTouchStartY = event.y
                clipboardScrollStart = clipboardScroll
                clipboardDragging = false
                emojiTouchStartY = event.y
                emojiScrollStart = emojiScroll
                emojiDragging = false
                touchStartX = event.x
                touchStartY = event.y
                longPressTriggered = false
                deleteWasRepeated = false
                deleteWordGestureActive = false
                spaceCursorActive = false
                longPressPopupVisible = false
                pressedKey = if (clipboardMode || emojiMode) null
                    else keyBounds().firstOrNull { it.second.contains(event.x, event.y) }?.first

                if (pressedKey?.action == "DELETE" && prefBool(KeyboardPrefs.KEY_REPEAT, true)) {
                    deleteRepeatActive = true
                    interactionHandler.postDelayed(deleteRepeatRunnable, 420L)
                }
                if (pressedKey?.action == "SPACE" && prefBool(KeyboardPrefs.SPACE_CURSOR, false)) {
                    lastSpaceCursorX = event.x
                }
                if (pressedKey?.action == "CHAR" && prefBool(KeyboardPrefs.LONG_PRESS_PREVIEW, false)) {
                    longPressBounds = keyBounds().firstOrNull { it.first == pressedKey }?.second ?: RectF()
                    interactionHandler.postDelayed(longPressRunnable, 360L)
                }
                invalidate()
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (!longPressTriggered &&
                    (abs(event.x - touchStartX) > dp(10f) || abs(event.y - touchStartY) > dp(10f))
                ) {
                    interactionHandler.removeCallbacks(longPressRunnable)
                }
                if (pressedKey?.action == "DELETE" &&
                    prefBool(KeyboardPrefs.DELETE_WORD_GESTURE, false) &&
                    !deleteWasRepeated &&
                    abs(event.y - touchStartY) <= dp(30f) &&
                    touchStartX - event.x > dp(28f)
                ) {
                    deleteWordGestureActive = true
                    deleteRepeatActive = false
                    interactionHandler.removeCallbacks(deleteRepeatRunnable)
                }
                if (deleteRepeatActive && pressedKey?.action == "DELETE") {
                    val stillOnDelete = keyBounds().any {
                        it.first.action == "DELETE" && it.second.contains(event.x, event.y)
                    }
                    if (!stillOnDelete) {
                        deleteRepeatActive = false
                        interactionHandler.removeCallbacks(deleteRepeatRunnable)
                    }
                }
                if (clipboardMode && abs(event.y - clipboardTouchStartY) > dp(12f)) {
                    clipboardDragging = true
                    val rowsMoved = ((clipboardTouchStartY - event.y) / dp(30f)).roundToInt()
                    val maxScroll = (clipboardItems.size - visibleClipboardRows()).coerceAtLeast(0)
                    clipboardScroll = (clipboardScrollStart + rowsMoved).coerceIn(0, maxScroll)
                    invalidate()
                } else if (emojiMode && abs(event.y - emojiTouchStartY) > dp(12f)) {
                    emojiDragging = true
                    if (emojiTouchStartY >= dp(82f)) {
                        val rowsMoved = ((emojiTouchStartY - event.y) / dp(34f)).roundToInt()
                        val maxScrollRows = ((emojisForSelectedCategory().size - visibleEmojiRows() * 8)
                            .coerceAtLeast(0) + 7) / 8
                        emojiScroll = (((emojiScrollStart / 8) + rowsMoved)
                            .coerceIn(0, maxScrollRows)) * 8
                        invalidate()
                    }
                } else if (pressedKey?.action == "SPACE" &&
                    prefBool(KeyboardPrefs.SPACE_CURSOR, false) && !clipboardMode && !emojiMode
                ) {
                    val threshold = dp(14f)
                    while (event.x - lastSpaceCursorX >= threshold) {
                        onKeyAction?.invoke("CURSOR_RIGHT", "")
                        lastSpaceCursorX += threshold
                        spaceCursorActive = true
                    }
                    while (lastSpaceCursorX - event.x >= threshold) {
                        onKeyAction?.invoke("CURSOR_LEFT", "")
                        lastSpaceCursorX -= threshold
                        spaceCursorActive = true
                    }
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                interactionHandler.removeCallbacks(deleteRepeatRunnable)
                interactionHandler.removeCallbacks(longPressRunnable)
                deleteRepeatActive = false

                if (!clipboardDragging && !emojiDragging) {
                    when {
                        deleteWordGestureActive -> onKeyAction?.invoke("DELETE_WORD", "")
                        longPressPopupVisible && longPressOptions.isNotEmpty() -> {
                            val bounds = longPressBounds
                            val popupWidth = dp(38f * longPressOptions.size)
                            val popupLeft = (bounds.centerX() - popupWidth / 2f).coerceIn(
                                dp(2f), width - popupWidth - dp(2f)
                            )
                            val optionWidth = popupWidth / longPressOptions.size
                            val index = ((event.x - popupLeft) / optionWidth).toInt()
                                .coerceIn(0, longPressOptions.lastIndex)
                            onKeyAction?.invoke("CHAR", longPressOptions[index])
                        }
                        spaceCursorActive -> Unit
                        deleteWasRepeated -> Unit
                        else -> dispatchHit(event.x, event.y)
                    }
                    animatePress()
                    performClick()
                }
                pressedKey = null
                longPressPopupVisible = false
                longPressOptions = emptyList()
                clipboardDragging = false
                emojiDragging = false
                deleteWordGestureActive = false
                spaceCursorActive = false
                invalidate()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                interactionHandler.removeCallbacks(deleteRepeatRunnable)
                interactionHandler.removeCallbacks(longPressRunnable)
                deleteRepeatActive = false
                pressedKey = null
                longPressPopupVisible = false
                longPressOptions = emptyList()
                clipboardDragging = false
                emojiDragging = false
                deleteWordGestureActive = false
                spaceCursorActive = false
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
        pressAnimator?.cancel()
        pressAnimator = ValueAnimator.ofFloat(1f, 0.992f, 1f).apply {
            duration = prefInt(KeyboardPrefs.ANIMATION_SPEED, 100).coerceIn(60, 240).toLong()
            addUpdateListener {
                pressScale = it.animatedValue as Float
                postInvalidateOnAnimation()
            }
            start()
        }
    }

    fun toggleClipboard(items: List<String>) {
        clipboardItems = if (privacyMode) emptyList() else items
        clipboardMode = !clipboardMode && !privacyMode
        if (clipboardMode) clipboardScroll = 0
        emojiMode = false
        invalidate()
    }

    fun toggleEmoji() {
        if (privacyMode || !prefBool(KeyboardPrefs.EMOJI, false)) return
        emojiMode = !emojiMode
        if (emojiMode) {
            selectedEmojiCategory = 0
            emojiScroll = 0
        }
        clipboardMode = false
        invalidate()
    }

    fun updateHeight() {
        val params = layoutParams ?: return
        params.height = (KeyboardPrefs.heightDp(context) * density).toInt()
        layoutParams = params
        invalidate()
    }

    override fun onDetachedFromWindow() {
        pressAnimator?.cancel()
        pressAnimator = null
        interactionHandler.removeCallbacks(deleteRepeatRunnable)
        interactionHandler.removeCallbacks(longPressRunnable)
        deleteRepeatActive = false
        deleteWasRepeated = false
        deleteWordGestureActive = false
        emojiDragging = false
        longPressPopupVisible = false
        cachedBackgroundBitmap?.recycle()
        cachedBackgroundBitmap = null
        cachedBackgroundUri = ""
        super.onDetachedFromWindow()
    }
}
