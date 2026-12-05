# Feature matrix

## Available in the initial implementation

| Area | Implemented behavior |
|---|---|
| IME | Native Android InputMethodService and system IME picker integration |
| Typing | QWERTY, shift, symbols, space, delete, enter and editor actions |
| Themes | 17 built-in palettes, including iOS-style and Liquid Glass looks |
| Appearance | Rounded, squircle, pill, square and flat key geometry |
| Key rendering | Filled, Glass, Outline and Minimal styles |
| Sizing | Keyboard height and key-label text size |
| Transparency | Adjustable alpha on keyboard and key surfaces |
| Motion | Lightweight press animation |
| Extras | Optional toolbar, emoji panel, number row, vibration and sound |
| Clipboard | Opt-in local history, maximum 20 items, clear action |
| Privacy | No INTERNET permission; clipboard history is disabled by default and hidden for common password input types |

## Planned modules

These are future work and are not exposed as working controls yet:

1. Offline dictionary, spell-check and next-word suggestions.
2. Multi-language dictionaries and layout packs.
3. Swipe or glide typing.
4. Theme editor, import/export and image-backed themes.
5. One-handed, split and floating keyboard modes.
6. Clipboard pinning, item editing and expiry policy.
7. Voice typing through a user-selected speech recognizer.
8. Accessibility, RTL and additional regional layouts.

## Defaults

The default state is deliberately plain: Classic Light, opaque background, rounded filled keys, 248dp height, 18sp key labels, no toolbar, no clipboard history, no emoji panel, no number row, no key sound and no vibration. Animations use a subtle press response.
