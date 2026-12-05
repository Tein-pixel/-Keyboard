# Architecture — Tein Keyboard V2

## Runtime components

- MainActivity: activation, live preview, grouped settings, photo background selection and JSON settings backup/restore.
- TeinInputMethodService: IME lifecycle, EditorInfo adaptation, InputConnection edits, editor actions, clipboard lifecycle, language subtype and local suggestions.
- KeyboardSurfaceView: Canvas keyboard renderer, hit testing, smartbar, clipboard/emoji panels, long-press accents, repeat delete and cursor swipe.
- KeyboardPrefs: centralized SharedPreferences.
- ThemePalettes: 59 built-in palette definitions and system light/dark pairing.
- SuggestionEngine: small bundled Indonesian/English word lists and explicit typo map.
- ClipboardStore: bounded private local text history.
- SettingsBackup: allowlisted preference JSON export/import.

## Input adaptation

The service inspects EditorInfo.inputType to choose text, email, URL, number or phone layouts. The active user layout preference selects QWERTY, AZERTY, QWERTZ, Dvorak or Colemak for ordinary text fields. It reads cursor caps mode for optional auto-capitalization and follows the active IME subtype for the spacebar label. TYPE_NULL editors use raw key-event fallbacks for basic input.

The smartbar suggestions use the current word before the cursor. A small on-device seed lexicon provides prefix suggestions; a short explicit typo map provides conservative auto-correction. This is intentionally not documented as a full spell checker.

## Rendering and Android compatibility

Minimum SDK 29 is the Android 10 baseline. Rendering uses the normal hardware-accelerated View path; there is no forced software layer. Theme rendering uses translucent colors, gradients, highlights and outlines. Android 10 does not provide the later system backdrop-blur API, so Liquid Glass is a visual simulation rather than true backdrop blur.

The user may select a background image through Storage Access Framework. The app stores the persistable document URI and decodes a downsampled RGB_565 bitmap for rendering. The app does not request broad storage permission.

Keyboard width, one-handed placement, key spacing and touch hit-testing are driven by the same geometry helpers. The spacebar can send horizontal DPAD key events when the user slides across it. Long-press variants and repeat-delete are driven by the main-thread Handler and are cancelled when the gesture ends or is cancelled.

## Privacy boundary

The manifest does not declare INTERNET, microphone, camera, contacts, storage, overlay or clipboard permissions. The service uses BIND_INPUT_METHOD so Android controls which system IME can bind to it. Haptic feedback is invoked through View.performHapticFeedback.

Clipboard history is opt-in, limited to 20 text entries, and monitored only while the IME input view is active and the current field is not a recognized password variation and does not carry IME_FLAG_NO_PERSONALIZED_LEARNING or TYPE_TEXT_FLAG_NO_SUGGESTIONS. Stored items reside in app-private SharedPreferences. A user can clear the history from the keyboard panel.

The JSON backup exports only an explicit allowlist of keyboard preference keys. It excludes clipboard contents and the local photo URI. Import preserves the current local photo URI rather than replacing it with a URI from another device.

A keyboard necessarily handles the text it commits to the active editor. The implementation has no network permission and does not send typed text, corrections or clipboard entries to remote services.

## Quality status

Source has received static review and repository structure checks. It has not been compiled, installed, profiled or tested on physical devices. See docs/QA_CHECKLIST.md before claiming stability.
