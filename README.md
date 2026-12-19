# Ngajik Yuk Guys

Aplikasi belajar mengaji untuk anak dan dewasa: tuntunan wudhu & sholat dengan bimbingan langkah demi langkah, jenis-jenis sholat, huruf hijaiyah, Iqro' 1–6, tajwid, 30 juz dengan suara qari dan terjemahan (Indonesia, Inggris, Jerman), Juz Amma, hafalan, doa, zikir, Yasin, Tahlil, Asmaul Husna, kalender hijriah, kalkulator zakat, jadwal sholat, adzan lengkap, pengingat sebelum sholat, arah kiblat, dan masjid terdekat.

Teks Al-Qur'an 30 juz tersimpan di aplikasi sehingga bisa dibaca tanpa internet; audio murottal bisa diunduh per surah untuk didengar offline.

Suara adzan (Makkah & Ahmad Al-Nufais) diambil dari proyek Muezzin (lisensi MIT), lihat `web/LICENSE-adzan-audio.txt`.

© 2026 Rahli Permata S. Gratis, tidak untuk diperjualbelikan. Lihat `web/LISENSI.txt`.

## Isi repositori

| Folder | Isi |
|---|---|
| `android/` | Proyek Android Studio (Java). minSdk 23 (Android 6.0), targetSdk 36 (syarat Google Play). |
| `web/` | Versi web/PWA. Bisa dipasang di iPhone lewat Safari › Bagikan › Tambah ke Layar Utama. |
| `.github/workflows/build.yml` | Otomatis membuat file **AAB** (Play Store) dan **APK**, lalu menerbitkan versi web ke GitHub Pages. |

## Langkah 1 — Unggah ke GitHub

1. Buat repositori baru di github.com, misalnya `ngaji-yuk`.
2. Unggah semua isi folder ini (termasuk folder `.github`).

## Langkah 2 — Isi kunci tanda tangan (Secrets)

Buka repositori › **Settings › Secrets and variables › Actions › New repository secret**, lalu buat empat secret:

| Nama | Isi |
|---|---|
| `KEYSTORE_BASE64` | isi file keystore yang sudah diubah ke base64 |
| `KEYSTORE_PASSWORD` | kata sandi keystore |
| `KEY_ALIAS` | alias kunci |
| `KEY_PASSWORD` | kata sandi kunci |

Simpan file keystore dan kata sandinya baik-baik. Jangan unggah keystore ke repositori.

## Langkah 3 — Aktifkan GitHub Pages

**Settings › Pages › Source: GitHub Actions.** Setelah build selesai, versi web ada di `https://<nama-akun>.github.io/ngaji-yuk/`.

## Langkah 4 — Ambil hasil build

Tab **Actions** › pilih build terbaru › bagian **Artifacts** › unduh `NgajiYuk-2.6.x`. Isinya:

- `app-release.aab` → diunggah ke Google Play Console
- `app-release.apk` → bisa langsung dipasang di HP

Setiap kali ada perubahan yang di-push ke `main`, nomor versi naik otomatis.

## Langkah 5 — Google Play Console

1. Daftar akun developer (biaya sekali US$25).
2. Buat aplikasi, isi listing toko, kebijakan privasi, dan formulir Keamanan Data (aplikasi memakai lokasi untuk jadwal sholat & kiblat, tidak mengumpulkan data pengguna).
3. Unggah `app-release.aab` ke **Pengujian tertutup**. Akun pribadi baru wajib menguji dengan minimal 12 penguji selama 14 hari sebelum bisa terbit ke Produksi.
4. Aktifkan **Play App Signing** (bawaan). Keystore di Secrets dipakai sebagai *upload key*.
