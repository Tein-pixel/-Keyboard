# QA checklist — Tein Keyboard V2.1

No Gradle build or device test has been run for this V2.1 update. Mark each item only after observing it on a real device or emulator.

## Build and install

- [ ] Gradle sync and :app:assembleDebug complete with JDK 17, Gradle 8.9, AGP 8.7.2 and Kotlin Gradle Plugin 2.1.20.
- [ ] APK installs on Android 10 (API 29).
- [ ] APK launches without crash and appears in Android input method settings.
- [ ] Enable/disable and select keyboard flows work.
- [ ] System IME settings opens the app settings screen.
- [ ] App version reports 2.1.0 / versionCode 3.

## Typing behavior

- [ ] Test QWERTY, AZERTY, QWERTZ, Dvorak and Colemak.
- [ ] Test English and Indonesian subtype switching.
- [ ] Type letters, punctuation, symbols, emoji and newline in common apps.
- [ ] Cursor caps mode and optional capitalization behave correctly.
- [ ] Double-tap Shift toggles caps lock and a later tap releases it.
- [ ] Double-space period works only in ordinary text input.
- [ ] Seed suggestions appear, are centered and replace the current word.
- [ ] Fields with TYPE_TEXT_FLAG_AUTO_COMPLETE suppress keyboard suggestions and typo correction.
- [ ] Only explicit typo-map entries are auto-corrected.
- [ ] Numeric, decimal, phone, email and URL fields show suitable layouts and avoid text corrections.
- [ ] Spacebar slide moves the cursor; normal tap still inserts a space.
- [ ] Long-press accent popup appears, selects the intended variant and cancels cleanly.
- [ ] Held backspace repeats only while the pointer remains down over the delete key.
- [ ] Moving away from a key cancels the pending long-press accent popup.
- [ ] Delete, editor actions and TYPE_NULL fallback work.

## Layout and rendering

- [ ] Portrait and landscape layouts remain usable.
- [ ] 190dp, 248dp and 330dp heights do not clip rows.
- [ ] Width scale 65–100% aligns rendered keys with touch targets.
- [ ] One-handed Left and Right remain within the screen and are tappable.
- [ ] Small/large font scaling and all five key fonts remain readable.
- [ ] All 59 theme presets render and dark mode pairing behaves as expected.
- [ ] All key shapes and seven key styles render correctly.
- [ ] Photo background persists after closing/reopening app and IME.
- [ ] Photo background remains visible under transparency and does not cause excessive memory use.
- [ ] Glass effects remain readable over light and dark content; no claim of actual Android 10 backdrop blur.
- [ ] Fast typing does not cause stuck or overlapping animations.
- [ ] Switching apps, rotating, hiding and reopening the keyboard does not leak interaction state.

## Smartbar, clipboard and backup

- [ ] Toolbar controls and suggestion touch areas match their visual positions in normal and one-handed modes.
- [ ] Clipboard remains off by default.
- [ ] Clipboard captures only while IME view is active and the feature is enabled.
- [ ] Clipboard is hidden and inactive in recognized password fields.
- [ ] Clipboard scroll reaches older items and Clear removes all history.
- [ ] Emoji panel opens and returns to the keyboard from the ABC control.
- [ ] All six emoji categories switch correctly and show the intended group.
- [ ] Selecting an emoji inserts it and moves it to the front of local Recents.
- [ ] Recents remain local and are excluded from JSON settings backup.
- [ ] Emoji grid scrolls correctly at minimum keyboard height and does not trigger accidental emoji taps while dragging.
- [ ] Export writes valid JSON and excludes clipboard content.
- [ ] Import rejects malformed or unsupported schema files.
- [ ] Import preserves the selected local photo background.

## Permissions, accessibility and performance

- [ ] Inspect merged manifest: no INTERNET, microphone, camera, contacts, storage, overlay or unnecessary permission.
- [ ] Confirm the document picker grants only the user-selected image URI.
- [ ] No typed text or clipboard content is sent externally.
- [ ] Test TalkBack; individual Canvas keys still need virtual accessibility nodes before production.
- [ ] Test messaging, browser forms, password managers, cursor selection and long text.
- [ ] Test at least one Android 10 device and one newer Android version.
- [ ] Profile memory, frame pacing, input latency and battery during sustained typing.
