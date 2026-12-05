package com.tein.keyboard

import android.content.Context
import org.json.JSONObject

object SettingsBackup {
    private val allowedKeys = setOf(
        KeyboardPrefs.THEME,
        KeyboardPrefs.THEME_MODE,
        KeyboardPrefs.SHAPE,
        KeyboardPrefs.KEY_STYLE,
        KeyboardPrefs.KEY_FONT,
        KeyboardPrefs.HEIGHT,
        KeyboardPrefs.WIDTH_SCALE,
        KeyboardPrefs.ONE_HANDED,
        KeyboardPrefs.LAYOUT,
        KeyboardPrefs.TRANSPARENCY,
        KeyboardPrefs.TEXT_SIZE,
        KeyboardPrefs.TOOLBAR,
        KeyboardPrefs.CLIPBOARD,
        KeyboardPrefs.EMOJI,
        KeyboardPrefs.NUMBER_ROW,
        KeyboardPrefs.VIBRATION,
        KeyboardPrefs.SOUND,
        KeyboardPrefs.ANIMATIONS,
        KeyboardPrefs.KEY_GAP,
        KeyboardPrefs.KEY_RADIUS,
        KeyboardPrefs.ANIMATION_SPEED,
        KeyboardPrefs.AUTO_CAPITALIZATION,
        KeyboardPrefs.DOUBLE_SPACE_PERIOD,
        KeyboardPrefs.SUGGESTIONS,
        KeyboardPrefs.AUTO_CORRECT,
        KeyboardPrefs.SPACE_CURSOR,
        KeyboardPrefs.LONG_PRESS_PREVIEW,
        KeyboardPrefs.KEY_REPEAT,
        KeyboardPrefs.DELETE_WORD_GESTURE
    )

    fun export(context: Context): String {
        val source = KeyboardPrefs.prefs(context).all
        val settings = JSONObject()
        source.forEach { (key, value) ->
            if (key in allowedKeys && value != null) {
                when (value) {
                    is String, is Boolean, is Int, is Long, is Float, is Double ->
                        settings.put(key, value)
                }
            }
        }
        return JSONObject()
            .put("app", "Tein Keyboard")
            .put("schemaVersion", 1)
            .put("settings", settings)
            .toString(2)
    }

    fun import(context: Context, jsonText: String): Boolean {
        return try {
            val root = JSONObject(jsonText)
            if (root.optInt("schemaVersion", -1) != 1) return false
            val settings = root.optJSONObject("settings") ?: return false
            val preferences = KeyboardPrefs.prefs(context)
            val savedBackground = preferences.getString(KeyboardPrefs.BACKGROUND_IMAGE, null)
            val savedRecentEmoji = preferences.getString(KeyboardPrefs.RECENT_EMOJI, null)
            val editor = preferences.edit().clear()
            if (!savedBackground.isNullOrBlank()) {
                editor.putString(KeyboardPrefs.BACKGROUND_IMAGE, savedBackground)
            }
            if (!savedRecentEmoji.isNullOrBlank()) {
                editor.putString(KeyboardPrefs.RECENT_EMOJI, savedRecentEmoji)
            }

            val iterator = settings.keys()
            while (iterator.hasNext()) {
                val key = iterator.next()
                if (key !in allowedKeys) continue
                when (val value = settings.opt(key)) {
                    is String -> editor.putString(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Double -> editor.putFloat(key, value.toFloat())
                }
            }
            editor.apply()
            true
        } catch (_: Exception) {
            false
        }
    }
}
