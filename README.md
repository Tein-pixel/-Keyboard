# Tein Keyboard

Keyboard Android native yang ringan, offline, dan dapat dikustomisasi. Aplikasi memakai Android Input Method Framework (IME), bukan WebView atau keyboard simulasi.

## Status

MVP awal sudah disusun di repository. Source belum menjalani build Gradle atau pengujian pada perangkat; checklist verifikasi ada di docs/QA_CHECKLIST.md.

## Fitur yang sudah ada di source

- Keyboard QWERTY native dengan huruf, simbol, angka, spasi, hapus, shift, enter, dan tombol pindah keyboard.
- Penyesuaian layout untuk input teks, email, URL, angka, dan telepon.
- Subtype English (US) dan Indonesia; label spacebar mengikuti bahasa aktif.
- Kapitalisasi otomatis sesuai metadata kolom teks dan opsi titik otomatis setelah dua spasi.
- 17 preset: Classic Light/Dark, iOS Light/Dark, Liquid Glass, Liquid Glass Light, Frosted Glass, AMOLED, Ocean, Midnight, Lavender, Mint, Sunset, Neon, Material, Monochrome, dan Transparent.
- Bentuk tombol Rounded, Squircle, Pill, Square, dan Flat.
- Gaya tombol Filled, Glass, Outline, dan Minimal.
- Pengaturan tinggi keyboard, transparansi, ukuran teks, jarak antar tombol, radius tombol, serta kecepatan animasi.
- Animasi tekan, haptic feedback, dan suara tombol yang dapat diatur.
- Fitur opsional: toolbar, clipboard history lokal, panel emoji, dan baris angka.

## Default

Tampilan awal sengaja sederhana: Classic Light, tombol rounded-filled, tinggi 248dp, ukuran label 18sp, jarak 5dp, radius 9dp, transparansi 0%, dan animasi tekan halus. Toolbar, clipboard, emoji, baris angka, getaran, dan suara nonaktif secara default. Kapitalisasi otomatis dan titik otomatis aktif.

## Privasi dan permission

Manifest tidak meminta INTERNET, RECORD_AUDIO, CAMERA, READ_CONTACTS, penyimpanan, overlay, atau permission clipboard khusus. Haptic feedback memakai API View sehingga tidak memerlukan permission VIBRATE. Layanan IME dilindungi permission sistem BIND_INPUT_METHOD.

Clipboard history nonaktif secara default, dibatasi maksimal 20 item, hanya memantau perubahan saat keyboard sedang tampil dan opsi diaktifkan, serta dinonaktifkan pada variasi kolom password yang dikenali. Data disimpan di private SharedPreferences dan dapat dihapus dari panel clipboard.

Seperti semua keyboard pihak ketiga, IME secara teknis memproses karakter yang diketik agar dapat mengirimkannya ke aplikasi tujuan. Source ini tidak memiliki permission internet dan tidak mengirim teks ke server. Pengguna tetap harus mengaktifkan keyboard melalui pengaturan Android dan mempercayai IME yang dipilih.

## Batasan visual

Android 10 tidak menyediakan API system backdrop blur seperti RenderEffect yang diperkenalkan pada API 31. Karena itu, Liquid Glass menggunakan transparansi, gradasi, highlight, dan outline; bukan blur sistem sungguhan. Transparansi aktual tetap perlu diuji pada beberapa aplikasi karena window IME dikelola sistem.

## Belum termasuk

Autocorrect berbasis kamus, saran kata/prediksi, swipe typing, editor tema kustom, impor/ekspor tema, gambar latar, floating/one-handed/split mode, GIF/sticker, voice typing, dan dukungan TalkBack per tombol belum diimplementasikan.

## Toolchain

- Kotlin + Android SDK
- Minimum SDK: 29 (Android 10)
- Compile/target SDK: 35
- Android Gradle Plugin: 8.7.2
- Kotlin Gradle Plugin: 2.1.20
- Gradle: 8.9
- JDK: 17

Tidak ada library runtime pihak ketiga. Proyek sengaja dibuat ringan agar mudah diproses AndroidForge.

## Build

Task Gradle: :app:assembleDebug

APK debug: app/build/outputs/apk/debug/app-debug.apk

Belum ada build atau workflow yang dijalankan untuk repository ini.

## Aktivasi

1. Instal APK.
2. Buka Tein Keyboard dan tekan **Aktifkan keyboard**.
3. Aktifkan Tein Keyboard di pengaturan metode input Android.
4. Tekan **Pilih keyboard aktif**.
5. Sesuaikan tema dan fitur dari aplikasi atau halaman pengaturan IME Android.

## Dokumentasi

- docs/FEATURES.md — matriks fitur sekarang dan rencana lanjutan.
- docs/ARCHITECTURE.md — arsitektur dan privasi.
- docs/QA_CHECKLIST.md — pengujian yang wajib dilakukan sebelum APK disebut stabil.
