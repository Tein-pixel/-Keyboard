# Tein Keyboard V5

Keyboard Android native berbasis Android Input Method Framework (IME). Offline, tanpa WebView, tanpa akun, dan tanpa layanan AI/server.

## Ringkasan V5

- Versi: **5.0.0** — versionCode 5
- Package: `com.tein.keyboard`
- Minimum Android: 10 (API 29)
- Target/Compile SDK: 35
- Toolchain: JDK 17, Gradle 8.9, AGP 8.7.2, Kotlin Gradle Plugin 2.1.20
- Branch: `main`

## UI dan navigasi

- Beranda fokus pada preview keyboard langsung dan tombol aktivasi/pemilihan IME.
- Navigasi bawah: Keyboard, Tema, Setelan.
- Setelan dikelompokkan dalam bagian yang dapat dibuka agar halaman tidak penuh teks.
- Mode tampilan Sistem, Terang, dan Gelap.
- Galeri tema dua kolom dengan preview keyboard yang dirender langsung, pencarian, dan filter kategori.
- Tidak lagi memakai daftar tema teks saja.

## Keyboard dan tema

- Tema awal V5: **Liquid Glass**, dipasangkan otomatis dengan mode terang/gelap.
- 60 preset tema lokal, termasuk Liquid Glass, Frosted Glass, Clear Glass, Transparent, AMOLED, iOS, Material You, Graphite, Ocean, Neon, dan lainnya.
- Bentuk Rounded, Squircle, Pill, Square, Flat.
- Gaya Filled, Glass, Outline, Minimal, Raised, Metal, Gradient.
- Font System, Rounded, Serif, Monospace, Bold.
- Pengaturan tinggi, lebar, transparansi, ukuran huruf, jarak, radius, latar foto, dan animasi.
- Liquid Glass memakai lapisan warna alpha, gradasi, highlight spekular, dan outline. Android 10 tidak menyediakan system backdrop blur modern; efek ini adalah simulasi visual, bukan blur sistem sungguhan.

## Mengetik

- Layout QWERTY, AZERTY, QWERTZ, Dvorak, Colemak.
- Subtype English (US) dan Indonesia.
- Layout khusus teks, email, URL, angka, dan telepon.
- Shift/caps lock, kapitalisasi sesuai posisi kursor, editor action, dan repeat backspace.
- Saran kata offline opsional dengan seed list kecil; bukan prediksi kontekstual penuh.
- Koreksi typo berupa peta lokal eksplisit; bukan spell checker penuh.
- Cursor slide, double-space period, long-press aksen, swipe-delete kata bersifat opsional.

## Alat

Toolbar dan saran kata aktif secara default sebagai bar tipis. Clipboard, emoji, baris angka, suara, dan getaran tetap opsional. Clipboard dibatasi 20 item dan tidak aktif pada kolom sensitif yang dikenali.

Pengaturan dapat diekspor/impor sebagai JSON melalui Document Picker. Clipboard, riwayat emoji, dan URI latar foto lokal tidak ikut diekspor.

## Default instalasi baru dan migrasi V5

- Liquid Glass dan mode Sistem.
- QWERTY, rounded keycaps, 248dp, lebar normal.
- Toolbar/smartbar tipis untuk akses dasar dan saran kata.
- Clipboard, emoji, baris angka, koreksi typo, double-space period, cursor gesture, popup aksen, dan swipe-delete tetap mati.
- Transparansi awal 24%.
- Saat upgrade dari V3, pengaturan pilihan pengguna dipertahankan. Tema Classic bawaan lama diganti ke Liquid Glass satu kali; pengaturan tema lain tidak ditimpa.
- Reset mengembalikan preset V5.

## Privasi

Manifest tidak meminta INTERNET, microphone, camera, contacts, storage luas, overlay, atau permission clipboard khusus. IME dilindungi `BIND_INPUT_METHOD`. Android Auto Backup dinonaktifkan. Source ini tidak mengirim teks ketikan ke server.

Seperti keyboard pihak ketiga lainnya, IME memproses karakter yang diketik agar dapat mengirimkannya ke aplikasi tujuan. Gunakan hanya keyboard yang kamu percaya.

## Build

Workflow GitHub Actions: `.github/workflows/android-build.yml`

Task: `:app:assembleDebug`

APK debug: `app/build/outputs/apk/debug/app-debug.apk`

Artifact workflow: `Tein-Keyboard-V5-debug` (masa simpan 14 hari).

## Aktivasi

1. Instal APK.
2. Tekan **Aktifkan** dan aktifkan Tein Keyboard pada pengaturan metode input Android.
3. Tekan **Pilih keyboard** dan pilih Tein Keyboard.
4. Gunakan preview dan galeri tema untuk mengatur tampilannya.

Dokumentasi teknis: `docs/FEATURES.md`, `docs/ARCHITECTURE.md`, dan `docs/QA_CHECKLIST.md`.
