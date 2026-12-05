package com.tein.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val prefs by lazy { KeyboardPrefs.prefs(this) }
    private var preview: KeyboardSurfaceView? = null
    private lateinit var root: LinearLayout

    private val background = Color.rgb(10, 15, 28)
    private val cardColor = Color.rgb(20, 28, 46)
    private val primaryText = Color.rgb(241, 245, 255)
    private val secondaryText = Color.rgb(157, 171, 199)
    private val accent = Color.rgb(130, 164, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    override fun onResume() {
        super.onResume()
        preview?.refresh()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply { setBackgroundColor(background) }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(32))
        }
        scroll.addView(root)
        setContentView(scroll)

        addText("TEIN KEYBOARD", 12, accent, true)
        addText("Your keyboard, your style.", 26, primaryText, true)
        addText("Keyboard native Android • Android 10+", 13, secondaryText, false)
        addSpace(18)

        val previewCard = card()
        previewCard.addView(label("LIVE PREVIEW", 11, accent, true))
        val previewView = KeyboardSurfaceView(this)
        preview = previewView
        previewCard.addView(
            previewView,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(154))
                .apply { topMargin = dp(12) }
        )
        root.addView(previewCard)
        addSpace(14)

        val setupCard = card()
        setupCard.addView(label("Aktivasi keyboard", 17, primaryText, true))
        setupCard.addView(label(
            "Aktifkan Tein Keyboard di pengaturan sistem, lalu pilih sebagai keyboard aktif.",
            13, secondaryText, false
        ))
        setupCard.addView(actionButton("Aktifkan Keyboard") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        setupCard.addView(actionButton("Pilih Keyboard") {
            val manager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            manager.showInputMethodPicker()
        })
        root.addView(setupCard)
        addSpace(14)

        addSection("Tampilan")
        addSpinner("Tema keyboard", ThemePalettes.names, KeyboardPrefs.THEME, KeyboardPrefs.DEFAULT_THEME)
        addSpinner("Bentuk tombol", listOf("Rounded", "Squircle", "Pill", "Square", "Flat"), KeyboardPrefs.SHAPE, "Rounded")
        addSpinner("Gaya tombol", listOf("Filled", "Glass", "Outline", "Minimal"), KeyboardPrefs.KEY_STYLE, "Filled")
        addSeek("Tinggi keyboard", KeyboardPrefs.HEIGHT, 190, 330, 248, " dp")
        addSeek("Transparansi", KeyboardPrefs.TRANSPARENCY, 0, 85, 0, "%")
        addSeek("Ukuran teks tombol", KeyboardPrefs.TEXT_SIZE, 12, 24, 18, " sp")

        addSection("Fitur opsional")
        addSwitch("Toolbar atas", "Akses cepat ke clipboard, emoji, pengaturan, dan pindah IME.", KeyboardPrefs.TOOLBAR, false)
        addSwitch("Clipboard history", "Simpan hingga 20 teks tersalin secara lokal. Nonaktif secara default.", KeyboardPrefs.CLIPBOARD, false)
        addSwitch("Tombol emoji", "Tampilkan akses ke panel emoji sederhana.", KeyboardPrefs.EMOJI, false)
        addSwitch("Baris angka", "Tampilkan angka di atas baris QWERTY.", KeyboardPrefs.NUMBER_ROW, false)
        addSwitch("Animasi tombol", "Animasi tekan yang ringan.", KeyboardPrefs.ANIMATIONS, true)
        addSwitch("Getaran tombol", "Gunakan haptic feedback sistem.", KeyboardPrefs.VIBRATION, false)
        addSwitch("Suara tombol", "Gunakan suara tombol sistem.", KeyboardPrefs.SOUND, false)

        addSpace(10)
        root.addView(actionButton("Reset ke tampilan standar") {
            prefs.edit().clear().apply()
            Toast.makeText(this, "Pengaturan dikembalikan ke standar", Toast.LENGTH_SHORT).show()
            buildScreen()
        })
        addSpace(14)
        addText(
            "Privasi: pemrosesan lokal, tanpa izin internet. Clipboard history hanya aktif setelah dinyalakan dan tidak ditampilkan pada kolom password.",
            12, secondaryText, false
        )
    }

    private fun addSection(title: String) {
        addSpace(22)
        addText(title, 19, primaryText, true)
        addSpace(8)
    }

    private fun card(): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = rounded(cardColor, 20, Color.rgb(38, 49, 75))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

    private fun addSpinner(title: String, options: List<String>, key: String, default: String) {
        val container = card()
        container.addView(label(title, 14, primaryText, true))
        val spinner = Spinner(this)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spinner.adapter = adapter
        val current = prefs.getString(key, default) ?: default
        spinner.setSelection(options.indexOf(current).coerceAtLeast(0))
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                prefs.edit().putString(key, options[position]).apply()
                preview?.refresh()
            }
        }
        container.addView(spinner)
        root.addView(container)
        addSpace(8)
    }

    private fun addSeek(
        title: String,
        key: String,
        minValue: Int,
        maxValue: Int,
        default: Int,
        suffix: String
    ) {
        val container = card()
        val current = prefs.getInt(key, default).coerceIn(minValue, maxValue)
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(label(title, 14, primaryText, true), LinearLayout.LayoutParams(0, dp(28), 1f))
        val valueLabel = label("$current$suffix", 13, accent, true)
        row.addView(valueLabel)
        container.addView(row)

        val seek = SeekBar(this).apply {
            max = maxValue - minValue
            progress = current - minValue
        }
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = minValue + progress
                valueLabel.text = "$value$suffix"
                prefs.edit().putInt(key, value).apply()
                preview?.refresh()
                preview?.updateHeight()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })
        container.addView(seek)
        root.addView(container)
        addSpace(8)
    }

    private fun addSwitch(title: String, description: String, key: String, default: Boolean) {
        val container = card()
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        texts.addView(label(title, 14, primaryText, true))
        texts.addView(label(description, 11, secondaryText, false))
        row.addView(texts)

        val toggle = Switch(this).apply {
            isChecked = prefs.getBoolean(key, default)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean(key, checked).apply()
                preview?.refresh()
            }
        }
        row.addView(toggle)
        container.addView(row)
        root.addView(container)
        addSpace(8)
    }

    private fun actionButton(text: String, action: () -> Unit): Button =
        Button(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            isAllCaps = false
            background = rounded(accent, 14, accent)
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(48)
            ).apply { topMargin = dp(10) }
        }

    private fun addText(text: String, size: Int, color: Int, bold: Boolean) {
        root.addView(label(text, size, color, bold))
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(3), 0, dp(3))
        }

    private fun addSpace(height: Int) {
        root.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun rounded(fill: Int, radius: Int, stroke: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(fill)
            cornerRadius = dp(radius).toFloat()
            setStroke(dp(1), stroke)
        }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
