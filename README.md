# Tein Keyboard

Keyboard Android native untuk Android 10+ dengan fokus pada pengalaman mengetik yang ringan, offline, dan dapat dikustomisasi.

## Status

Fondasi proyek dan MVP awal. Aplikasi menggunakan Android Input Method Framework (InputMethodService), bukan WebView atau keyboard simulasi.

## Fitur fondasi

- Keyboard QWERTY native: huruf, angka/simbol, spasi, hapus, enter, shift, dan pindah IME.
- Preset visual: Classic Light/Dark, iOS Light/Dark, Liquid Glass, Frosted Glass, AMOLED, Ocean, Midnight, Lavender, Mint, Sunset, Neon, Material, Monochrome, dan Transparent.
- Pengaturan tinggi keyboard, ukuran teks tombol, transparansi, bentuk sudut, dan gaya tombol.
- Animasi tekan tombol yang ringan.
- Panel emoji sederhana dan clipboard history yang dapat diaktifkan sendiri.
- Opsi number row, toolbar, getar, dan suara.
- Tidak meminta izin internet; data pengaturan dan clipboard disimpan lokal.

## Toolchain

- Kotlin + Android SDK
- Minimum SDK: 29 (Android 10)
- Compile/target SDK: 35
- Android Gradle Plugin: 8.7.3
- Gradle: 8.9
- JDK: 17

Tidak ada dependensi library pihak ketiga. Proyek sengaja dibuat ringan dan mudah diproses AndroidForge.

## Build

Buka repository ini di AndroidForge atau lingkungan Android Gradle yang menggunakan JDK 17 dan Gradle 8.9, lalu jalankan task :app:assembleDebug.

APK debug dihasilkan di:

app/build/outputs/apk/debug/app-debug.apk

## Aktivasi keyboard

1. Instal APK.
2. Buka Tein Keyboard, tekan **Aktifkan Keyboard**.
3. Aktifkan Tein Keyboard pada pengaturan sistem.
4. Tekan **Pilih Keyboard** lalu pilih Tein Keyboard.
5. Atur tampilan dan fitur dari aplikasi.

## Privasi

Keyboard memproses teks secara lokal dan tidak memiliki permission INTERNET. Clipboard history nonaktif secara default, hanya aktif setelah pengguna menyalakannya, dan dapat dihapus dari panel clipboard. Keyboard menyembunyikan akses clipboard saat kolom password terdeteksi.

## Catatan Liquid Glass

Android 10 tidak menyediakan API blur latar sistem seperti RenderEffect (API 31). Tema Liquid Glass menggunakan panel semi-transparan, highlight, outline, dan lapisan glossy agar tetap kompatibel dengan Android 10.

## Rencana pengembangan

Paket fitur lanjutan yang dapat ditambahkan bertahap: kamus dan koreksi otomatis offline, saran kata kontekstual, swipe typing, layout multi-bahasa, one-handed/floating/split layout, import/export tema, dictionary packs, serta voice input melalui integrasi yang dipilih pengguna.

## Lisensi

Source code proyek ini ditulis untuk Tein Keyboard. Jika mengambil inspirasi atau menambahkan library/asset eksternal, cantumkan lisensi masing-masing di folder licenses/.
