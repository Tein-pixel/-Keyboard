package com.tein.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.media.AudioManager
import android.os.Build
import android.text.InputType
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import android.view.inputmethod.InputMethodSubtype
import android.inputmethodservice.InputMethodService

class TeinInputMethodService : InputMethodService(),
    SharedPreferences.OnSharedPreferenceChangeListener {

    private var keyboardView: KeyboardSurfaceView? = null
    private lateinit var clipboardManager: ClipboardManager
    private lateinit var audioManager: AudioManager
    private var secureField = false
    private var inputViewActive = false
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
        keyboardView?.setLayoutMode(resolveLayoutMode(attribute))
        keyboardView?.setSpacebarLabel(resolveLanguageLabel())
        syncClipboardListener()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        inputViewActive = true
        secureField = isPasswordInput(info)
        keyboardView?.setPrivacyMode(secureField)
        keyboardView?.setLayoutMode(resolveLayoutMode(info))
        keyboardView?.setSpacebarLabel(resolveLanguageLabel())
        keyboardView?.setShowSwitcher(shouldOfferSwitchingToNextInputMethod())
        keyboardView?.setClipboardItems(if (secureField) emptyList() else ClipboardStore.all(this))
        keyboardView?.updateHeight()
        updateShiftState(info)
        syncClipboardListener()
    }

    override fun onCurrentInputMethodSubtypeChanged(newSubtype: InputMethodSubtype) {
        super.onCurrentInputMethodSubtypeChanged(newSubtype)
        keyboardView?.setSpacebarLabel(resolveLanguageLabel(newSubtype))
        keyboardView?.setShowSwitcher(shouldOfferSwitchingToNextInputMethod())
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        inputViewActive = false
        syncClipboardListener()
        super.onFinishInputView(finishingInput)
    }

    override fun onDestroy() {
        inputViewActive = false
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

    private fun resolveLayoutMode(info: EditorInfo?): String {
        val inputType = info?.inputType ?: InputType.TYPE_CLASS_TEXT
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION

        return when (inputClass) {
            InputType.TYPE_CLASS_NUMBER -> "NUMBER"
            InputType.TYPE_CLASS_PHONE -> "PHONE"
            InputType.TYPE_CLASS_TEXT -> when (variation) {
                InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS -> "EMAIL"
                InputType.TYPE_TEXT_VARIATION_URI -> "URL"
                else -> "TEXT"
            }
            else -> "TEXT"
        }
    }

    private fun resolveLanguageLabel(
        subtype: InputMethodSubtype? = (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .currentInputMethodSubtype
    ): String {
        val locale = subtype?.locale.orEmpty()
        return when {
            locale.startsWith("id", ignoreCase = true) -> "Indonesia"
            locale.startsWith("en", ignoreCase = true) -> "English (US)"
            locale.isNotBlank() -> locale.replace('_', '-')
            else -> "English (US)"
        }
    }

    private fun updateShiftState(info: EditorInfo?) {
        if (!KeyboardPrefs.bool(this, KeyboardPrefs.AUTO_CAPITALIZATION, true)) {
            keyboardView?.setShifted(false)
            return
        }
        val inputType = info?.inputType ?: return
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        if (inputClass != InputType.TYPE_CLASS_TEXT) {
            keyboardView?.setShifted(false)
            return
        }

        val requestedCaps = inputType and (
            InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS or
                InputType.TYPE_TEXT_FLAG_CAP_WORDS or
                InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            )
        val capsMode = currentInputConnection?.getCursorCapsMode(requestedCaps) ?: 0
        keyboardView?.setShifted(capsMode != 0)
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
        val enabled =
            inputViewActive &&
                !secureField &&
                KeyboardPrefs.bool(this, KeyboardPrefs.CLIPBOARD, false)
        setClipboardListenerEnabled(enabled)
    }

    private fun captureClipboardIfAllowed() {
        if (!inputViewActive || secureField ||
            !KeyboardPrefs.bool(this, KeyboardPrefs.CLIPBOARD, false)
        ) return

        val clip: ClipData = clipboardManager.primaryClip ?: return
        if (clip.itemCount <= 0) return
        val text = clip.getItemAt(0).coerceToText(this)?.toString() ?: return
        ClipboardStore.add(this, text)
        keyboardView?.setClipboardItems(ClipboardStore.all(this))
    }

    private fun handleKeyAction(action: String, value: String) {
        when (action) {
            "SETTINGS" -> {
                startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            }
            "NEXT" -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) switchToNextInputMethod(false)
                return
            }
            "CLEAR_CLIPBOARD" -> {
                ClipboardStore.clear(this)
                keyboardView?.setClipboardItems(emptyList())
                keyboardView?.closeClipboardPanel()
                return
            }
        }

        val connection: InputConnection = currentInputConnection ?: return
        performOptionalFeedback()

        when (action) {
            "CHAR" -> {
                commitText(connection, value)
                updateShiftState(currentInputEditorInfo)
            }
            "SPACE" -> {
                val inputType = currentInputEditorInfo?.inputType ?: InputType.TYPE_CLASS_TEXT
                val isTextField = (inputType and InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT
                val previous = connection.getTextBeforeCursor(1, 0)?.toString()
                val usePeriod = !secureField &&
                    isTextField &&
                    KeyboardPrefs.bool(this, KeyboardPrefs.DOUBLE_SPACE_PERIOD, true) &&
                    previous == " " &&
                    inputType != EditorInfo.TYPE_NULL

                if (usePeriod) {
                    connection.deleteSurroundingText(1, 0)
                    commitText(connection, ". ")
                } else {
                    commitText(connection, " ")
                }
                updateShiftState(currentInputEditorInfo)
            }
            "DELETE" -> {
                try {
                    if (currentInputEditorInfo?.inputType == EditorInfo.TYPE_NULL) {
                        sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
                    } else {
                        connection.deleteSurroundingTextInCodePoints(1, 0)
                    }
                } catch (_: Exception) {
                    connection.deleteSurroundingText(1, 0)
                }
                updateShiftState(currentInputEditorInfo)
            }
            "ENTER" -> performEnter(connection)
            "CLIPBOARD" -> {
                if (!secureField && KeyboardPrefs.bool(this, KeyboardPrefs.CLIPBOARD, false)) {
                    keyboardView?.toggleClipboard(ClipboardStore.all(this))
                }
            }
            "EMOJI" -> keyboardView?.toggleEmoji()
            "PASTE" -> {
                if (!secureField) {
                    commitText(connection, value)
                    updateShiftState(currentInputEditorInfo)
                }
            }
        }
    }

    private fun commitText(connection: InputConnection, value: String) {
        if (currentInputEditorInfo?.inputType == EditorInfo.TYPE_NULL) {
            value.forEach { sendKeyChar(it) }
        } else {
            connection.commitText(value, 1)
        }
    }

    private fun performEnter(connection: InputConnection) {
        if (currentInputEditorInfo?.inputType == EditorInfo.TYPE_NULL) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            return
        }
        val info = currentInputEditorInfo
        val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        val noEnterAction = info?.imeOptions?.and(EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
        if (!noEnterAction && action != EditorInfo.IME_ACTION_NONE &&
            action != EditorInfo.IME_ACTION_UNSPECIFIED
        ) {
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
