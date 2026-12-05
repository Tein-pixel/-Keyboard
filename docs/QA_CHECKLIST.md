# QA checklist before calling this keyboard stable

No build or device test has been run yet. Mark each item only after observing it on a real device or emulator.

## Build and install

- [ ] Gradle sync and :app:assembleDebug complete successfully with JDK 17 / Gradle 8.9.
- [ ] APK installs on Android 10 (API 29).
- [ ] APK launches without crash and keyboard appears in Android input method settings.
- [ ] Enable/disable and select keyboard flows work.
- [ ] System settings opens this app's keyboard settings page.

## Typing behavior

- [ ] Type letters, punctuation, symbols, spaces, emoji and newline in common apps.
- [ ] Shift/capitalization follow cursor context and can be disabled.
- [ ] Double-space period works and can be disabled.
- [ ] Delete, editor action buttons and TYPE_NULL fallback behave correctly.
- [ ] Numeric, decimal, phone, email and URL fields show an appropriate layout.
- [ ] English and Indonesian subtype switching updates the spacebar label.
- [ ] Globe button switches to the next IME/subtype.

## Layout and rendering

- [ ] Portrait and landscape layouts remain usable.
- [ ] 190dp, 248dp and 330dp keyboard heights do not clip rows.
- [ ] Small and large text sizes do not clip key labels.
- [ ] Key gap changes keep hit targets aligned with the rendered keys.
- [ ] Rounded, squircle, pill, square and flat shapes render correctly.
- [ ] Filled, Glass, Outline and Minimal styles render correctly.
- [ ] Transparency works over both light and dark app content.
- [ ] Liquid Glass remains readable and does not claim actual backdrop blur.
- [ ] Fast typing does not cause overlapping or stuck animations.
- [ ] Switching apps, rotating, hiding and reopening the keyboard does not leak state.

## Privacy and permissions

- [ ] Inspect merged manifest: no INTERNET, microphone, camera, contacts, storage, overlay or unnecessary permissions.
- [ ] Clipboard stays off by default.
- [ ] Clipboard history only captures while keyboard is visible and user enabled the feature.
- [ ] Clipboard does not capture/display when a recognized password input is focused.
- [ ] Clearing history removes all stored items.
- [ ] No typed content or clipboard item is sent externally.

## Accessibility and device testing

- [ ] Test TalkBack; individual Canvas keys currently need accessible virtual key nodes before production.
- [ ] Test long text, selection/cursor movement, password managers, browser forms and messaging apps.
- [ ] Test at least one Android 10 device and one newer Android version.
- [ ] Profile memory, frame pacing and battery use during sustained typing.
