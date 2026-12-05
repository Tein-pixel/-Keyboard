# Architecture — Tein Keyboard V5

## Runtime components

- MainActivity: dashboard, live keyboard preview, visual theme gallery, bottom navigation, settings groups and JSON backup/restore.
- TeinInputMethodService: IME lifecycle, EditorInfo adaptation, InputConnection edits, editor actions, clipboard lifecycle, subtype and local suggestions.
- KeyboardSurfaceView: Canvas keyboard renderer, theme preview mode, hit testing, smartbar, clipboard/emoji panels, accent popup, repeat delete, cursor slide and swipe-delete.
- KeyboardPrefs: centralized SharedPreferences and one-time V5 migration defaults.
- ThemePalettes: 60 built-in palette definitions and System/Light/Dark pairing.
- SuggestionEngine: small bundled Indonesian/English word lists and explicit typo map.
- ClipboardStore: bounded private local text history.
- SettingsBackup: allowlisted preference JSON export/import.

## UI flow

MainActivity has three top-level destinations: Keyboard, Tema, and Setelan. The Keyboard destination prioritizes the full-width live preview and IME activation. Tema renders the same keyboard Canvas inside compact gallery cards, so the user sees key shape, palette and contrast before applying a theme. Setelan keeps advanced options inside collapsible sections.

## Input adaptation

The service inspects `EditorInfo.inputType` to choose text, email, URL, number or phone layouts. The active layout preference selects QWERTY, AZERTY, QWERTZ, Dvorak or Colemak for ordinary text fields. Cursor caps mode drives auto-capitalization. The active IME subtype supplies the spacebar label. `TYPE_NULL` editors use key-event fallbacks for basic input.

Suggestions use the current word before the cursor and a small on-device seed lexicon. The typo map is explicit and intentionally limited. It is not a full spell checker.

Swipe-delete is opt-in. A deliberate leftward gesture must start on the delete key, exceed the horizontal threshold and stay within a limited vertical drift. The service deletes the previous non-whitespace token using code-point-aware InputConnection deletion. TYPE_NULL uses a single delete key event because surrounding text is not reliably queryable there.

## Theme rendering

ThemePalette supplies panel, key, alternate key, text, accent and outline colors. KeyboardSurfaceView applies those colors through gradients, alpha layers, keycap outlines and subtle specular highlights. Gallery preview mode uses a supplied theme name and disables the user's custom photo background, so each thumbnail shows its own palette consistently.

Minimum SDK is 29 (Android 10). Android 10 does not expose the newer system backdrop-blur API, so Liquid Glass is a visual simulation rather than true backdrop blur.

The user may select a background image through Storage Access Framework. The app stores the persistable document URI and decodes a downsampled RGB_565 bitmap. It does not request broad storage permission.

## Defaults and migration

Fresh installation starts with Liquid Glass in System mode, QWERTY, standard width and 248dp height. Toolbar/smartbar is slim; clipboard, emoji, number row, autocorrect and optional gestures remain disabled. A one-time migration replaces only previous Classic defaults with Liquid Glass and preserves custom non-Classic theme selections.

## Privacy boundary

The manifest does not declare INTERNET, microphone, camera, contacts, storage, overlay or clipboard permissions. The IME service is protected by `BIND_INPUT_METHOD`. Clipboard history is opt-in, limited to 20 text entries and monitored only while the IME input view is active and the field is not recognized as sensitive.

JSON backup exports only an explicit allowlist. It excludes clipboard contents, recent emoji and the local photo URI. Android Auto Backup is disabled.

The keyboard processes typed text to commit it to the active editor. This implementation has no network permission and does not send typed text, corrections or clipboard entries to remote services.
