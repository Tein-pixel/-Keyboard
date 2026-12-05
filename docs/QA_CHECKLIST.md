# QA checklist — Tein Keyboard V3

No Gradle build or device test has been run for this V3 update. Mark each item only after observing it on a real device or emulator.

## Build and install

- [ ] Gradle sync and :app:assembleDebug complete with JDK 17, Gradle 8.9, AGP 8.7.2 and Kotlin Gradle Plugin 2.1.20.
- [ ] APK installs on Android 10 (API 29).
- [ ] APK launches without crash and appears in Android input method settings.
- [ ] Enable/disable and select keyboard flows work.
- [ ] System IME settings opens the app settings screen.
- [ ] App version reports 3.0.0 / versionCode 4.

## First-run defaults

- [ ] Fresh install uses Classic with System mode and rounded-filled QWERTY.
- [ ] Smartbar/suggestions are hidden on first launch.
- [ ] Autocorrect, double-space period, cursor gesture, accent popup and swipe-delete are off.
- [ ] Toolbar, clipboard, emoji, number row, sound and vibration are off.
- [ ] Reset returns to the same minimal defaults.

## Typing behavior

- [ ] Test QWERTY, AZERTY, QWERTZ, Dvorak and Colemak.
- [ ] Test English and Indonesian subtype switching.
- [ ] Type letters, punctuation, symbols, emoji and newline in common apps.
- [ ] Cursor caps mode and optional capitalization behave correctly.
- [ ] Double-tap Shift toggles caps lock and a later tap releases it.
- [ ] Suggestions appear only after enabling them and replace the current word.
- [ ] Autocorrect is disabled by default; only explicit typo-map entries are corrected when enabled.
- [ ] Numeric, decimal, phone, email and URL fields show suitable layouts and avoid text corrections.
- [ ] Spacebar slide moves the cursor only when enabled; normal tap still inserts a space.
- [ ] Swipe-left from delete key removes only the previous word when enabled; test accidental vertical movement and fast held-delete.
- [ ] TYPE_NULL swipe-delete fallback sends a single delete key event.
- [ ] Long-press accent popup appears only when enabled and cancels cleanly.
- [ ] Held backspace repeats only while the pointer remains down over the delete key.
- [ ] Delete, editor actions and TYPE_NULL fallback work.

## App UI and rendering

- [ ] Main settings screen has no oversized stacked cards or long helper paragraphs.
- [ ] System / Terang / Gelap updates app colors and status/navigation bar icon contrast.
- [ ] App theme mode also controls paired keyboard themes.
- [ ] Liquid Glass and Transparent quick presets work in both Light and Dark modes.
- [ ] All 60 theme presets render and contrast remains readable.
- [ ] Portrait, landscape, narrow phone width and large font scaling remain usable.
- [ ] 190dp, 248dp and 330dp heights do not clip rows.
- [ ] Width scale 65–100% aligns rendered keys with touch targets.
- [ ] One-handed Left and Right remain within screen bounds.
- [ ] All five key fonts, five key shapes and seven key styles render.
- [ ] Photo background persists and does not cause excessive memory use.
- [ ] Glass remains a visual simulation; do not claim Android 10 system blur.
- [ ] Fast typing does not cause stuck or overlapping animations.
- [ ] Switching apps, rotating, hiding and reopening does not leak gesture state.

## Smartbar, clipboard and backup

- [ ] Suggestion bar, autocorrect, clipboard, emoji, toolbar and number row are off by default.
- [ ] Clipboard captures only while IME view is active and the feature is enabled.
- [ ] Clipboard is hidden and inactive in recognized password/sensitive fields.
- [ ] Clipboard scroll reaches older items and Clear removes all history.
- [ ] Emoji panel opens and returns to keyboard; all six categories work.
- [ ] Recent emoji persists locally and stays excluded from JSON backup.
- [ ] Export writes valid JSON and excludes clipboard, recent emoji and photo URI.
- [ ] Import rejects malformed or unsupported schema files and preserves local photo URI.

## Permissions, accessibility and performance

- [ ] Inspect merged manifest: no INTERNET, microphone, camera, contacts, storage, overlay or unnecessary permission.
- [ ] Confirm the document picker grants only the user-selected image URI.
- [ ] No typed text or clipboard content is sent externally.
- [ ] Test TalkBack; individual Canvas keys still need virtual accessibility nodes before production.
- [ ] Test messaging, browser forms, password managers, cursor selection and long text.
- [ ] Test on an Android 10 device and a newer Android version.
- [ ] Profile memory, frame pacing, input latency and battery during sustained typing.
