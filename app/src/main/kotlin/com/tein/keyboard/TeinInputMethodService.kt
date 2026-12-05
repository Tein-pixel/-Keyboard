package com.tein.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.content.SharedPreferences
import android.media.AudioManager
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.inputmethodservice.InputMethodService

class TeinInputMethodService : InputMethodService(),
    SharedPreferences.OnSharedPreferenceChangeListener {

    private var keyboardView: KeyboardSurfaceView? = null
    private lateinit var clipboardManager: ClipboardManager
    private lateinit var audioManager: AudioManager
    private var secureField = false
    private var clipboardListenerRegistered = false

    private val clipboardListener = ClipboardManager.OnPrimaryClipChangedListener {
        captureClipboardIfAllowed()
    }

    override fun onCreate() {
        super.onCreate()
        window?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        KeyboardPrefs.prefs(this).registerOnSharedPreferenceChangeListener(this)
        syncClipboardListener()
    }

    override fun onCreateInputView(): View {
        val view = KeyboardSurfaceView(this)
        keyboardView = view
        view.onKeyAction = ::handleKeyAction
        view.setPrivacyMode(secureField)
        view.setClipboardItems(if (secureField) emptyList() else ClipboardStore.all(this))
        view.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            (KeyboardPrefs.heightDp(this) * resources.displayMetrics.density).toInt()
        )
        return view
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        secureField = isPasswordInput(attribute)
        keyboardView?.setPrivacyMode(secureField)
        syncClipboardListener()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        keyboardView?.setPrivacyMode(secureField)
        keyboardView?.setShifted(true)
        keyboardView?.setClipboardItems(if (secureField) emptyList() else ClipboardStore.all(this))
        keyboardView?.updateHeight()
        syncClipboardListener()
    }

    override fun onDestroy() {
        KeyboardPrefs.prefs(this).unregisterOnSharedPreferenceChangeListener(this)
        setClipboardListenerEnabled(false)
        keyboardView = null
        super.onDestroy()
    }

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
        keyboardView?.refresh()
        keyboardView?.updateHeight()
        if (key == KeyboardPrefs.CLIPBOARD) syncClipboardListener()
        if (key == KeyboardPrefs.CLIPBOARD || key == KeyboardPrefs.THEME) {
            keyboardView?.setClipboardItems(if (secureField) emptyList() else ClipboardStore.all(this))
        }
    }

    private fun isPasswordInput(info: EditorInfo?): Boolean {
        if (info == null) return false
        val inputType = info.inputType
        val inputClass = inputType and EditorInfo.TYPE_MASK_CLASS
        val variation = inputType and EditorInfo.TYPE_MASK_VARIATION

        return when (inputClass) {
            EditorInfo.TYPE_CLASS_TEXT ->
                variation == EditorInfo.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == EditorInfo.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == EditorInfo.TYPE_TEXT_VARIATION_WEB_PASSWORD
            EditorInfo.TYPE_CLASS_NUMBER ->
                variation == EditorInfo.TYPE_NUMBER_VARIATION_PASSWORD
            else -> false
        }
    }

    private fun setClipboardListenerEnabled(enabled: Boolean) {
        if (enabled && !clipboardListenerRegistered) {
            clipboardManager.addPrimaryClipChangedListener(clipboardListener)
            clipboardListenerRegistered = true
        } else if (!enabled && clipboardListenerRegistered) {
            clipboardManager.removePrimaryClipChangedListener(clipboardListener)
            clipboardListenerRegistered = false
        }
    }

    private fun syncClipboardListener() {
        val enabled = KeyboardPrefs.bool(this, KeyboardPrefs.CLIPBOARD, false) && !secureField
        setClipboardListenerEnabled(enabled)
    }

    private fun captureClipboardIfAllowed() {
        if (secureField || !KeyboardPrefs.bool(this, KeyboardPrefs.CLIPBOARD, false)) return
        val clip: ClipData = clipboardManager.primaryClip ?: return
        if (clip.itemCount <= 0) return
        val text = clip.getItemAt(0).coerceToText(this)?.toString() ?: return
        ClipboardStore.add(this, text)
        keyboardView?.setClipboardItems(ClipboardStore.all(this))
    }

    private fun handleKeyAction(action: String, value: String) {
        val connection: InputConnection = currentInputConnection ?: return
        performOptionalFeedback()

        when (action) {
            "CHAR" -> {
                connection.commitText(value, 1)
                if (value.length == 1 && value[0].isLetter()) keyboardView?.setShifted(false)
            }
            "SPACE" -> connection.commitText(" ", 1)
            "DELETE" -> {
                try {
                    connection.deleteSurroundingTextInCodePoints(1, 0)
                } catch (_: Exception) {
                    connection.deleteSurroundingText(1, 0)
                }
            }
            "ENTER" -> performEnter(connection)
            "CLIPBOARD" -> {
                if (!secureField && KeyboardPrefs.bool(this, KeyboardPrefs.CLIPBOARD, false)) {
                    keyboardView?.toggleClipboard(ClipboardStore.all(this))
                }
            }
            "EMOJI" -> keyboardView?.toggleEmoji()
            "PASTE" -> connection.commitText(value, 1)
            "CLEAR_CLIPBOARD" -> {
                ClipboardStore.clear(this)
                keyboardView?.setClipboardItems(emptyList())
                keyboardView?.toggleClipboard(emptyList())
            }
            "SETTINGS" -> {
                startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            "NEXT" -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) switchToNextInputMethod(false)
            }
        }
    }

    private fun performEnter(connection: InputConnection) {
        val info = currentInputEditorInfo
        val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        val noEnterAction = info?.imeOptions?.and(EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        if (!noEnterAction && action != EditorInfo.IME_ACTION_NONE &&
            action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            connection.performEditorAction(action)
        } else {
            connection.commitText("\n", 1)
        }
    }

    private fun performOptionalFeedback() {
        if (KeyboardPrefs.bool(this, KeyboardPrefs.VIBRATION, false)) {
            keyboardView?.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        }
        if (KeyboardPrefs.bool(this, KeyboardPrefs.SOUND, false)) {
            audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD)
        }
    }
}
