# QA checklist — Tein Keyboard V5

## Build and install

- [ ] GitHub Actions Android build passes on the latest V5 commit.
- [ ] APK installs on Android 10 (API 29).
- [ ] APK launches without crash and appears in Android input method settings.
- [ ] Enable/disable and select keyboard flows work.
- [ ] App version reports 5.0.0 / versionCode 5.

## First-run and migration

- [ ] Fresh install uses Liquid Glass, System mode, QWERTY, rounded keycaps and 248dp height.
- [ ] Existing non-Classic user theme is preserved during V5 migration.
- [ ] Old Classic Light/Dark defaults move to Liquid Glass once.
- [ ] Toolbar/smartbar is visible and can be disabled.
- [ ] Clipboard, emoji, number row, autocorrect, sound and vibration remain off by default.
- [ ] Reset restores the V5 defaults.

## App UI

- [ ] Three bottom-navigation tabs switch without crashes.
- [ ] Home preview matches the current live theme and keyboard layout.
- [ ] Theme gallery renders all 60 previews at usable size.
- [ ] Search and category filters return the expected themes.
- [ ] Tapping a theme updates the live IME palette.
- [ ] System / Terang / Gelap updates app and keyboard color pairing.
- [ ] Settings sections expand/collapse and controls persist after app restart.
- [ ] Portrait, landscape, narrow widths and large font scaling remain usable.

## Typing behavior

- [ ] Test QWERTY, AZERTY, QWERTZ, Dvorak and Colemak.
- [ ] Test English and Indonesian subtype switching.
- [ ] Type letters, punctuation, symbols and newline in common apps.
- [ ] Numeric, decimal, phone, email and URL fields show suitable layouts.
- [ ] Cursor capitalization and Shift/caps lock behave correctly.
- [ ] Suggestions replace the current word and can be switched off.
- [ ] Autocorrect remains opt-in and only uses explicit local typo entries.
- [ ] Spacebar slide moves cursor only when enabled.
- [ ] Swipe-delete removes only the previous word when enabled.
- [ ] Long-press accent popup appears only when enabled.
- [ ] Held backspace repeats only while the pointer remains down.
- [ ] Editor actions and TYPE_NULL fallback work.

## Rendering and performance

- [ ] Liquid Glass highlights and borders render correctly on Android 10.
- [ ] No claim of true system backdrop blur on Android 10.
- [ ] All 60 themes retain readable key/text contrast.
- [ ] 190dp, 248dp and 330dp heights do not clip rows.
- [ ] Width scale and one-handed layouts align key drawing and touch targets.
- [ ] Test photo backgrounds and memory use.
- [ ] Fast typing does not cause stuck or overlapping animations.
- [ ] Switching apps, rotating, hiding and reopening does not leak gesture state.
- [ ] Profile frame pacing, input latency, memory and battery during sustained typing.

## Utilities and privacy

- [ ] Clipboard is opt-in, limited to 20 entries, and hidden in recognized sensitive fields.
- [ ] Emoji categories and recents work.
- [ ] Export JSON excludes clipboard, recent emoji and photo URI.
- [ ] Import rejects malformed files.
- [ ] Inspect merged manifest: no INTERNET, microphone, camera, contacts, storage or overlay permission.
- [ ] Document picker grants only the selected photo URI.
- [ ] TalkBack tested; per-key virtual accessibility nodes remain future work.
- [ ] Test on an Android 10 device and a newer Android version.
