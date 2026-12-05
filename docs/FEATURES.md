# Tein Keyboard V2.1 — Feature matrix

Status di bawah berarti fitur terdapat di source. Belum ada klaim bahwa fitur telah lolos build atau uji perangkat.

## IME and typing

| Area | Implementasi V2.1 |
|---|---|
| Android IME | InputMethodService, system picker, settings activity |
| Input fields | Text, email, URL, number, phone |
| Letter layouts | QWERTY, AZERTY, QWERTZ, Dvorak, Colemak |
| Languages | English (US), Indonesia subtypes |
| Editing | Shift, double-tap caps lock, space, delete, repeat delete, enter/editor action |
| Text behavior | Cursor-driven capitalization, double-space period |
| Cursor | Horizontal cursor movement by sliding on spacebar |
| Long press | Accent popup for common Latin vowels, n and c |
| Suggestions | Local prefix suggestions from a small bundled Indonesia/English seed word list |
| Autocorrect | Explicit local typo replacements only; not a full dictionary/spell checker |

## Themes and appearance

| Area | Implementasi V2.1 |
|---|---|
| Presets | 59 built-in color themes |
| Theme mode | System / Light / Dark; paired variants for Classic, iOS and Material You |
| Glass | Liquid Glass, Liquid Glass Light/Blue, Frosted Glass/Light, Clear Glass |
| Other looks | AMOLED, graphite, carbon, steel, metallic, ocean, arctic, mint, forest, rose, sunset, neon, cyberpunk, synthwave, terminal, paper, sand, mocha, retro, clay and more |
| Geometry | Rounded, squircle, pill, square, flat |
| Key styles | Filled, Glass, Outline, Minimal, Raised, Metal, Gradient |
| Fonts | System, Rounded, Serif, Monospace, Bold |
| Photo background | User-picked image through Storage Access Framework |
| Dimensions | Height, width, text size, key spacing, corner radius |
| Effects | Opacity, gradients, highlight/outline, raised keycap and press animation |

## Layout and utilities

| Area | Implementasi V2.1 |
|---|---|
| Width mode | Normal / compact width; one-handed Left and Right |
| Smartbar | Suggestion strip plus optional clipboard, emoji, IME switch and settings actions |
| Clipboard | Opt-in private text history, max 20 entries, scrolling, clear |
| Emoji | 6 kategori, tab emoji terbaru, grid yang dapat di-scroll, dan riwayat terbaru disimpan lokal |
| Number row | Optional |
| Sound/haptics | Optional system key sound and View haptic feedback |
| Backup | Export/import of appearance and behavior preferences in JSON; excludes clipboard, recent emoji and photo URI |
| Privacy | No INTERNET permission; password, IME_FLAG_NO_PERSONALIZED_LEARNING and TYPE_TEXT_FLAG_NO_SUGGESTIONS fields suppress local learning tools |

App-managed autocomplete fields (TYPE_TEXT_FLAG_AUTO_COMPLETE) also suppress the keyboard's own suggestions and typo correction to avoid competing with the target app.

## Gesture safety

Long-press accents are cancelled when the pointer leaves the pressed key area. Repeat delete stops when the pointer leaves the delete key or the input view detaches. Background photo bitmaps are downsampled and released when the keyboard view detaches.

## Defaults

Classic Light, QWERTY, standard width, one-handed Off, 248dp height, 18sp labels, 5dp gap, 9dp radius, 0% transparency, rounded-filled keys, System font, soft press animation. Suggestion bar, auto-capitalization, the small typo map, double-space period, cursor slide, long-press accents and repeat delete are on. Clipboard, extra toolbar, emoji button, number row, vibration and sound are off.

## Not yet implemented

1. Full Indonesian/English dictionaries, mature spell-check, contextual next-word prediction and learned personalization.
2. Swipe/glide typing with path decoding.
3. Split and floating keyboard modes.
4. Custom per-key theme editor, artwork per key, custom keys and custom rows.
5. Emoji search, GIFs and stickers.
6. Voice input, handwriting and translation.
7. Calculator/notepad/conversion panels.
8. Custom sound packs, key trails, animated pets and other decoration effects.
9. Full backup of images/themes and portable profile management.
10. Virtual accessibility nodes for each Canvas key and full TalkBack navigation.
