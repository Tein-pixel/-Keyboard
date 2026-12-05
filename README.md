# Tein Keyboard V3

Keyboard Android native berbasis Android Input Method Framework (IME). Offline, tanpa WebView, dan tidak memiliki integrasi AI atau pengiriman teks ke server.

## Status

- Versi: **3.0.0** — versionCode 4
- Package: `com.tein.keyboard`
- Minimum Android: 10 (API 29)
- Target/Compile SDK: 35
- Toolchain: JDK 17, Gradle 8.9, AGP 8.7.2, Kotlin Gradle Plugin 2.1.20

Source V3 sudah diperbarui di branch `main`. Source telah diperiksa secara statis, tetapi belum menjalani Gradle build, instalasi, atau uji perangkat.

## Tampilan

- Halaman aplikasi diringkas: preview keyboard, kontrol mode tema, tombol aktivasi, dan kelompok pengaturan yang dapat dibuka saat dibutuhkan.
- Tidak menggunakan tumpukan kartu besar atau paragraf penjelasan panjang.
- Mode aplikasi dan keyboard: Sistem, Terang, Gelap.
- 60 preset warna, termasuk Liquid Glass, Frosted Glass, Clear Glass, Transparent, AMOLED, iOS, Material You, dan tema warna lainnya.
- Preset cepat Classic, Liquid Glass, dan Transparent.
- Bentuk Rounded, Squircle, Pill, Square, Flat; gaya Filled, Glass, Outline, Minimal, Raised, Metal, Gradient.
- Font System, Rounded, Serif, Monospace, Bold.
- Kontrol tinggi, lebar, transparansi, ukuran label, jarak, radius, dan animasi.
- Latar foto melalui Android Document Picker.

Liquid Glass memakai warna alpha, gradasi, highlight, dan outline. Android 10 tidak menyediakan system backdrop blur modern, sehingga efek blur latar bukan blur sistem sungguhan.

## Mengetik

- Layout QWERTY, AZERTY, QWERTZ, Dvorak, Colemak.
- Subtype English (US) dan Indonesia.
- Layout khusus untuk teks, email, URL, angka, dan telepon.
- Kapitalisasi sesuai posisi kursor, Shift/caps lock, editor action, dan repeat backspace.
- Saran kata dan koreksi typo offline dengan daftar kecil; keduanya opsional dan mati secara default.
- Double-space period, cursor slide, long-press aksen, swipe-delete kata sebelumnya; semuanya opsional.
- Swipe-delete hanya aktif setelah dihidupkan, dan membutuhkan gerakan kiri yang jelas dimulai dari tombol hapus.

## Alat tambahan

- Toolbar, clipboard history lokal, emoji, dan baris angka tersedia sebagai pilihan.
- Panel emoji memiliki 6 kategori, tab Terbaru dengan maksimal 24 emoji, dan scroll.
- Clipboard history dibatasi 20 item, mati secara default, dan tidak berjalan pada kolom sensitif yang dikenali.
- Ekspor/impor preferensi JSON melalui pemilih dokumen. Data clipboard, riwayat emoji, serta URI foto lokal tidak ikut diekspor.

## Default instalasi baru

Keyboard pertama kali aktif dalam mode minimal:

- Classic mengikuti mode Sistem, QWERTY, rounded-filled, 248dp.
- Tidak ada suggestion bar, toolbar, clipboard, emoji, atau baris angka.
- Tidak ada autocorrect, double-space period, cursor gesture, popup aksen, atau swipe-delete.
- Kapitalisasi otomatis, repeat backspace, dan animasi tekan yang ringan tetap aktif.
- Transparansi 0%. Liquid Glass dan Transparent tersedia, tetapi tidak dipaksakan sebagai tema awal.

Pengaturan dapat diubah kapan saja. Tombol reset mengembalikan perilaku minimal ini.

## Privasi dan permission

Manifest tidak meminta INTERNET, microphone, camera, contacts, storage luas, overlay, atau permission clipboard khusus. IME dilindungi `BIND_INPUT_METHOD`. Android Auto Backup dinonaktifkan. Riwayat emoji disimpan lokal di SharedPreferences; backup JSON menggunakan allowlist dan tidak membawa clipboard maupun URI foto lokal.

Seperti keyboard pihak ketiga lain, IME menerima karakter yang sedang diketik untuk mengirimkannya ke aplikasi tujuan. Source ini tidak memiliki permission internet dan tidak mengirim teks ke server. Tetap aktifkan hanya keyboard yang kamu percaya.

## Belum tersedia

Glide/swipe typing dengan decoding jalur, kamus penuh dan spell-check matang, prediksi kontekstual, split/floating keyboard, editor tema per tombol, GIF/sticker, pencarian emoji, voice typing, handwriting, penerjemah, notepad/calculator panel, custom sound pack, dan virtual accessibility nodes TalkBack belum diimplementasikan.

## Build

Task: `:app:assembleDebug`

APK debug: `app/build/outputs/apk/debug/app-debug.apk`

Tidak ada build atau workflow yang dijalankan dalam update V3 ini.

## Aktivasi

1. Instal APK.
2. Tekan **Aktifkan** dan aktifkan Tein Keyboard di pengaturan metode input Android.
3. Tekan **Pilih default** lalu pilih Tein Keyboard.
4. Gunakan tampilan standar atau buka bagian pengaturan yang ingin diubah.

Dokumentasi: `docs/FEATURES.md`, `docs/ARCHITECTURE.md`, `docs/QA_CHECKLIST.md`.
