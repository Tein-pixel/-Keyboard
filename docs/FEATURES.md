# Tein Keyboard V3 — Feature matrix

Fitur di bawah sudah terdapat di source. Ini bukan pernyataan bahwa seluruh fitur sudah lolos build atau uji perangkat.

## IME and typing

| Area | Implementasi V3 |
|---|---|
| Android IME | InputMethodService, system picker, settings activity |
| Input fields | Text, email, URL, number, phone |
| Letter layouts | QWERTY, AZERTY, QWERTZ, Dvorak, Colemak |
| Languages | English (US), Indonesia subtypes |
| Editing | Shift, caps lock, space, delete, repeat delete, editor action |
| Text behavior | Cursor-driven capitalization |
| Cursor | Optional horizontal movement by sliding on spacebar |
| Delete gesture | Optional swipe-left from delete key to remove previous word |
| Long press | Optional accent popup for common Latin vowels, n and c |
| Suggestions | Optional local prefix suggestions from small Indonesian/English seed lists |
| Autocorrect | Optional explicit local typo replacements only; not a full spell checker |

## UI, themes and appearance

| Area | Implementasi V3 |
|---|---|
| App settings UI | Compact preview-first screen, collapsible sections, plain preference rows and minimal copy |
| App theme | System / Light / Dark with matching status/navigation bar icon contrast |
| Keyboard theme mode | System / Light / Dark |
| Presets | 60 built-in color themes |
| Quick presets | Classic, Liquid Glass and Transparent |
| Glass | Liquid Glass / Light / Blue, Frosted Glass / Light, Clear Glass, Transparent / Light |
| Other looks | AMOLED, graphite, carbon, steel, metallic, ocean, arctic, mint, forest, rose, sunset, neon, cyberpunk, synthwave, terminal, paper, sand, mocha, retro, clay and more |
| Geometry | Rounded, squircle, pill, square, flat |
| Key styles | Filled, Glass, Outline, Minimal, Raised, Metal, Gradient |
| Fonts | System, Rounded, Serif, Monospace, Bold |
| Photo background | User-picked image through Storage Access Framework |
| Dimensions | Height, width, text size, key spacing, corner radius |
| Effects | Opacity, gradients, highlights, outline, raised keycap and subtle press animation |

## Layout and utilities

| Area | Implementasi V3 |
|---|---|
| Width mode | Normal / compact width; one-handed Left and Right |
| Smartbar | Hidden on a fresh install; optional suggestions, clipboard, emoji, IME switch and settings |
| Clipboard | Opt-in private text history, max 20 entries, scrolling, clear |
| Emoji | 6 categories, local Recents up to 24 entries, scrollable panel |
| Number row | Optional and off by default |
| Sound/haptics | Optional system key sound and View haptic feedback |
| Backup | Allowlisted preference JSON; excludes clipboard, recent emoji and photo URI |
| Privacy | No INTERNET permission; sensitive fields suppress local suggestions and clipboard capture |

App-managed autocomplete fields (`TYPE_TEXT_FLAG_AUTO_COMPLETE`) suppress the keyboard's own suggestions and typo correction to avoid competing with the target app.

## Fresh-install defaults

Classic theme follows System Light/Dark, QWERTY, standard width, one-handed Off, 248dp height, 18sp labels, 5dp gap, 9dp radius, 0% transparency, rounded-filled keys and System font.

Enabled: cursor-driven capitalization, held-delete repeat, subtle key animation.

Disabled: smartbar/suggestions, autocorrect, double-space period, cursor slide, long-press accents, swipe-delete, toolbar, clipboard, emoji, number row, vibration, sound.

## Privacy details

Clipboard history is off by default and only monitored while enabled, the IME view is active and the current field is not recognized as sensitive. JSON backup uses an explicit allowlist. The manifest has no INTERNET permission and disables Android Auto Backup.

## Not yet implemented

1. Full Indonesian/English dictionaries, mature spell-check, contextual next-word prediction.
2. Glide/swipe typing with path decoding.
3. Split and floating keyboard modes.
4. Per-key theme editor, artwork per key, custom keys and custom rows.
5. Emoji search, GIFs and stickers.
6. Voice input, handwriting and translation.
7. Calculator/notepad/conversion panels.
8. Custom sound packs, key trails and animated decorations.
9. Portable image/theme profile backup.
10. Virtual accessibility nodes for each Canvas key and full TalkBack navigation.

## QA notes

All feature rows above describe source implementation only. Build, touch behavior, rendering, accessibility, memory, latency and battery still need device testing. See `QA_CHECKLIST.md`.
