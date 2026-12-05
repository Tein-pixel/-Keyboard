package com.tein.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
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

    private val page = Color.rgb(10, 14, 24)
    private val groupColor = Color.rgb(20, 27, 42)
    private val mainText = Color.rgb(241, 245, 255)
    private val mutedText = Color.rgb(154, 168, 193)
    private val accent = Color.rgb(133, 168, 255)
    private val separator = Color.rgb(43, 54, 75)

    companion object {
        private const val REQUEST_BACKGROUND_IMAGE = 2101
        private const val REQUEST_EXPORT_SETTINGS = 2102
        private const val REQUEST_IMPORT_SETTINGS = 2103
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
                    Toast.makeText(this, "Latar gambar diterapkan", Toast.LENGTH_SHORT).show()
                } catch (_: SecurityException) {
                    Toast.makeText(this, "Izin membaca gambar tidak dapat disimpan", Toast.LENGTH_LONG).show()
                }
            }
            REQUEST_EXPORT_SETTINGS -> {
                try {
                    contentResolver.openOutputStream(uri)?.use { output ->
                        output.write(SettingsBackup.export(this).toByteArray(Charsets.UTF_8))
                    } ?: throw IllegalStateException("Output stream unavailable")
                    Toast.makeText(this, "Pengaturan berhasil diekspor", Toast.LENGTH_SHORT).show()
                } catch (_: Exception) {
                    Toast.makeText(this, "Gagal mengekspor pengaturan", Toast.LENGTH_LONG).show()
                }
            }
            REQUEST_IMPORT_SETTINGS -> {
                try {
                    val json = contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: throw IllegalStateException("Input stream unavailable")
                    if (SettingsBackup.import(this, json)) {
                        Toast.makeText(this, "Pengaturan berhasil dipulihkan", Toast.LENGTH_SHORT).show()
                        buildScreen()
                    } else {
                        Toast.makeText(this, "File pengaturan tidak cocok atau rusak", Toast.LENGTH_LONG).show()
                    }
                } catch (_: Exception) {
                    Toast.makeText(this, "Gagal membaca file pengaturan", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    override fun onResume() {
        super.onResume()
        preview?.refresh()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply { setBackgroundColor(page) }
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(34))
        }
        scroll.addView(root)
        setContentView(scroll)
        if (Build.VERSION.SDK_INT >= 35) {
            scroll.setOnApplyWindowInsetsListener { _, insets ->
                val bars = insets.getInsets(WindowInsets.Type.systemBars())
                root.setPadding(dp(18), dp(24) + bars.top, dp(18), dp(34) + bars.bottom)
                insets
            }
            scroll.requestApplyInsets()
        }

        addText("TEIN KEYBOARD", 12, accent, true)
        addText("Simple by default. Yours when customized.", 25, mainText, true)
        addText("Native Android keyboard • Android 10+", 13, mutedText, false)
        addSpace(18)

        val previewGroup = group()
        previewGroup.addView(label("LIVE PREVIEW", 11, accent, true))
        val previewView = KeyboardSurfaceView(this).apply {
            setLayoutMode("TEXT")
            setKeyboardLayout(KeyboardPrefs.string(this@MainActivity, KeyboardPrefs.LAYOUT, "QWERTY"))
            setSpacebarLabel("English (US)")
            setShowSwitcher(true)
        }
        preview = previewView
        previewGroup.addView(
            previewView,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(154))
                .apply { topMargin = dp(10) }
        )
        root.addView(previewGroup)
        addSpace(14)

        val setupGroup = group()
        setupGroup.addView(label("Mulai menggunakan", 16, mainText, true))
        setupGroup.addView(label(
            "Aktifkan Tein Keyboard, lalu pilih sebagai metode input.",
            12, mutedText, false
        ))
        setupGroup.addView(actionButton("Aktifkan keyboard") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        })
        setupGroup.addView(actionButton("Pilih keyboard aktif") {
            val manager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            manager.showInputMethodPicker()
        })
        root.addView(setupGroup)

        addSectionTitle("Tampilan")
        val appearance = group()
        addSelectRow(appearance, "Tema", ThemePalettes.names, KeyboardPrefs.THEME, KeyboardPrefs.DEFAULT_THEME)
        addDivider(appearance)
        addSelectRow(appearance, "Mode terang/gelap", listOf("System", "Light", "Dark"), KeyboardPrefs.THEME_MODE, "System")
        addDivider(appearance)
        addSelectRow(appearance, "Bentuk tombol", listOf("Rounded", "Squircle", "Pill", "Square", "Flat"), KeyboardPrefs.SHAPE, "Rounded")
        addDivider(appearance)
        addSelectRow(appearance, "Gaya tombol", listOf("Filled", "Glass", "Outline", "Minimal", "Raised", "Metal", "Gradient"), KeyboardPrefs.KEY_STYLE, "Filled")
        addDivider(appearance)
        addSelectRow(appearance, "Font tombol", listOf("System", "Rounded", "Serif", "Monospace", "Bold"), KeyboardPrefs.KEY_FONT, "System")
        addDivider(appearance)
        addSliderRow(appearance, "Tinggi keyboard", KeyboardPrefs.HEIGHT, 190, 330, 248, " dp")
        addDivider(appearance)
        addSliderRow(appearance, "Lebar keyboard", KeyboardPrefs.WIDTH_SCALE, 65, 100, 100, "%")
        addDivider(appearance)
        addSliderRow(appearance, "Transparansi", KeyboardPrefs.TRANSPARENCY, 0, 90, 0, "%")
        addDivider(appearance)
        addSliderRow(appearance, "Ukuran teks tombol", KeyboardPrefs.TEXT_SIZE, 12, 24, 18, " sp")
        addDivider(appearance)
        addSliderRow(appearance, "Jarak antar tombol", KeyboardPrefs.KEY_GAP, 2, 10, 5, " dp")
        addDivider(appearance)
        addSliderRow(appearance, "Radius tombol", KeyboardPrefs.KEY_RADIUS, 4, 18, 9, " dp")
        root.addView(appearance)

        addSectionTitle("Latar keyboard")
        val backgroundGroup = group()
        backgroundGroup.addView(label(
            "Gunakan gambar dari perangkat sebagai latar. Gambar dipilih melalui pemilih dokumen Android.",
            12, mutedText, false
        ))
        backgroundGroup.addView(actionButton("Pilih gambar latar") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            startActivityForResult(intent, REQUEST_BACKGROUND_IMAGE)
        })
        backgroundGroup.addView(actionButton("Hapus gambar latar") {
            prefs.edit().remove(KeyboardPrefs.BACKGROUND_IMAGE).apply()
            preview?.refresh()
            Toast.makeText(this, "Latar gambar dihapus", Toast.LENGTH_SHORT).show()
        })
        root.addView(backgroundGroup)

        addSectionTitle("Layout dan posisi")
        val layoutGroup = group()
        addSelectRow(layoutGroup, "Layout huruf", listOf("QWERTY", "AZERTY", "QWERTZ", "DVORAK", "COLEMAK"), KeyboardPrefs.LAYOUT, "QWERTY")
        addDivider(layoutGroup)
        addSelectRow(layoutGroup, "Mode satu tangan", listOf("Off", "Left", "Right"), KeyboardPrefs.ONE_HANDED, "Off")
        root.addView(layoutGroup)

        addSectionTitle("Fitur keyboard")
        val features = group()
        addSwitchRow(features, "Toolbar", "Akses ke clipboard, emoji, perpindahan keyboard dan pengaturan.", KeyboardPrefs.TOOLBAR, false)
        addDivider(features)
        addSwitchRow(features, "Clipboard history", "Simpan maksimal 20 teks secara lokal. Mati secara default.", KeyboardPrefs.CLIPBOARD, false)
        addDivider(features)
        addSwitchRow(features, "Panel emoji", "Tampilkan panel emoji saat mengetik.", KeyboardPrefs.EMOJI, false)
        addDivider(features)
        addSwitchRow(features, "Baris angka", "Tampilkan angka di atas huruf.", KeyboardPrefs.NUMBER_ROW, false)
        addDivider(features)
        addSwitchRow(features, "Suggestion bar", "Saran kata offline sederhana untuk Indonesia dan Inggris.", KeyboardPrefs.SUGGESTIONS, true)
        root.addView(features)

        addSectionTitle("Interaksi")
        val interaction = group()
        addSwitchRow(interaction, "Kapitalisasi otomatis", "Huruf awal kalimat mengikuti aturan input aplikasi.", KeyboardPrefs.AUTO_CAPITALIZATION, true)
        addDivider(interaction)
        addSwitchRow(interaction, "Titik otomatis", "Dua spasi berturut-turut menjadi titik dan spasi.", KeyboardPrefs.DOUBLE_SPACE_PERIOD, true)
        addDivider(interaction)
        addSwitchRow(interaction, "Autocorrect offline", "Koreksi typo umum dari daftar lokal; cakupan kata masih terbatas.", KeyboardPrefs.AUTO_CORRECT, true)
        addDivider(interaction)
        addSwitchRow(interaction, "Geser spacebar untuk kursor", "Geser kiri/kanan di tombol spasi untuk memindahkan kursor.", KeyboardPrefs.SPACE_CURSOR, true)
        addDivider(interaction)
        addSwitchRow(interaction, "Long-press aksen", "Tekan lama huruf vokal untuk memilih karakter beraksen.", KeyboardPrefs.LONG_PRESS_PREVIEW, true)
        addDivider(interaction)
        addSwitchRow(interaction, "Repeat backspace", "Tahan tombol hapus untuk menghapus berulang.", KeyboardPrefs.KEY_REPEAT, true)
        addDivider(interaction)
        addSwitchRow(interaction, "Animasi tombol", "Animasi tekan yang ringan.", KeyboardPrefs.ANIMATIONS, true)
        addDivider(interaction)
        addSliderRow(interaction, "Kecepatan animasi", KeyboardPrefs.ANIMATION_SPEED, 60, 240, 100, " ms")
        addDivider(interaction)
        addSwitchRow(interaction, "Getaran tombol", "Gunakan haptic feedback sistem.", KeyboardPrefs.VIBRATION, false)
        addDivider(interaction)
        addSwitchRow(interaction, "Suara tombol", "Gunakan suara tombol sistem.", KeyboardPrefs.SOUND, false)
        root.addView(interaction)

        addSectionTitle("Profil dan backup")
        val backupGroup = group()
        backupGroup.addView(label(
            "Simpan atau pulihkan tema dan preferensi keyboard. Isi clipboard tidak ikut diekspor.",
            12, mutedText, false
        ))
        backupGroup.addView(actionButton("Ekspor pengaturan") {
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                putExtra(Intent.EXTRA_TITLE, "tein-keyboard-settings.json")
            }
            startActivityForResult(intent, REQUEST_EXPORT_SETTINGS)
        })
        backupGroup.addView(actionButton("Impor pengaturan") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivityForResult(intent, REQUEST_IMPORT_SETTINGS)
        })
        root.addView(backupGroup)

        addSpace(18)
        root.addView(actionButton("Reset semua pengaturan") {
            prefs.edit().clear().apply()
            Toast.makeText(this, "Pengaturan dikembalikan ke standar", Toast.LENGTH_SHORT).show()
            buildScreen()
        })
        addSpace(12)
        addText(
            "Privasi: keyboard tidak meminta akses internet. Clipboard hanya aktif setelah kamu menyalakannya dan disembunyikan pada kolom password yang terdeteksi.",
            12, mutedText, false
        )
    }

    private fun group(): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = rounded(groupColor, 20, separator)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

    private fun addSectionTitle(title: String) {
        addSpace(22)
        addText(title.uppercase(), 12, accent, true)
        addSpace(8)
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
            setPadding(dp(6), dp(5), dp(4), dp(5))
            minimumHeight = dp(54)
        }
        row.addView(
            label(title, 14, mainText, true),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        val spinner = Spinner(this)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spinner.adapter = adapter
        val selectedOption = prefs.getString(key, default) ?: default
        spinner.setSelection(options.indexOf(selectedOption).coerceAtLeast(0))
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                prefs.edit().putString(key, options[position]).apply()
                preview?.refresh()
            }
        }
        row.addView(spinner, LinearLayout.LayoutParams(dp(154), dp(48)))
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
            setPadding(dp(6), dp(8), dp(6), dp(8))
        }
        val heading = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        heading.addView(
            label(title, 14, mainText, true),
            LinearLayout.LayoutParams(0, dp(28), 1f)
        )
        val current = prefs.getInt(key, default).coerceIn(minValue, maxValue)
        val valueLabel = label("$current$suffix", 12, accent, true)
        heading.addView(valueLabel)
        row.addView(heading)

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
        description: String,
        key: String,
        default: Boolean
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(9), dp(4), dp(9))
        }
        val textColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        textColumn.addView(label(title, 14, mainText, true))
        textColumn.addView(label(description, 11, mutedText, false))
        row.addView(textColumn)
        val toggle = Switch(this).apply {
            isChecked = prefs.getBoolean(key, default)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean(key, checked).apply()
                preview?.refresh()
            }
        }
        row.addView(toggle)
        parent.addView(row)
    }

    private fun addDivider(parent: LinearLayout) {
        val line = View(this).apply { setBackgroundColor(separator) }
        parent.addView(line, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1)
        ).apply {
            leftMargin = dp(6)
            rightMargin = dp(6)
        })
    }

    private fun actionButton(text: String, action: () -> Unit): Button =
        Button(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            isAllCaps = false
            background = rounded(accent, 18, accent)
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
