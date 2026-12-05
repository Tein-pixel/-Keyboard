# Architecture — Tein Keyboard V3

## Runtime components

- MainActivity: compact settings hub, live preview, System/Light/Dark app theme, quick glass presets, collapsible settings and JSON settings backup/restore.
- TeinInputMethodService: IME lifecycle, EditorInfo adaptation, InputConnection edits, editor actions, clipboard lifecycle, subtype, local suggestions and swipe-delete action.
- KeyboardSurfaceView: Canvas keyboard renderer, hit testing, optional smartbar, clipboard/emoji panels, long-press accents, repeat delete, cursor slide and optional swipe-delete.
- KeyboardPrefs: centralized SharedPreferences and fresh-install defaults.
- ThemePalettes: 60 built-in palette definitions and System/Light/Dark pairing including Liquid Glass and Transparent.
- SuggestionEngine: small bundled Indonesian/English word lists and explicit typo map.
- ClipboardStore: bounded private local text history.
- SettingsBackup: allowlisted preference JSON export/import.

## Input adaptation

The service inspects `EditorInfo.inputType` to choose text, email, URL, number or phone layouts. The active layout preference selects QWERTY, AZERTY, QWERTZ, Dvorak or Colemak for ordinary text fields. Cursor caps mode drives optional auto-capitalization. The active IME subtype supplies the spacebar label. `TYPE_NULL` editors use key-event fallbacks for basic input.

The smartbar is hidden on a fresh install. When enabled, suggestions use the current word before the cursor. A small on-device seed lexicon provides prefix suggestions; an explicit typo map provides conservative autocorrection. It is not a full spell checker.

Swipe-delete is opt-in. A deliberate leftward gesture must start on the delete key, exceed the horizontal threshold and stay within a limited vertical drift. The service deletes the previous non-whitespace token plus trailing whitespace using code-point-aware InputConnection deletion. TYPE_NULL uses a single delete key event because surrounding text is not reliably queryable there.

## App UI and themes

MainActivity uses compact native views without a stack of large cards or long explanatory blocks. Preferences are grouped into collapsible sections. A single System/Light/Dark preference is shared between app appearance and keyboard theme resolution. Liquid Glass and Transparent have paired light/dark variants.

Minimum SDK is 29 (Android 10). Rendering uses the normal hardware-accelerated View path. Theme rendering uses translucent colors, gradients, highlights and outlines. Android 10 does not provide the later system backdrop-blur API, so Liquid Glass is a visual simulation rather than true backdrop blur.

The user may select a background image through Storage Access Framework. The app stores the persistable document URI and decodes a downsampled RGB_565 bitmap. It does not request broad storage permission.

## Defaults

The initial keyboard is intentionally plain: no smartbar, suggestions, autocorrect, toolbar, clipboard, emoji, number row or optional gestures. Auto-capitalization, repeat-delete and subtle key press animation stay enabled. Reset returns to this configuration.

## Privacy boundary

The manifest does not declare INTERNET, microphone, camera, contacts, storage, overlay or clipboard permissions. The IME service is protected by `BIND_INPUT_METHOD`. Clipboard history is opt-in, limited to 20 text entries and monitored only while the IME input view is active and the field is not recognized as sensitive.

JSON backup exports only an explicit allowlist. It excludes clipboard contents, recent emoji and the local photo URI. Android Auto Backup is disabled.

The keyboard must handle text to commit it to the active editor. This implementation has no network permission and does not send typed text, corrections or clipboard entries to remote services.

## Quality status

Source has received static review and repository checks. It has not been compiled, installed, profiled or tested on physical devices. See `QA_CHECKLIST.md` before claiming stability.
