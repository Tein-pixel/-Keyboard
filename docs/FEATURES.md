# Feature matrix

## Implemented in source (not yet device-tested)

| Area | Current implementation |
|---|---|
| IME | InputMethodService, system picker and settings activity |
| Input types | Text, email, URL, numeric and phone keypad layouts |
| Language | English (US) and Indonesian subtypes; spacebar language label |
| Typing | QWERTY, symbols, shift, space, delete, enter/editor action, next IME |
| Text behavior | Cursor-driven auto-capitalization and configurable double-space period |
| Themes | 17 built-in palettes including iOS-style, Liquid Glass and transparent |
| Key geometry | Rounded, squircle, pill, square and flat |
| Key rendering | Filled, Glass, Outline and Minimal |
| Sizing | Keyboard height 190–330dp; key label 12–24sp |
| Fine tuning | Key gap 2–10dp, rounded radius 4–18dp, animation duration 60–240ms |
| Transparency | 0–90% slider applied to panel and key surfaces |
| Motion | Hardware-accelerated Canvas rendering by default; subtle press scale animation |
| Extras | Optional toolbar, emoji panel, number row, haptic feedback and sound |
| Clipboard | Opt-in private history, maximum 20 items, clear action |
| Privacy | No INTERNET permission; clipboard listener only while input view is active and feature enabled; password variations are excluded |

## Not yet implemented

1. Offline dictionary, autocorrect and next-word suggestions.
2. Multi-language dictionaries and downloadable language packs.
3. Swipe/glide typing.
4. Long-press key preview, repeat-delete and caps-lock gesture.
5. Full emoji search, recent emoji, GIFs and stickers.
6. User theme editor, custom fonts and image backgrounds.
7. One-handed, floating and split keyboard modes.
8. Backup/restore and theme import/export.
9. Voice input.
10. Per-key accessibility semantics and TalkBack navigation.

## Default profile

Classic Light, 248dp keyboard height, 18sp key text, 5dp gap, 9dp radius, opaque appearance, rounded filled keys, subtle 100ms press animation, auto-capitalization and double-space period enabled. Toolbar, clipboard, emoji, number row, vibration and sound are off by default.
