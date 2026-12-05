package com.tein.keyboard

import android.content.Context
import org.json.JSONArray

object ClipboardStore {
    private const val FILE = "tein_keyboard_clipboard"
    private const val ITEMS = "items"
    private const val MAX_ITEMS = 20
    private const val MAX_LENGTH = 4000

    fun all(context: Context): List<String> {
        val raw = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getString(ITEMS, "[]") ?: "[]"
        return try {
            val json = JSONArray(raw)
            (0 until json.length()).mapNotNull { index ->
                json.optString(index).takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun add(context: Context, value: String) {
        val clean = value.trim().take(MAX_LENGTH)
        if (clean.isBlank()) return
        val updated = all(context).filterNot { it == clean }.toMutableList()
        updated.add(0, clean)
        val json = JSONArray()
        updated.take(MAX_ITEMS).forEach { json.put(it) }
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putString(ITEMS, json.toString())
            .apply()
    }

    fun clear(context: Context) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .remove(ITEMS)
            .apply()
    }
}
