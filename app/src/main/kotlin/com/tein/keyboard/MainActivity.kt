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
import android.view.inputmethod.InputMethodManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import android.text.Editable
import android.text.TextWatcher

class MainActivity : Activity() {
    private val prefs by lazy { KeyboardPrefs.prefs(this) }
    private var preview: KeyboardSurfaceView? = null

    private lateinit var shell: LinearLayout
    private lateinit var pageContent: LinearLayout
    private lateinit var bottomNav: LinearLayout
    private lateinit var themeGrid: LinearLayout
    private lateinit var themeCategoryRow: LinearLayout

    private var activeTab = "keyboard"
    private var themeQuery = ""
    private var themeCategory = "Semua"

    private var isDark = false
    private var pageColor = Color.rgb(11, 14, 21)
    private var cardColor = Color.rgb(21, 27, 38)
    private var raisedColor = Color.rgb(29, 37, 51)
    private var mainTextColor = Color.rgb(241, 245, 252)
    private var mutedTextColor = Color.rgb(145, 158, 178)
    private var accentColor = Color.rgb(126, 177, 255)
    private var accentSoft = Color.rgb(36, 59, 90)
    private var dividerColor = Color.rgb(45, 56, 73)

    companion object {
        private const val REQUEST_BACKGROUND_IMAGE = 2101
        private const val REQUEST_EXPORT_SETTINGS = 2102
        private const val REQUEST_IMPORT_SETTINGS = 2103
        private const val PREF_V5_MIGRATED = "v5_migrated"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        migrateV5Defaults()
        applyAppTheme()
        buildShell()
        renderTab(activeTab)
    }

    override fun onResume() {
        super.onResume()
        preview?.refresh()
    }

    private fun migrateV5Defaults() {
        if (prefs.getBoolean(PREF_V5_MIGRATED, false)) return
        val oldTheme = prefs.getString(KeyboardPrefs.THEME, null)
        val editor = prefs.edit()
        if (oldTheme == null || oldTheme == "Classic Light" || oldTheme == "Classic Dark") {
            editor.putString(KeyboardPrefs.THEME, "Liquid Glass")
        }
        if (!prefs.contains(KeyboardPrefs.TRANSPARENCY)) {
            editor.putInt(KeyboardPrefs.TRANSPARENCY, 24)
        }
        if (!prefs.contains(KeyboardPrefs.TOOLBAR)) {
            editor.putBoolean(KeyboardPrefs.TOOLBAR, true)
        }
        if (!prefs.contains(KeyboardPrefs.SUGGESTIONS)) {
            editor.putBoolean(KeyboardPrefs.SUGGESTIONS, true)
        }
        editor.putBoolean(PREF_V5_MIGRATED, true).apply()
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
            pageColor = Color.rgb(10, 13, 20)
            cardColor = Color.rgb(20, 26, 37)
            raisedColor = Color.rgb(27, 36, 51)
            mainTextColor = Color.rgb(241, 245, 252)
            mutedTextColor = Color.rgb(143, 157, 178)
            accentColor = Color.rgb(130, 181, 255)
            accentSoft = Color.rgb(35, 58, 90)
            dividerColor = Color.rgb(43, 55, 73)
        } else {
            pageColor = Color.rgb(244, 247, 252)
            cardColor = Color.WHITE
            raisedColor = Color.rgb(233, 239, 248)
            mainTextColor = Color.rgb(25, 34, 48)
            mutedTextColor = Color.rgb(103, 117, 137)
            accentColor = Color.rgb(53, 116, 207)
            accentSoft = Color.rgb(222, 235, 255)
            dividerColor = Color.rgb(221, 228, 238)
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

    private fun buildShell() {
        shell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(pageColor)
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_NEVER
            setBackgroundColor(pageColor)
        }
        pageContent = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(24))
        }
        scroll.addView(pageContent)
        shell.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(7), dp(10), dp(9))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(cardColor, pageColor)
            ).apply { setStroke(dp(1), dividerColor) }
        }
        shell.addView(bottomNav, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(66)
        ))

        setContentView(shell)
        renderBottomNav()
    }

    private fun renderTab(tab: String) {
        activeTab = tab
        pageContent.removeAllViews()
        preview = null
        when (tab) {
            "themes" -> buildThemesPage()
            "settings" -> buildSettingsPage()
            else -> buildKeyboardPage()
        }
        renderBottomNav()
    }

    private fun buildKeyboardPage() {
        addPageHeader("Tein Keyboard", "KEYBOARD V5")

        val hero = makeCard(dp(16))
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val titleStack = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        titleStack.addView(label("Pratinjau langsung", 16, mainTextColor, true))
        val modeLabel = if (isDark) "Gelap" else "Terang"
        val activeTheme = prefs.getString(KeyboardPrefs.THEME, KeyboardPrefs.DEFAULT_THEME)
            ?: KeyboardPrefs.DEFAULT_THEME
        titleStack.addView(label(activeTheme + "  ·  " + modeLabel, 12, mutedTextColor, false))
        header.addView(titleStack, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(tag("V5", accentSoft, accentColor))
        hero.addView(header)

        val keyboardPreview = KeyboardSurfaceView(this).apply {
            setLayoutMode("TEXT")
            setKeyboardLayout(KeyboardPrefs.string(this@MainActivity, KeyboardPrefs.LAYOUT, "QWERTY"))
            setSpacebarLabel("English (US)")
            setShowSwitcher(false)
            setShifted(true)
            setSuggestions(emptyList())
        }
        preview = keyboardPreview
        hero.addView(keyboardPreview, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(174)
        ).apply { topMargin = dp(12) })
        pageContent.addView(hero)

        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        actionRow.addView(actionButton("Aktifkan", true) {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }, LinearLayout.LayoutParams(0, dp(52), 1f))
        actionRow.addView(actionButton("Pilih keyboard", false) {
            val manager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            manager.showInputMethodPicker()
        }, LinearLayout.LayoutParams(0, dp(52), 1f).apply { leftMargin = dp(9) })
        pageContent.addView(actionRow, LinearLayout.LayoutParams(-1, dp(58)).apply {
            topMargin = dp(12)
        })

        val themeCard = makeCard(dp(14)).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isClickable = true
            setOnClickListener { renderTab("themes") }
        }
        val themeIcon = label("◈", 27, accentColor, true).apply {
            gravity = Gravity.CENTER
            background = rounded(accentSoft, 16, dividerColor)
        }
        themeCard.addView(themeIcon, LinearLayout.LayoutParams(dp(48), dp(48)))
        val themeText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, dp(6), 0)
        }
        themeText.addView(label("Galeri tema", 15, mainTextColor, true))
        themeText.addView(label("Lihat preview semua tema keyboard", 12, mutedTextColor, false))
        themeCard.addView(themeText, LinearLayout.LayoutParams(0, -2, 1f))
        themeCard.addView(label("›", 27, mutedTextColor, false))
        pageContent.addView(themeCard, LinearLayout.LayoutParams(-1, dp(76)).apply {
            topMargin = dp(17)
        })

        val note = label("Bersih saat dipakai. Fitur tambahan bisa diaktifkan dari Setelan.", 12, mutedTextColor, false)
        note.setPadding(dp(3), dp(16), dp(3), 0)
        pageContent.addView(note)
    }

    private fun buildThemesPage() {
        addPageHeader("Tema keyboard", "GALERI VISUAL")
        pageContent.addView(label(
            "Pilih tampilan, lalu lihat bentuk keyboard sebelum menerapkannya.",
            13, mutedTextColor, false
        ).apply { setPadding(dp(2), 0, dp(2), dp(13)) })

        val search = EditText(this).apply {
            hint = "Cari tema..."
            textSize = 14f
            setSingleLine(true)
            setTextColor(mainTextColor)
            setHintTextColor(mutedTextColor)
            background = rounded(cardColor, 15, dividerColor)
            setPadding(dp(14), 0, dp(14), 0)
        }
        pageContent.addView(search, LinearLayout.LayoutParams(-1, dp(48)))
        search.setText(themeQuery)

        themeCategoryRow = horizontalRow()
        renderThemeCategories()
        val horizontal = android.widget.HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(themeCategoryRow)
        }
        pageContent.addView(horizontal, LinearLayout.LayoutParams(-1, dp(48)).apply {
            topMargin = dp(8)
        })

        themeGrid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        pageContent.addView(themeGrid, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(8)
        })
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                themeQuery = s?.toString().orEmpty()
                updateThemeGrid()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        updateThemeGrid()
    }

    private fun renderThemeCategories() {
        if (!::themeCategoryRow.isInitialized) return
        themeCategoryRow.removeAllViews()
        listOf("Semua", "Glass", "Gelap", "Terang", "Warna").forEach { category ->
            themeCategoryRow.addView(
                categoryChip(category, themeCategory == category) {
                    themeCategory = category
                    updateThemeGrid()
                },
                LinearLayout.LayoutParams(-2, dp(38)).apply { rightMargin = dp(7) }
            )
        }
    }

    private fun updateThemeGrid() {
        if (!::themeGrid.isInitialized) return
        renderThemeCategories()
        themeGrid.removeAllViews()
        val query = themeQuery.trim().lowercase()
        val names = ThemePalettes.names.filter { name ->
            val palette = ThemePalettes.get(name)
            val argb = palette.background
            val r = Color.red(argb)
            val g = Color.green(argb)
            val b = Color.blue(argb)
            val luminance = (r * 299 + g * 587 + b * 114) / 1000
            val categoryMatch = when (themeCategory) {
                "Glass" -> palette.glass
                "Gelap" -> luminance < 88 && !palette.glass
                "Terang" -> luminance > 168
                "Warna" -> !palette.glass && luminance in 88..168
                else -> true
            }
            categoryMatch && name.lowercase().contains(query)
        }

        if (names.isEmpty()) {
            themeGrid.addView(label("Tema tidak ditemukan.", 13, mutedTextColor, false).apply {
                setPadding(dp(8), dp(18), dp(8), dp(18))
            })
            return
        }

        names.chunked(2).forEach { rowNames ->
            val row = horizontalRow()
            rowNames.forEachIndexed { index, name ->
                row.addView(themeCard(name), LinearLayout.LayoutParams(0, -2, 1f).apply {
                    if (index == 1) leftMargin = dp(9)
                })
            }
            if (rowNames.size == 1) {
                row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f).apply {
                    leftMargin = dp(9)
                })
            }
            themeGrid.addView(row, LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(10)
            })
        }
    }

    private fun themeCard(name: String): View {
        val selectedName = prefs.getString(KeyboardPrefs.THEME, KeyboardPrefs.DEFAULT_THEME)
            ?: KeyboardPrefs.DEFAULT_THEME
        val selected = selectedName == name

        val card = makeCard(dp(8)).apply {
            isClickable = true
            setOnClickListener {
                prefs.edit().putString(KeyboardPrefs.THEME, name).apply()
                preview?.refresh()
                Toast.makeText(this@MainActivity, name + " diterapkan", Toast.LENGTH_SHORT).show()
                updateThemeGrid()
            }
        }

        val miniPreview = KeyboardSurfaceView(this).apply {
            setPreviewTheme(name)
            setLayoutMode("TEXT")
            setKeyboardLayout("QWERTY")
            setSpacebarLabel("English")
            setShowSwitcher(false)
            setShifted(true)
            setSuggestions(emptyList())
        }
        card.addView(miniPreview, LinearLayout.LayoutParams(-1, dp(98)))

        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), dp(8), dp(2), dp(1))
        }
        titleRow.addView(label(name, 12, mainTextColor, true), LinearLayout.LayoutParams(0, -2, 1f))
        if (selected) titleRow.addView(tag("AKTIF", accentSoft, accentColor))
        card.addView(titleRow)
        card.addView(label(
            if (selected) "Sedang digunakan" else "Ketuk untuk memilih",
            10, mutedTextColor, false
        ).apply { setPadding(dp(2), dp(2), dp(2), dp(3)) })
        return card
    }

    private fun buildSettingsPage() {
        addPageHeader("Setelan", "KONTROL KEYBOARD")

        addExpandableSection("Tampilan", true) { body ->
            addModeSelector(body)
            addDivider(body)
            addSelectRow(body, "Bentuk tombol", listOf("Rounded", "Squircle", "Pill", "Square", "Flat"), KeyboardPrefs.SHAPE, "Rounded")
            addDivider(body)
            addSelectRow(body, "Gaya tombol", listOf("Filled", "Glass", "Outline", "Minimal", "Raised", "Metal", "Gradient"), KeyboardPrefs.KEY_STYLE, "Filled")
            addDivider(body)
            addSelectRow(body, "Font", listOf("System", "Rounded", "Serif", "Monospace", "Bold"), KeyboardPrefs.KEY_FONT, "System")
            addDivider(body)
            addSliderRow(body, "Tinggi keyboard", KeyboardPrefs.HEIGHT, 190, 330, 248, " dp")
            addDivider(body)
            addSliderRow(body, "Lebar keyboard", KeyboardPrefs.WIDTH_SCALE, 65, 100, 100, "%")
            addDivider(body)
            addSliderRow(body, "Transparansi", KeyboardPrefs.TRANSPARENCY, 0, 75, 24, "%")
            addDivider(body)
            addSliderRow(body, "Ukuran huruf", KeyboardPrefs.TEXT_SIZE, 12, 24, 18, " sp")
            addDivider(body)
            addSliderRow(body, "Jarak tombol", KeyboardPrefs.KEY_GAP, 2, 10, 5, " dp")
            addDivider(body)
            addSliderRow(body, "Radius tombol", KeyboardPrefs.KEY_RADIUS, 4, 20, 13, " dp")
            addButtonRow(body,
                "Pilih latar" to { chooseBackgroundImage() },
                "Hapus latar" to {
                    prefs.edit().remove(KeyboardPrefs.BACKGROUND_IMAGE).apply()
                    preview?.refresh()
                }
            )
        }

        addExpandableSection("Layout", false) { body ->
            addSelectRow(body, "Susunan huruf", listOf("QWERTY", "AZERTY", "QWERTZ", "DVORAK", "COLEMAK"), KeyboardPrefs.LAYOUT, "QWERTY")
            addDivider(body)
            addSelectRow(body, "Mode satu tangan", listOf("Off", "Left", "Right"), KeyboardPrefs.ONE_HANDED, "Off")
            addDivider(body)
            addSwitchRow(body, "Baris angka", KeyboardPrefs.NUMBER_ROW, false)
        }

        addExpandableSection("Mengetik", false) { body ->
            addSwitchRow(body, "Kapital otomatis", KeyboardPrefs.AUTO_CAPITALIZATION, true)
            addDivider(body)
            addSwitchRow(body, "Saran kata", KeyboardPrefs.SUGGESTIONS, true)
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
            addSwitchRow(body, "Geser untuk hapus kata", KeyboardPrefs.DELETE_WORD_GESTURE, false)
            addDivider(body)
            addSwitchRow(body, "Animasi tombol", KeyboardPrefs.ANIMATIONS, true)
            addDivider(body)
            addSliderRow(body, "Kecepatan animasi", KeyboardPrefs.ANIMATION_SPEED, 60, 240, 100, " ms")
        }

        addExpandableSection("Alat", false) { body ->
            addSwitchRow(body, "Toolbar keyboard", KeyboardPrefs.TOOLBAR, true)
            addDivider(body)
            addSwitchRow(body, "Clipboard", KeyboardPrefs.CLIPBOARD, false)
            addDivider(body)
            addSwitchRow(body, "Emoji", KeyboardPrefs.EMOJI, false)
            addDivider(body)
            addSwitchRow(body, "Getaran", KeyboardPrefs.VIBRATION, false)
            addDivider(body)
            addSwitchRow(body, "Suara tombol", KeyboardPrefs.SOUND, false)
        }

        addExpandableSection("Data", false) { body ->
            addButtonRow(body,
                "Ekspor pengaturan" to { exportSettings() },
                "Impor pengaturan" to { importSettings() }
            )
            addSpace(body, 8)
            addButtonRow(body,
                "Reset pengaturan" to {
                    prefs.edit().clear().apply()
                    prefs.edit().putBoolean(PREF_V5_MIGRATED, true)
                        .putString(KeyboardPrefs.THEME, KeyboardPrefs.DEFAULT_THEME)
                        .putInt(KeyboardPrefs.TRANSPARENCY, 24)
                        .putBoolean(KeyboardPrefs.TOOLBAR, true)
                        .putBoolean(KeyboardPrefs.SUGGESTIONS, true)
                        .apply()
                    applyAppTheme()
                    renderTab("settings")
                    Toast.makeText(this, "Pengaturan direset", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    private fun addPageHeader(title: String, eyebrow: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val stack = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, dp(15))
        }
        stack.addView(label(eyebrow, 10, accentColor, true))
        stack.addView(label(title, 25, mainTextColor, true).apply {
            setPadding(0, dp(3), 0, 0)
        })
        row.addView(stack, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(tag("V5", accentSoft, accentColor))
        pageContent.addView(row)
    }

    private fun renderBottomNav() {
        if (!::bottomNav.isInitialized) return
        bottomNav.removeAllViews()
        val items = listOf(
            Triple("keyboard", "⌨", "Keyboard"),
            Triple("themes", "◈", "Tema"),
            Triple("settings", "⚙", "Setelan")
        )
        items.forEach { item ->
            val selected = activeTab == item.first
            val tab = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                background = rounded(
                    if (selected) accentSoft else Color.TRANSPARENT,
                    16,
                    if (selected) accentSoft else Color.TRANSPARENT
                )
                setOnClickListener { renderTab(item.first) }
            }
            tab.addView(label(item.second, 18, if (selected) accentColor else mutedTextColor, true))
            tab.addView(label(item.third, 10, if (selected) mainTextColor else mutedTextColor, selected))
            bottomNav.addView(tab, LinearLayout.LayoutParams(0, dp(50), 1f).apply {
                leftMargin = dp(3)
                rightMargin = dp(3)
            })
        }
    }

    private fun addModeSelector(parent: LinearLayout) {
        val row = horizontalRow()
        val current = prefs.getString(KeyboardPrefs.THEME_MODE, "System") ?: "System"
        listOf("System" to "Sistem", "Light" to "Terang", "Dark" to "Gelap").forEach { option ->
            val selected = current == option.first
            val chip = TextView(this).apply {
                text = option.second
                gravity = Gravity.CENTER
                textSize = 12f
                setTypeface(typeface, if (selected) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(if (selected) accentColor else mainTextColor)
                background = rounded(if (selected) accentSoft else raisedColor, 12,
                    if (selected) accentColor else dividerColor)
                setOnClickListener {
                    prefs.edit().putString(KeyboardPrefs.THEME_MODE, option.first).apply()
                    applyAppTheme()
                    renderTab("settings")
                }
            }
            row.addView(chip, LinearLayout.LayoutParams(0, dp(40), 1f).apply {
                if (row.childCount > 0) leftMargin = dp(7)
            })
        }
        parent.addView(row)
    }

    private fun addExpandableSection(
        title: String,
        initiallyExpanded: Boolean = false,
        content: (LinearLayout) -> Unit
    ) {
        val card = makeCard(dp(13))
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(38)
        }
        header.addView(label(title, 15, mainTextColor, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        val indicator = label(if (initiallyExpanded) "−" else "+", 22, mutedTextColor, false)
        header.addView(indicator)
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = if (initiallyExpanded) View.VISIBLE else View.GONE
            setPadding(0, dp(8), 0, 0)
        }
        content(body)
        header.setOnClickListener {
            val expand = body.visibility != View.VISIBLE
            body.visibility = if (expand) View.VISIBLE else View.GONE
            indicator.text = if (expand) "−" else "+"
        }
        card.addView(header)
        card.addView(body)
        pageContent.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(10)
        })
    }

    private fun addSelectRow(
        parent: LinearLayout,
        title: String,
        options: List<String>,
        key: String,
        default: String
    ) {
        val row = horizontalRow().apply {
            minimumHeight = dp(48)
        }
        row.addView(label(title, 13, mainTextColor, false),
            LinearLayout.LayoutParams(0, -2, 1f))
        val spinner = Spinner(this).apply {
            backgroundTintList = ColorStateList.valueOf(accentColor)
            setPopupBackgroundDrawable(rounded(cardColor, 12, dividerColor))
        }
        val adapter = object : ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_item, options
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View =
                TextView(this@MainActivity).apply {
                    text = options[position]
                    textSize = 12f
                    gravity = Gravity.CENTER_VERTICAL or Gravity.END
                    setTextColor(mainTextColor)
                    setPadding(dp(4), 0, dp(8), 0)
                    maxLines = 1
                }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View =
                TextView(this@MainActivity).apply {
                    text = options[position]
                    textSize = 14f
                    gravity = Gravity.CENTER_VERTICAL
                    setTextColor(mainTextColor)
                    setBackgroundColor(cardColor)
                    setPadding(dp(14), dp(12), dp(14), dp(12))
                }
        }
        spinner.adapter = adapter
        val selected = prefs.getString(key, default) ?: default
        spinner.setSelection(options.indexOf(selected).coerceAtLeast(0))
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                prefs.edit().putString(key, options[position]).apply()
                preview?.refresh()
            }
        }
        row.addView(spinner, LinearLayout.LayoutParams(dp(156), dp(44)))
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
            setPadding(0, dp(6), 0, dp(7))
        }
        val heading = horizontalRow().apply { gravity = Gravity.CENTER_VERTICAL }
        heading.addView(label(title, 13, mainTextColor, false),
            LinearLayout.LayoutParams(0, dp(26), 1f))
        val current = prefs.getInt(key, default).coerceIn(minValue, maxValue)
        val valueLabel = label("$current$suffix", 11, mutedTextColor, false)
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
                valueLabel.text = "$value$suffix"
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
        val row = horizontalRow().apply {
            minimumHeight = dp(47)
        }
        row.addView(label(title, 13, mainTextColor, false),
            LinearLayout.LayoutParams(0, -2, 1f))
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
        val row = horizontalRow()
        actions.forEachIndexed { index, action ->
            row.addView(actionButton(action.first, index == 0 && actions.size > 1, action.second),
                LinearLayout.LayoutParams(0, dp(44), 1f).apply {
                    if (index > 0) leftMargin = dp(8)
                })
        }
        parent.addView(row, LinearLayout.LayoutParams(-1, dp(50)))
    }

    private fun actionButton(text: String, primary: Boolean, onClick: () -> Unit): TextView =
        TextView(this).apply {
            this.text = text
            textSize = 13f
            gravity = Gravity.CENTER
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(if (primary) Color.rgb(10, 24, 43) else mainTextColor)
            background = rounded(
                if (primary) accentColor else raisedColor,
                16,
                if (primary) accentColor else dividerColor
            )
            isClickable = true
            setOnClickListener { onClick() }
        }

    private fun categoryChip(text: String, selected: Boolean, onClick: () -> Unit): TextView =
        TextView(this).apply {
            this.text = text
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(dp(13), 0, dp(13), 0)
            setTextColor(if (selected) accentColor else mainTextColor)
            background = rounded(
                if (selected) accentSoft else cardColor,
                13,
                if (selected) accentColor else dividerColor
            )
            setOnClickListener { onClick() }
        }

    private fun tag(text: String, fill: Int, color: Int): TextView =
        TextView(this).apply {
            this.text = text
            textSize = 10f
            setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(color)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = rounded(fill, 12, fill)
        }

    private fun makeCard(padding: Int): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(padding, padding, padding, padding)
        background = rounded(cardColor, 20, dividerColor)
    }

    private fun horizontalRow(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    private fun label(text: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            includeFontPadding = true
        }

    private fun addDivider(parent: LinearLayout) {
        parent.addView(View(this).apply { setBackgroundColor(dividerColor) },
            LinearLayout.LayoutParams(-1, dp(1)).apply {
                topMargin = dp(3)
                bottomMargin = dp(3)
            })
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return

        when (requestCode) {
            REQUEST_BACKGROUND_IMAGE -> {
                try {
                    val flags = (data.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) or
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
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
                        migrateV5Defaults()
                        applyAppTheme()
                        renderTab(activeTab)
                        Toast.makeText(this, "Pengaturan dipulihkan", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "File pengaturan tidak valid", Toast.LENGTH_LONG).show()
                    }
                } catch (_: Exception) {
                    Toast.makeText(this, "Impor gagal", Toast.LENGTH_LONG).show()
                }
            }
        }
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
