# Galaxy DIAG

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy DIAG adalah aplikasi root yang menyiapkan koneksi pengukuran modem pada perangkat Samsung Galaxy. Saat dibuka, aplikasi mengirim permintaan izin DIAG dan memeriksa koneksi ke modem (MPSS), lalu memungkinkan Anda meluncurkan Network Signal Guru (NSG) dengan **Buka NSG**.

## Persyaratan

- Perangkat Samsung Galaxy yang kompatibel dengan Android 17 (API 37) atau lebih baru (`minSdk = 37`, `targetSdk = 37`)
- Lingkungan root yang berfungsi seperti KernelSU
- Network Signal Guru terpasang terpisah untuk pengukuran

Pada perangkat yang tidak didukung akan tampil pemberitahuan ketidakcocokan; jika versi One UI gagal dibaca, ketuk **Coba lagi**. Pembaruan OS atau modem dapat memengaruhi kompatibilitas meski pada model yang sama.

## Pemasangan dan Penggunaan

1. Pasang APK bertanda tangan dari [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) atau [Releases](https://github.com/OneUI-Mods/galaxy-diag/releases).
2. **Berikan akses root ke Galaxy DIAG** di KernelSU atau pengelola root Anda (jika `su` disembunyikan, izinkan sebelum membuka aplikasi pertama kali).
3. Buka Galaxy DIAG; persiapan koneksi dapat memakan waktu lebih dari sepuluh detik.
4. Setelah kartu menunjukkan siap untuk pengukuran, ketuk **Buka NSG**.

Gunakan **Periksa status** untuk mengecek koneksi, dan **Terapkan ulang** jika muncul koneksi sebagian.

## Penerapan Otomatis Saat Boot dan Pencabutan

**Terapkan saat boot** aktif secara default, menerapkan izin DIAG sekali setelah boot atau pembaruan aplikasi (hingga dua percobaan ulang jika gagal). Pengaturan nonaktif yang tersimpan tetap dipertahankan.

Pilih **Cabut izin DIAG → Cabut** untuk menonaktifkan penerapan otomatis dan memutus koneksi. **Meskipun penerapan saat boot mati, membuka Galaxy DIAG akan menerapkan kembali izin DIAG** — biarkan aplikasi tertutup sampai pengukuran berikutnya agar tetap nonaktif.

## Tampilan dan Bahasa yang Didukung

Menggunakan Material 3 dengan tema default sistem, terang, dan gelap, dukungan **Material You**, serta tampilan layar penuh **Lisensi sumber terbuka** dengan pencarian dan salin teks.

### Bahasa yang Didukung

Aplikasi mendukung 10 bahasa berikut secara penuh. Pada Android 13 ke atas, bahasa aplikasi dapat dipilih terpisah dari bahasa sistem melalui **Pengaturan → Aplikasi → Galaxy DIAG → Bahasa**.

- Inggris (`en`)
- Jepang (`ja`)
- Korea (`ko`)
- Tionghoa Sederhana (`zh-CN`)
- Tionghoa Tradisional (`zh-TW`)
- Rusia (`ru`)
- Portugis (Brasil) (`pt-BR`)
- Indonesia (`id`)
- Turki (`tr`)
- Spanyol (`es`)

## Baterai, Privasi, dan Ukuran APK

Tidak menjalankan layanan persisten, pemantauan berkala, maupun permintaan jaringan; proses pembantu root segera berhenti setelah operasi selesai. APK rilis menggunakan R8, membuang metadata yang tidak perlu, hanya menyertakan 10 bahasa yang didukung, dan menggunakan penandatanganan V2/V3.

## Lisensi dan Dokumentasi Terkait

Galaxy DIAG dirilis di bawah [MIT License](../LICENSE). Laporkan kendala di [Issues](https://github.com/OneUI-Mods/galaxy-diag/issues). Ini bukan aplikasi resmi Samsung.

- [Panduan pengembang (pengembangan, penandatanganan, dan validasi)](DEVELOPMENT.md)
- [Analisis perilaku DIAG dan perbandingan firmware](qualcomm-diag-firmware-comparison.md)
- [Lingkungan build](build-environment.md)

[Katalog aplikasi OneUI Mods](https://github.com/OneUI-Mods)

## Dukung pengembangan

Jika proyek ini bermanfaat bagi Anda, Anda bisa mendukung pengembangannya melalui [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Dukung pengembangan](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
