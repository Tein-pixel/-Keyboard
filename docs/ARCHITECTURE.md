# Architecture

## Runtime

- MainActivity: setup instructions, live preview, appearance controls and optional feature toggles.
- TeinInputMethodService: Android IME lifecycle, InputConnection text commits and editor actions.
- KeyboardSurfaceView: custom Canvas keyboard renderer and touch hit-testing.
- KeyboardPrefs: centralized SharedPreferences defaults.
- ThemePalettes: built-in visual palette definitions.
- ClipboardStore: local, bounded clipboard history.

## Compatibility

Minimum SDK 29 means Android 10 is the supported baseline. The keyboard uses platform APIs available at that level and no Compose, AndroidX or third-party runtime dependencies.

The transparent glass look is simulated with translucent fills, gradients and outlines. Android 10 does not provide the system backdrop-blur API introduced later, so the project does not claim true background blur.

## Privacy boundary

No network permission is declared. Clipboard collection is opt-in, limited to the active IME lifecycle, capped at 20 entries, and disabled for common text and numeric password input variations. Clipboard history is stored in private app preferences and can be cleared from the keyboard panel.

IME implementations can receive sensitive text typed by the user. Future features must not transmit typed content or clipboard data to remote services. Any future dictionary or personalization feature should remain on-device by default and provide an explicit opt-in.
