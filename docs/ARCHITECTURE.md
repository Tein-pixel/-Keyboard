# Architecture

## Runtime components

- MainActivity: setup flow, live keyboard preview, grouped settings controls and optional feature toggles.
- TeinInputMethodService: Android IME lifecycle, active input session, EditorInfo adaptation, InputConnection edits and editor actions.
- KeyboardSurfaceView: Canvas-based key rendering, key hit testing, clipboard/emoji panels and touch animation.
- KeyboardPrefs: centralized SharedPreferences configuration.
- ThemePalettes: 17 visual palettes.
- ClipboardStore: bounded private clipboard history.

## Input adaptation

The service inspects EditorInfo.inputType to choose text, email, URL, number or phone layouts. It reads cursor caps mode for optional automatic capitalization and follows the active IME subtype for the spacebar label. TYPE_NULL editors use raw key-event fallbacks for basic input.

## Rendering and Android compatibility

Minimum SDK 29 is the Android 10 baseline. Rendering uses the normal hardware-accelerated View path; there is no forced software layer. The Liquid Glass look combines window transparency, alpha compositing, gradients and outlines. Android 10 does not provide the later system backdrop-blur API, so this is not true background blur.

Keyboard height is adjusted through the IME view layout params. Key spacing and touch hit-testing use the same preference values so the visible keys and active touch regions remain aligned.

## Privacy boundary

The manifest does not declare INTERNET, microphone, camera, contacts, storage, overlay or clipboard permissions. The service uses BIND_INPUT_METHOD so Android controls which system IME can bind to it. Haptic feedback is invoked through View.performHapticFeedback.

Clipboard history is opt-in, limited to 20 text entries, and monitored only while the IME input view is active and the current field is not one of the recognized password variations. Stored items reside in the app's private SharedPreferences. A user must be able to clear the history from the keyboard panel.

A keyboard necessarily handles the text it commits to the active editor. Future features must not transmit keystrokes or clipboard entries to remote services. Any dictionary or personalization module should be on-device by default and separately configurable.

## Quality status

Source has received static review and repository structure checks. It has not been compiled, installed, profiled, or tested on physical devices. See docs/QA_CHECKLIST.md before claiming stability.
