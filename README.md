# TiketKu Android

Aplikasi Android untuk memesan tiket bus dan kereta (project PAM), dibangun dengan Kotlin dan Jetpack Compose. Aplikasi terhubung ke [TiketKu API](https://github.com/Riky900/0225_API_TiketKu).

## Fitur

**Pengguna**

- Splash, registrasi, login, dan logout
- Cari jadwal, urutkan berdasarkan harga atau durasi, lihat detail, lalu pesan tiket
- Riwayat dan detail tiket: bayar, ubah penumpang, batalkan, dan ekspor
- Salin kode booking dan detail tiket
- Penyimpanan tiket lokal per akun
- Profil pengguna

**Admin**

- Dashboard statistik
- Kelola rute, jadwal (dengan filter), dan pengguna

## Teknologi

| Bagian | Yang dipakai |
|---|---|
| Bahasa | Kotlin |
| UI | Jetpack Compose, Material 3, Navigation Compose |
| Arsitektur | ViewModel dan Repository |
| Jaringan | Retrofit, OkHttp, Gson |
| Keamanan | Penyimpanan token terenkripsi dan refresh token otomatis |
| Versi Android | minSdk 24, targetSdk 34 |

## Cara Menjalankan

1. Jalankan backend [TiketKu API](https://github.com/Riky900/0225_API_TiketKu) di komputer (port 3000).
2. Clone repository ini.

   ```bash
   git clone https://github.com/Riky900/0225_TiketKu.git
   ```

3. Buka folder `android` di Android Studio (JDK 17), lalu tunggu Gradle sync selesai.
4. Jalankan di emulator.

Emulator mengakses backend lewat `http://10.0.2.2:3000/`. Untuk HP fisik, ganti `BASE_URL` di `android/app/build.gradle.kts` dengan alamat IP komputer di jaringan yang sama.

## Progres Pengerjaan

| Tanggal | Keterangan progres |
|---|---|
| 22 Desember 2026 | Menambahkan dokumen SRS TiketKu. |
| 26 Desember 2026 | Setup Gradle, Compose, dan manifest. Membuat model data, koneksi API (Retrofit), token terenkripsi, repository, validator, format Rupiah, tema, komponen UI, layar Splash, Login, Register, serta pencarian jadwal dan pemesanan. |
| 27 Desember 2026 | Membuat penyimpanan tiket lokal, riwayat dan detail tiket, profil, fitur admin, serta navigasi per peran. Menambahkan filter jadwal dan detail rute, dan memperbaiki validasi ubah nama file tiket. |
| 28 Desember 2026 | Menambahkan komponen skeleton loading, format tanggal Indonesia, dialog konfirmasi tombol kembali, pengurutan hasil pencarian, salin tiket ke clipboard, dan unit test. Fitur ubah password, timer pembayaran, ekspor laporan statistik, dan riwayat pencarian sempat dibuat lalu dibatalkan (revert). |
