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
        secureField = shouldProtectInput(attribute)
        keyboardView?.setPrivacyMode(secureField)
        keyboardView?.setLayoutMode(resolveLayoutMode(attribute))
        keyboardView?.setKeyboardLayout(KeyboardPrefs.string(this, KeyboardPrefs.LAYOUT, "QWERTY"))
        keyboardView?.setSpacebarLabel(resolveLanguageLabel())
        syncClipboardListener()
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        inputViewActive = true
        secureField = shouldProtectInput(info)
        keyboardView?.setPrivacyMode(secureField)
        keyboardView?.setLayoutMode(resolveLayoutMode(info))
        keyboardView?.setKeyboardLayout(KeyboardPrefs.string(this, KeyboardPrefs.LAYOUT, "QWERTY"))
        keyboardView?.setSpacebarLabel(resolveLanguageLabel())
        keyboardView?.setShowSwitcher(shouldOfferSwitchingToNextInputMethod())
        keyboardView?.setClipboardItems(if (secureField) emptyList() else ClipboardStore.all(this))
        keyboardView?.updateHeight()
        updateShiftState(info)
        refreshSuggestions()
        syncClipboardListener()
    }

    override fun onCurrentInputMethodSubtypeChanged(newSubtype: InputMethodSubtype) {
        super.onCurrentInputMethodSubtypeChanged(newSubtype)
        keyboardView?.setSpacebarLabel(resolveLanguageLabel(newSubtype))
        keyboardView?.setShowSwitcher(shouldOfferSwitchingToNextInputMethod())
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(
            oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd
        )
        updateShiftState(currentInputEditorInfo)
        refreshSuggestions()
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
        if (key == KeyboardPrefs.LAYOUT) {
            keyboardView?.setKeyboardLayout(KeyboardPrefs.string(this, KeyboardPrefs.LAYOUT, "QWERTY"))
        }
        if (key == KeyboardPrefs.SUGGESTIONS || key == KeyboardPrefs.AUTO_CORRECT) refreshSuggestions()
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

    private fun activeLanguageTag(): String {
        val subtype = (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .currentInputMethodSubtype
        return subtype?.locale?.takeIf { it.isNotBlank() } ?: "en_US"
    }

    private fun editorOwnsCompletion(info: EditorInfo?): Boolean {
        if (info == null) return false
        return info.inputType and InputType.TYPE_TEXT_FLAG_AUTO_COMPLETE != 0
    }

    private fun refreshSuggestions() {
        if (secureField ||
            editorOwnsCompletion(currentInputEditorInfo) ||
            !inputViewActive ||
            !KeyboardPrefs.bool(this, KeyboardPrefs.SUGGESTIONS, false) ||
            resolveLayoutMode(currentInputEditorInfo) != "TEXT"
        ) {
            keyboardView?.setSuggestions(emptyList())
            return
        }

        val before = currentInputConnection?.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        val token = before.takeLastWhile { it.isLetter() }
        keyboardView?.setSuggestions(SuggestionEngine.suggestions(token, activeLanguageTag()))
    }

    private fun applySuggestion(value: String) {
        if (secureField) return
        val connection = currentInputConnection ?: return
        val before = connection.getTextBeforeCursor(64, 0)?.toString().orEmpty()
        val token = before.takeLastWhile { it.isLetter() }
        if (token.isEmpty()) return
        connection.deleteSurroundingText(token.length, 0)
        commitText(connection, value)
        updateShiftState(currentInputEditorInfo)
        refreshSuggestions()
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

    private fun shouldProtectInput(info: EditorInfo?): Boolean {
        if (info == null) return false
        val noPersonalizedLearning =
            info.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING != 0
        val noSuggestions =
            info.inputType and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS != 0
        if (noPersonalizedLearning || noSuggestions) return true
        return isPasswordInput(info)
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
                refreshSuggestions()
            }
            "SPACE" -> {
                val inputType = currentInputEditorInfo?.inputType ?: InputType.TYPE_CLASS_TEXT
                val isPlainTextField = resolveLayoutMode(currentInputEditorInfo) == "TEXT"
                val before = connection.getTextBeforeCursor(64, 0)?.toString().orEmpty()
                val word = before.takeLastWhile { it.isLetter() }
                val correction = if (
                    !secureField &&
                    !editorOwnsCompletion(currentInputEditorInfo) &&
                    isPlainTextField &&
                    KeyboardPrefs.bool(this, KeyboardPrefs.AUTO_CORRECT, false)
                ) SuggestionEngine.correction(word, activeLanguageTag()) else null

                if (correction != null && word.isNotEmpty()) {
                    connection.deleteSurroundingText(word.length, 0)
                    commitText(connection, correction)
                }

                val previous = connection.getTextBeforeCursor(1, 0)?.toString()
                val usePeriod = !secureField &&
                    isPlainTextField &&
                    KeyboardPrefs.bool(this, KeyboardPrefs.DOUBLE_SPACE_PERIOD, false) &&
                    previous == " " &&
                    inputType != EditorInfo.TYPE_NULL

                if (usePeriod) {
                    connection.deleteSurroundingText(1, 0)
                    commitText(connection, ". ")
                } else {
                    commitText(connection, " ")
                }
                updateShiftState(currentInputEditorInfo)
                refreshSuggestions()
            }
            "DELETE_WORD" -> {
                if (currentInputEditorInfo?.inputType == EditorInfo.TYPE_NULL) {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
                } else {
                    val before = connection.getTextBeforeCursor(256, 0)?.toString().orEmpty()
                    val trailingSpaces = before.takeLastWhile { it.isWhitespace() }
                    val word = before.dropLast(trailingSpaces.length).takeLastWhile { !it.isWhitespace() }
                    val textToDelete = word + trailingSpaces
                    val removeCount = textToDelete.codePointCount(0, textToDelete.length)
                    if (removeCount > 0) connection.deleteSurroundingTextInCodePoints(removeCount, 0)
                }
                updateShiftState(currentInputEditorInfo)
                refreshSuggestions()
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
                refreshSuggestions()
            }
            "ENTER" -> {
                performEnter(connection)
                refreshSuggestions()
            }
            "CLIPBOARD" -> {
                if (!secureField && KeyboardPrefs.bool(this, KeyboardPrefs.CLIPBOARD, false)) {
                    keyboardView?.toggleClipboard(ClipboardStore.all(this))
                }
            }
            "EMOJI" -> keyboardView?.toggleEmoji()
            "SUGGEST" -> applySuggestion(value)
            "CURSOR_LEFT" -> {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_LEFT)
                refreshSuggestions()
            }
            "CURSOR_RIGHT" -> {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_DPAD_RIGHT)
                refreshSuggestions()
            }
            "PASTE" -> {
                if (!secureField) {
                    commitText(connection, value)
                    updateShiftState(currentInputEditorInfo)
                    refreshSuggestions()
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
