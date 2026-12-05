# Tein Keyboard V5 — Feature matrix

Dokumen ini membedakan fitur yang sudah ada di source dari pengujian perangkat yang belum dilakukan.

## UI, themes and appearance

| Area | Implementasi V5 |
|---|---|
| Main screen | Dashboard preview-first dengan tombol aktivasi dan pemilih IME |
| Navigation | Tab Keyboard, Tema, Setelan |
| Theme gallery | Grid dua kolom, preview keyboard native, search dan filter |
| App theme | System / Light / Dark |
| Presets | 60 built-in themes |
| Glass family | Liquid Glass, Liquid Glass Light/Blue, Frosted Glass/Light, Clear Glass, Transparent/Light |
| Other themes | AMOLED, Graphite, Carbon, Steel, Ocean, Mint, Forest, Rose, Sunset, Neon, Cyberpunk, Material You, Paper, Sand, Mocha, Retro, Clay, dan lainnya |
| Key geometry | Rounded, Squircle, Pill, Square, Flat |
| Key styles | Filled, Glass, Outline, Minimal, Raised, Metal, Gradient |
| Fonts | System, Rounded, Serif, Monospace, Bold |
| Background | User-selected photo via Android Document Picker |
| Dimensions | Height, width, transparency, text size, key gap, radius |
| Effects | Alpha layers, gradients, specular highlights, outlines, press animation |

Theme previews use the actual Canvas keyboard renderer, not static theme-name text. Liquid Glass is a rendering simulation with translucent fills and highlight layers; Android 10 does not provide the newer system backdrop-blur API.

## IME and typing

| Area | Implementasi V5 |
|---|---|
| Android IME | InputMethodService, system picker, settings activity |
| Input fields | Text, email, URL, number, phone |
| Letter layouts | QWERTY, AZERTY, QWERTZ, Dvorak, Colemak |
| Languages | English (US), Indonesia subtypes |
| Editing | Shift, caps lock, space, delete, repeat delete, editor action |
| Text behavior | Cursor-driven capitalization |
| Cursor | Optional spacebar cursor gesture |
| Delete gesture | Optional swipe-left from delete key |
| Long press | Optional Latin accent popup |
| Suggestions | Small local Indonesian/English seed vocabulary |
| Autocorrect | Explicit typo-map replacements only |

## Utilities

| Area | Implementasi V5 |
|---|---|
| Smartbar | Slim top row; suggestions can be switched off |
| Toolbar | Enabled by default; clipboard/emoji shortcuts remain opt-in |
| Clipboard | Opt-in local history, max 20 entries |
| Emoji | 6 categories, recent emoji up to 24 |
| Number row | Optional, off by default |
| Sound/haptics | Optional |
| Backup | Allowlisted JSON export/import |
| Privacy | No INTERNET permission; sensitive fields suppress suggestion/clipboard collection |

## Fresh-install defaults

Liquid Glass, System mode, QWERTY, rounded keycaps, standard width, 248dp height and 24% transparency. A slim toolbar/smartbar is enabled; clipboard, emoji, number row, vibration, sound, typo correction and optional gestures are off. The keyboard remains feature-light.

During one-time V5 migration, old Classic Light/Dark default values are moved to Liquid Glass; custom non-Classic theme choices are preserved. Explicit user settings remain intact.

## Privacy

Clipboard history is opt-in and only monitored while enabled, the IME view is active, and the current field is not recognized as sensitive. JSON backup excludes clipboard contents, recent emoji and photo URI. The manifest has no INTERNET permission and disables Android Auto Backup.

App-managed autocomplete fields suppress the keyboard's own suggestions and typo correction to avoid competing with the target app.

## Not yet implemented

1. Full Indonesian/English dictionaries, mature spell-check, contextual prediction.
2. Glide/swipe typing with path decoding.
3. Split/floating keyboard modes.
4. Per-key theme editor and custom key layouts.
5. Emoji search, GIFs and stickers.
6. Voice input, handwriting and translation.
7. Calculator/notepad panels.
8. Custom sound packs and key trails.
9. Portable photo/theme-profile backup.
10. Virtual accessibility nodes for each Canvas key.

## QA status

A successful Gradle build does not replace device testing. See `QA_CHECKLIST.md` before claiming stability.
