# Tein Keyboard V2.1

Keyboard Android native yang ringan, offline, dan dapat dikustomisasi. Aplikasi memakai Android Input Method Framework (IME), bukan WebView atau keyboard simulasi.

## Status V2.1

Source V2.1 telah disusun pada branch main. Versi aplikasi: 2.1.0 (versionCode 3). Source sudah ditinjau secara statis, tetapi belum menjalani Gradle build, instalasi, atau pengujian perangkat. Checklist QA ada di docs/QA_CHECKLIST.md.

## Fitur V2.1 yang tersedia di source

- Keyboard native dengan input huruf, simbol, angka, telepon, email, dan URL.
- Layout huruf QWERTY, AZERTY, QWERTZ, Dvorak, dan Colemak.
- Subtype English (US) dan Indonesia.
- 59 preset warna termasuk iOS Light/Dark, Liquid Glass, Frosted Glass, AMOLED, Material You, Neon, Metal, dan tema warna lainnya.
- Mode tema System, Light, dan Dark untuk pasangan tema yang mendukung.
- Bentuk tombol Rounded, Squircle, Pill, Square, dan Flat.
- Gaya tombol Filled, Glass, Outline, Minimal, Raised, Metal, dan Gradient.
- Font tombol System, Rounded, Serif, Monospace, dan Bold.
- Pengaturan tinggi, lebar, jarak, radius, transparansi, ukuran teks, serta kecepatan animasi.
- Mode satu tangan Left/Right dengan pengaturan lebar.
- Latar foto sendiri melalui Android Document Picker; tidak memakai permission storage luas.
- Smartbar dengan suggestion bar, akses clipboard, emoji, pengaturan, dan pergantian IME.
- Saran kata offline dari seed lexicon Indonesia/Inggris dan koreksi typo umum yang terbatas.
- Kapitalisasi otomatis, double-space period, double-tap Shift untuk caps lock, long-press aksen Latin, repeat backspace, serta geser spacebar untuk menggerakkan kursor.
- Clipboard history lokal opsional, panel emoji dengan 6 kategori dan riwayat emoji terbaru lokal, number row, suara, dan haptic feedback.
- Ekspor/impor preferensi melalui file JSON. Isi clipboard tidak ikut diekspor.

## Default

Tampilan awal sengaja sederhana: Classic Light, QWERTY, tombol rounded-filled, tinggi 248dp, lebar 100%, ukuran label 18sp, jarak 5dp, radius 9dp, transparansi 0%, dan animasi tekan halus. Suggestion bar, kapitalisasi otomatis, autocorrect seed, titik otomatis, cursor slide, long-press aksen dan repeat backspace aktif. Clipboard, emoji, toolbar tambahan, number row, getaran, dan suara nonaktif secara default. Smartbar suggestion tetap dapat tampil tanpa mengaktifkan toolbar tambahan.

## Batas kemampuan fitur mengetik

Suggestion/autocorrect V2 memakai daftar kata bawaan kecil untuk Indonesia dan Inggris, bukan kamus penuh. Koreksi otomatis hanya memakai pasangan typo eksplisit; tidak menggunakan model bahasa besar dan tidak mengirim teks ke server. Glide/swipe typing antarkey, prediksi kontekstual yang matang, serta kamus bahasa lengkap belum tersedia.

Long-press aksen hanya menyediakan beberapa varian Latin umum. Mode satu tangan tersedia; floating dan split keyboard belum tersedia. Panel emoji memiliki 6 kategori, riwayat emoji terbaru lokal, dan scroll pada grid; pencarian, GIF, serta sticker belum tersedia.

## Privasi dan permission

Manifest tidak meminta INTERNET, RECORD_AUDIO, CAMERA, READ_CONTACTS, storage, overlay, atau permission clipboard khusus. Haptic feedback memakai API View sehingga tidak memerlukan permission VIBRATE. Layanan IME dilindungi permission sistem BIND_INPUT_METHOD.

Clipboard history nonaktif secara default, dibatasi maksimal 20 item, hanya memantau perubahan saat input view aktif dan opsi diaktifkan, serta dinonaktifkan pada variasi password yang dikenali dan kolom yang mengirim flag Android no-personalized-learning/no-suggestions. Data tersimpan pada private SharedPreferences dan dapat dihapus dari panel clipboard. Riwayat emoji terbaru juga tersimpan lokal dan tidak ikut ekspor JSON; Android Auto Backup dinonaktifkan.

Gambar latar dipilih melalui Storage Access Framework dan akses diberikan untuk dokumen yang dipilih pengguna. Aplikasi tidak meminta akses seluruh penyimpanan. File backup hanya memuat preferensi yang diizinkan; tidak memuat teks clipboard atau URI foto lokal.

Seperti semua keyboard pihak ketiga, IME secara teknis memproses karakter yang diketik agar dapat mengirimkannya ke aplikasi tujuan. Source ini tidak memiliki permission internet dan tidak mengirim teks ke server. Pengguna tetap harus mengaktifkan keyboard melalui pengaturan Android dan mempercayai IME yang dipilih.

## Batasan visual

Android 10 tidak menyediakan API system backdrop blur seperti RenderEffect yang diperkenalkan pada API 31. Karena itu, Liquid Glass menggunakan transparansi, gradasi, highlight, dan outline; bukan blur sistem sungguhan. Latar foto dan transparansi window IME tetap perlu diuji pada beberapa aplikasi dan perangkat.

## Belum termasuk

Glide/swipe typing, kamus lengkap dan prediksi kontekstual, layout split/floating, editor tema per tombol, gambar/artwork per tombol, custom key/row editor, emoji search, GIF/sticker, voice typing, handwriting, translation, calculator/notepad tools, custom sound packs, dan aksesibilitas virtual-key nodes untuk TalkBack belum diimplementasikan.

## Toolchain

- Kotlin + Android SDK
- Minimum SDK: 29 (Android 10)
- Compile/target SDK: 35
- Android Gradle Plugin: 8.7.2
- Kotlin Gradle Plugin: 2.1.20
- Gradle: 8.9
- JDK: 17
- Package ID: com.tein.keyboard

Tidak ada library runtime pihak ketiga.

## Build

Task Gradle: :app:assembleDebug

APK debug: app/build/outputs/apk/debug/app-debug.apk

Tidak ada build atau workflow yang dijalankan dalam update V2.1 ini.

## Aktivasi

1. Instal APK.
2. Buka Tein Keyboard dan tekan **Aktifkan keyboard**.
3. Aktifkan Tein Keyboard di pengaturan metode input Android.
4. Tekan **Pilih keyboard aktif**.
5. Sesuaikan tampilan dan fitur dari aplikasi atau halaman pengaturan IME Android.

## Dokumentasi

- docs/FEATURES.md — matriks fitur source V2.1 dan yang belum tersedia.
- docs/ARCHITECTURE.md — arsitektur, input, rendering, dan privasi.
- docs/QA_CHECKLIST.md — pengujian sebelum menyebut APK stabil.
