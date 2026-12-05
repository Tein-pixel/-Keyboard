package com.tein.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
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

    private var isDark = false
    private var pageColor = Color.WHITE
    private var surfaceColor = Color.WHITE
    private var mainTextColor = Color.BLACK
    private var mutedTextColor = Color.DKGRAY
    private var accentColor = Color.BLUE
    private var dividerColor = Color.LTGRAY

    companion object {
        private const val REQUEST_BACKGROUND_IMAGE = 2101
        private const val REQUEST_EXPORT_SETTINGS = 2102
        private const val REQUEST_IMPORT_SETTINGS = 2103
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyAppTheme()
        buildScreen()
    }

    override fun onResume() {
        super.onResume()
        preview?.refresh()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val resultData = data ?: return
        val uri = resultData.data ?: return

        when (requestCode) {
            REQUEST_BACKGROUND_IMAGE -> {
                try {
                    val flags = resultData.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
                    contentResolver.takePersistableUriPermission(uri, flags)
                    prefs.edit().putString(KeyboardPrefs.BACKGROUND_IMAGE, uri.toString()).apply()
                    preview?.refresh()
                    Toast.makeText(this, "Latar diterapkan", Toast.LENGTH_SHORT).show()
                } catch (_: SecurityException) {
                    Toast.makeText(this, "Gambar tidak dapat diakses", Toast.LENGTH_LONG).show()
                }
            }
            REQUEST_EXPORT_SETTINGS -> {
                try {
                    contentResolver.openOutputStream(uri)?.use { output ->
                        output.write(SettingsBackup.export(this).toByteArray(Charsets.UTF_8))
                    } ?: throw IllegalStateException("Output stream unavailable")
                    Toast.makeText(this, "Pengaturan diekspor", Toast.LENGTH_SHORT).show()
                } catch (_: Exception) {
                    Toast.makeText(this, "Ekspor gagal", Toast.LENGTH_LONG).show()
                }
            }
            REQUEST_IMPORT_SETTINGS -> {
                try {
                    val json = contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: throw IllegalStateException("Input stream unavailable")
                    if (SettingsBackup.import(this, json)) {
                        applyAppTheme()
                        Toast.makeText(this, "Pengaturan dipulihkan", Toast.LENGTH_SHORT).show()
                        buildScreen()
                    } else {
                        Toast.makeText(this, "File pengaturan tidak valid", Toast.LENGTH_LONG).show()
                    }
                } catch (_: Exception) {
                    Toast.makeText(this, "Impor gagal", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun applyAppTheme() {
        val mode = prefs.getString(KeyboardPrefs.THEME_MODE, "System") ?: "System"
        val systemNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        isDark = when (mode) {
            "Light" -> false
            "Dark" -> true
            else -> systemNight
        }

        if (isDark) {
            pageColor = Color.rgb(13, 16, 22)
            surfaceColor = Color.rgb(25, 30, 39)
            mainTextColor = Color.rgb(239, 243, 250)
            mutedTextColor = Color.rgb(151, 163, 180)
            accentColor = Color.rgb(137, 183, 255)
            dividerColor = Color.rgb(48, 57, 70)
        } else {
            pageColor = Color.rgb(247, 248, 251)
            surfaceColor = Color.rgb(255, 255, 255)
            mainTextColor = Color.rgb(27, 34, 45)
            mutedTextColor = Color.rgb(103, 114, 130)
            accentColor = Color.rgb(42, 103, 197)
            dividerColor = Color.rgb(222, 227, 234)
        }

        window.statusBarColor = pageColor
        window.navigationBarColor = pageColor
        var flags = 0
        if (!isDark) {
            flags = flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags = flags or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }
        }
        window.decorView.systemUiVisibility = flags
    }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(pageColor)
            isFillViewport = true
            clipToPadding = false
        }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(16), dp(20), dp(32))
        }
        scroll.addView(root)
        setContentView(scroll)

        if (Build.VERSION.SDK_INT >= 35) {
            scroll.setOnApplyWindowInsetsListener { _, insets ->
                val bars = insets.getInsets(WindowInsets.Type.systemBars())
                root.setPadding(dp(20), dp(16) + bars.top, dp(20), dp(32) + bars.bottom)
                insets
            }
            scroll.requestApplyInsets()
        }

        val title = label("Tein Keyboard", 25, mainTextColor, true)
        title.setPadding(0, dp(6), 0, dp(12))
        root.addView(title)

        addThemeModeSelector()
        addSpace(8)
        addThemeQuickPresets(root)
        addSpace(12)

        val previewView = KeyboardSurfaceView(this).apply {
            setLayoutMode("TEXT")
            setKeyboardLayout(KeyboardPrefs.string(this@MainActivity, KeyboardPrefs.LAYOUT, "QWERTY"))
            setSpacebarLabel("English (US)")
            setShowSwitcher(false)
            setSuggestions(emptyList())
        }
        preview = previewView
        root.addView(
            previewView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(166)
            )
        )

        addSpace(10)
        addButtonRow(root,
            "Aktifkan" to {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            },
            "Pilih keyboard" to {
                val manager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                manager.showInputMethodPicker()
            }
        )

        addSpace(16)
        addExpandableSection("Tampilan") { body ->
            addSelectRow(body, "Tema", ThemePalettes.names, KeyboardPrefs.THEME, KeyboardPrefs.DEFAULT_THEME)
            addSelectRow(body, "Tema", ThemePalettes.names, KeyboardPrefs.THEME, KeyboardPrefs.DEFAULT_THEME)
            addDivider(body)
            addSelectRow(body, "Bentuk tombol", listOf("Rounded", "Squircle", "Pill", "Square", "Flat"), KeyboardPrefs.SHAPE, "Rounded")
            addDivider(body)
            addSelectRow(body, "Gaya tombol", listOf("Filled", "Glass", "Outline", "Minimal", "Raised", "Metal", "Gradient"), KeyboardPrefs.KEY_STYLE, "Filled")
            addDivider(body)
            addSelectRow(body, "Font", listOf("System", "Rounded", "Serif", "Monospace", "Bold"), KeyboardPrefs.KEY_FONT, "System")
            addDivider(body)
            addSliderRow(body, "Tinggi", KeyboardPrefs.HEIGHT, 190, 330, 248, " dp")
            addDivider(body)
            addSliderRow(body, "Lebar", KeyboardPrefs.WIDTH_SCALE, 65, 100, 100, "%")
            addDivider(body)
            addSliderRow(body, "Transparansi", KeyboardPrefs.TRANSPARENCY, 0, 90, 0, "%")
            addDivider(body)
            addSliderRow(body, "Ukuran teks", KeyboardPrefs.TEXT_SIZE, 12, 24, 18, " sp")
            addDivider(body)
            addSliderRow(body, "Jarak tombol", KeyboardPrefs.KEY_GAP, 2, 10, 5, " dp")
            addDivider(body)
            addSliderRow(body, "Radius tombol", KeyboardPrefs.KEY_RADIUS, 4, 18, 9, " dp")
            addButtonRow(body,
                "Pilih latar" to { chooseBackgroundImage() },
                "Hapus latar" to {
                    prefs.edit().remove(KeyboardPrefs.BACKGROUND_IMAGE).apply()
                    preview?.refresh()
                }
            )
        }

        addExpandableSection("Layout") { body ->
            addSelectRow(body, "Susunan huruf", listOf("QWERTY", "AZERTY", "QWERTZ", "DVORAK", "COLEMAK"), KeyboardPrefs.LAYOUT, "QWERTY")
            addDivider(body)
            addSelectRow(body, "Satu tangan", listOf("Off", "Left", "Right"), KeyboardPrefs.ONE_HANDED, "Off")
        }

        addExpandableSection("Mengetik") { body ->
            addSwitchRow(body, "Kapital otomatis", KeyboardPrefs.AUTO_CAPITALIZATION, true)
            addDivider(body)
            addSwitchRow(body, "Saran kata", KeyboardPrefs.SUGGESTIONS, false)
            addDivider(body)
            addSwitchRow(body, "Koreksi typo", KeyboardPrefs.AUTO_CORRECT, false)
            addDivider(body)
            addSwitchRow(body, "Titik dengan dua spasi", KeyboardPrefs.DOUBLE_SPACE_PERIOD, false)
            addDivider(body)
            addSwitchRow(body, "Geser spasi untuk kursor", KeyboardPrefs.SPACE_CURSOR, false)
            addDivider(body)
            addSwitchRow(body, "Popup aksen", KeyboardPrefs.LONG_PRESS_PREVIEW, false)
            addDivider(body)
            addSwitchRow(body, "Hapus berulang", KeyboardPrefs.KEY_REPEAT, true)
            addDivider(body)
            addSwitchRow(body, "Geser hapus kata", KeyboardPrefs.DELETE_WORD_GESTURE, false)
            addDivider(body)
            addSwitchRow(body, "Animasi tombol", KeyboardPrefs.ANIMATIONS, true)
            addDivider(body)
            addSliderRow(body, "Durasi animasi", KeyboardPrefs.ANIMATION_SPEED, 60, 240, 100, " ms")
            addDivider(body)
            addSwitchRow(body, "Getaran", KeyboardPrefs.VIBRATION, false)
            addDivider(body)
            addSwitchRow(body, "Suara", KeyboardPrefs.SOUND, false)
        }

        addExpandableSection("Alat") { body ->
            addSwitchRow(body, "Toolbar", KeyboardPrefs.TOOLBAR, false)
            addDivider(body)
            addSwitchRow(body, "Clipboard", KeyboardPrefs.CLIPBOARD, false)
            addDivider(body)
            addSwitchRow(body, "Emoji", KeyboardPrefs.EMOJI, false)
            addDivider(body)
            addSwitchRow(body, "Baris angka", KeyboardPrefs.NUMBER_ROW, false)
        }

        addExpandableSection("Data") { body ->
            addButtonRow(body,
                "Ekspor pengaturan" to { exportSettings() },
                "Impor pengaturan" to { importSettings() }
            )
            body.addView(View(this), LinearLayout.LayoutParams(1, dp(8)))
            addButtonRow(body,
                "Reset pengaturan" to {
                    prefs.edit().clear().apply()
                    applyAppTheme()
                    buildScreen()
                    Toast.makeText(this, "Pengaturan direset", Toast.LENGTH_SHORT).show()
                }
            )
        }

    }

    private fun addThemeQuickPresets(parent: LinearLayout) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val current = prefs.getString(KeyboardPrefs.THEME, KeyboardPrefs.DEFAULT_THEME) ?: KeyboardPrefs.DEFAULT_THEME
        val presets = listOf(
            "Classic" to "Classic Light",
            "Liquid Glass" to "Liquid Glass",
            "Transparent" to "Transparent"
        )
        presets.forEachIndexed { index, preset ->
            val selected = when (preset.first) {
                "Classic" -> current.startsWith("Classic")
                else -> current == preset.second ||
                    (preset.first == "Liquid Glass" && current == "Liquid Glass Light") ||
                    (preset.first == "Transparent" && current == "Transparent Light")
            }
            val chip = TextView(this).apply {
                text = preset.first
                textSize = 12f
                gravity = Gravity.CENTER
                setTypeface(typeface, if (selected) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(if (selected) Color.WHITE else mainTextColor)
                background = rounded(
                    if (selected) accentColor else surfaceColor,
                    15,
                    if (selected) accentColor else dividerColor
                )
                setPadding(dp(8), dp(8), dp(8), dp(8))
                setOnClickListener {
                    prefs.edit().putString(KeyboardPrefs.THEME, preset.second).apply()
                    preview?.refresh()
                    buildScreen()
                }
            }
            row.addView(chip, LinearLayout.LayoutParams(0, dp(40), 1f).apply {
                if (index > 0) leftMargin = dp(7)
            })
        }
        parent.addView(row)
    }

    private fun addThemeModeSelector() {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val current = prefs.getString(KeyboardPrefs.THEME_MODE, "System") ?: "System"
        val options = listOf("System" to "Sistem", "Light" to "Terang", "Dark" to "Gelap")
        options.forEachIndexed { index, option ->
            val selected = current == option.first
            val chip = TextView(this).apply {
                text = option.second
                textSize = 13f
                gravity = Gravity.CENTER
                setTypeface(typeface, if (selected) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(if (selected) Color.WHITE else mainTextColor)
                background = rounded(
                    if (selected) accentColor else surfaceColor,
                    18,
                    if (selected) accentColor else dividerColor
                )
                setPadding(dp(14), dp(9), dp(14), dp(9))
                setOnClickListener {
                    prefs.edit().putString(KeyboardPrefs.THEME_MODE, option.first).apply()
                    applyAppTheme()
                    buildScreen()
                }
            }
            row.addView(
                chip,
                LinearLayout.LayoutParams(0, dp(40), 1f).apply {
                    if (index > 0) leftMargin = dp(7)
                }
            )
        }
        root.addView(row)
    }

    private fun addExpandableSection(
        title: String,
        initiallyExpanded: Boolean = false,
        content: (LinearLayout) -> Unit
    ) {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52)
            setPadding(dp(2), dp(4), dp(2), dp(4))
        }
        val titleView = label(title, 16, mainTextColor, true)
        header.addView(titleView, LinearLayout.LayoutParams(0, dp(42), 1f))
        val indicator = label(if (initiallyExpanded) "−" else "+", 22, mutedTextColor, false)
        indicator.gravity = Gravity.CENTER
        header.addView(indicator, LinearLayout.LayoutParams(dp(34), dp(42)))
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(2), dp(2), dp(2), dp(12))
            visibility = if (initiallyExpanded) View.VISIBLE else View.GONE
        }
        content(body)
        header.setOnClickListener {
            val expand = body.visibility != View.VISIBLE
            body.visibility = if (expand) View.VISIBLE else View.GONE
            indicator.text = if (expand) "−" else "+"
        }
        root.addView(header)
        root.addView(body)
        addDivider(root)
    }

    private fun addSelectRow(
        parent: LinearLayout,
        title: String,
        options: List<String>,
        key: String,
        default: String
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(50)
            setPadding(dp(2), dp(3), 0, dp(3))
        }
        row.addView(
            label(title, 14, mainTextColor, false),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        val spinner = Spinner(this).apply {
            backgroundTintList = ColorStateList.valueOf(accentColor)
            setPopupBackgroundDrawable(rounded(surfaceColor, 12, dividerColor))
        }
        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            options
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View =
                TextView(this@MainActivity).apply {
                    text = options[position]
                    textSize = 13f
                    gravity = Gravity.CENTER_VERTICAL or Gravity.END
                    setTextColor(mainTextColor)
                    setPadding(dp(4), 0, dp(8), 0)
                    maxLines = 1
                }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup?): View =
                TextView(this@MainActivity).apply {
                    text = options[position]
                    textSize = 14f
                    gravity = Gravity.CENTER_VERTICAL
                    setTextColor(mainTextColor)
                    setBackgroundColor(surfaceColor)
                    setPadding(dp(14), dp(12), dp(14), dp(12))
                }
        }
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        val selected = prefs.getString(key, default) ?: default
        spinner.setSelection(options.indexOf(selected).coerceAtLeast(0))
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                prefs.edit().putString(key, options[position]).apply()
                preview?.refresh()
                if (key == KeyboardPrefs.THEME_MODE) {
                    applyAppTheme()
                    buildScreen()
                }
            }
        }
        row.addView(spinner, LinearLayout.LayoutParams(dp(164), dp(46)))
        parent.addView(row)
    }

    private fun addSliderRow(
        parent: LinearLayout,
        title: String,
        key: String,
        minValue: Int,
        maxValue: Int,
        default: Int,
        suffix: String
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(2), dp(7), dp(2), dp(7))
        }
        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        heading.addView(
            label(title, 14, mainTextColor, false),
            LinearLayout.LayoutParams(0, dp(26), 1f)
        )
        val current = prefs.getInt(key, default).coerceIn(minValue, maxValue)
        val valueLabel = label(current.toString() + suffix, 12, mutedTextColor, false)
        heading.addView(valueLabel)
        row.addView(heading)

        val seek = SeekBar(this).apply {
            max = maxValue - minValue
            progress = current - minValue
            progressTintList = ColorStateList.valueOf(accentColor)
            thumbTintList = ColorStateList.valueOf(accentColor)
            progressBackgroundTintList = ColorStateList.valueOf(dividerColor)
        }
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = minValue + progress
                valueLabel.text = value.toString() + suffix
                prefs.edit().putInt(key, value).apply()
                preview?.refresh()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })
        row.addView(seek)
        parent.addView(row)
    }

    private fun addSwitchRow(
        parent: LinearLayout,
        title: String,
        key: String,
        default: Boolean
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(48)
            setPadding(dp(2), dp(2), dp(2), dp(2))
        }
        row.addView(
            label(title, 14, mainTextColor, false),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        val toggle = Switch(this).apply {
            isChecked = prefs.getBoolean(key, default)
            thumbTintList = ColorStateList.valueOf(if (isChecked) accentColor else mutedTextColor)
            trackTintList = ColorStateList.valueOf(dividerColor)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean(key, checked).apply()
                thumbTintList = ColorStateList.valueOf(if (checked) accentColor else mutedTextColor)
                preview?.refresh()
            }
        }
        row.addView(toggle)
        row.setOnClickListener { toggle.isChecked = !toggle.isChecked }
        parent.addView(row)
    }

    private fun addButtonRow(parent: LinearLayout, vararg actions: Pair<String, () -> Unit>) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        actions.forEachIndexed { index, action ->
            val primary = index == 0 && actions.size == 2
            val button = Button(this).apply {
                text = action.first
                isAllCaps = false
                textSize = 13f
                setTextColor(if (primary) Color.WHITE else mainTextColor)
                background = rounded(
                    if (primary) accentColor else surfaceColor,
                    14,
                    if (primary) accentColor else dividerColor
                )
                minHeight = dp(44)
                setPadding(dp(8), 0, dp(8), 0)
                setOnClickListener { action.second.invoke() }
            }
            row.addView(
                button,
                LinearLayout.LayoutParams(0, dp(46), 1f).apply {
                    if (index > 0) leftMargin = dp(8)
                }
            )
        }
        parent.addView(row, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(50)
        ))
    }

    private fun chooseBackgroundImage() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST_BACKGROUND_IMAGE)
    }

    private fun exportSettings() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
            putExtra(Intent.EXTRA_TITLE, "tein-keyboard-settings.json")
        }
        startActivityForResult(intent, REQUEST_EXPORT_SETTINGS)
    }

    private fun importSettings() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST_IMPORT_SETTINGS)
    }

    private fun addDivider(parent: LinearLayout) {
        val line = View(this).apply { setBackgroundColor(dividerColor) }
        parent.addView(line, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(1)
        ))
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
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
