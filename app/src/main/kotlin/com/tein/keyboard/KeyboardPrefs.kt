package com.tein.keyboard

import android.content.Context

object KeyboardPrefs {
    const val FILE = "tein_keyboard_settings"
    const val THEME = "theme"
    const val SHAPE = "shape"
    const val KEY_STYLE = "key_style"
    const val HEIGHT = "height"
    const val TRANSPARENCY = "transparency"
    const val TEXT_SIZE = "text_size"
    const val TOOLBAR = "toolbar"
    const val CLIPBOARD = "clipboard"
    const val EMOJI = "emoji"
    const val NUMBER_ROW = "number_row"
    const val VIBRATION = "vibration"
    const val SOUND = "sound"
    const val ANIMATIONS = "animations"
    const val KEY_GAP = "key_gap"
    const val KEY_RADIUS = "key_radius"
    const val ANIMATION_SPEED = "animation_speed"
    const val AUTO_CAPITALIZATION = "auto_capitalization"
    const val DOUBLE_SPACE_PERIOD = "double_space_period"

    const val DEFAULT_THEME = "Classic Light"

    fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun string(context: Context, key: String, default: String): String =
        prefs(context).getString(key, default) ?: default

    fun int(context: Context, key: String, default: Int): Int =
        prefs(context).getInt(key, default)

    fun bool(context: Context, key: String, default: Boolean): Boolean =
        prefs(context).getBoolean(key, default)

    fun heightDp(context: Context): Int =
        int(context, HEIGHT, 248).coerceIn(190, 330)
}
