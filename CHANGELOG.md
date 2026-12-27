# Changelog

Semua perubahan penting pada proyek **MyMock** akan didokumentasikan di file ini.

Format mengacu pada [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) dan proyek ini mengikuti [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.0.2] - 2026-12-27

### Changed
- Menggunakan **Release Keystore permanen resmi** pada pipeline GitHub Actions sehingga seluruh rilis publik berikutnya mendukung pembaruan langsung (*in-place update*) tanpa perlu *uninstall* dan tanpa kehilangan data tersimpan.
- Penyempurnaan dekoder Base64 pada `.github/workflows/release.yml` agar tahan terhadap spasi/baris baru.

## [1.0.1] - 2026-12-27

### Added
- Deteksi otomatis status **Opsi Pengembang (*Developer Options*)** di `SetupWizardSheet` (4 langkah) beserta kotak panduan membuka Opsi Pengembang (ketuk *Nomor Bentukan / Build Number* 7x) dan tombol pintas langsung **Buka Tentang Ponsel** bagi pengguna baru.

## [1.0.0] - 2026-12-27

### Added
- Rilis publik perdana **MyMock v1.0.0** (`versionCode = 10000`) untuk distribusi APK melalui **GitHub Releases**.
- Workflow otomatisasi rilis publik (`.github/workflows/release.yml`) untuk build Release APK, checksum SHA-256, dan publikasi GitHub Release otomatis pada setiap tag `v*`.
- Fitur **Periksa Pembaruan (Check Update)** otomatis saat buka aplikasi dan manual lewat tab **Pengaturan** berbasis GitHub Releases API (`UpdateChecker`, `AppVersionComparator` + unit test, `UpdateDialog`, dan `SettingsScreen`).
- Upgrade mesin peta ke **MapLibre Android SDK (Vector)** + **OpenFreeMap Liberty** (100% gratis tanpa API key) dengan tombol cepat 1 ketukan **2D | 3D** (peta vektor modern 2D + gedung 3D timbul lengkap dengan nama jalan tajam dan rotasi 360°).
- Indikator status aktif langsung pada daftar **Tersimpan** dan **Riwayat**: highlight kartu hijau zamrud, lencana **`● Aktif`**, dan tombol **Play ↔ Stop** langsung di tempat.

### Changed
- Pembaruan desain antarmuka ke tema **Modern Dark Slate** rendah silau (kartu ber-border halus, penanda titik presisi, dan ikon aplikasi selaras).
- Penyempurnaan seluruh teks UI dan notifikasi menjadi **Bahasa Indonesia resmi yang ramah awam**.

### Fixed
- Menghilangkan *blink*/kilatan saat peta pertama kali dibuka maupun saat berpindah tab melalui tema window gelap (`#0E131B`), *pre-centering* kamera peta, persistensi tab Peta, dan animasi transisi *radar pulse* + *fade-out*.
- Menghilangkan latar peta yang sempat terlihat sekilas saat berpindah antar tab **Tersimpan ↔ Riwayat ↔ Pengaturan** dengan kontainer gelap solid dan `AnimatedContent` geser-halus.
- Menyembunyikan status bar atas Android secara dinamis khusus di tab **Peta** (*fullscreen*), dan menampilkannya kembali pada tab **Tersimpan**, **Riwayat**, dan **Pengaturan** dengan `statusBarsPadding()`.

## [0.9.0] - 2026-12-27

### Added
- Proyek Native Android (`com.mymock.app`) berbasis Kotlin 2.0, Jetpack Compose, Material 3, Hilt, Room, DataStore, dan Gradle 8.9 Version Catalog.
- **Non-Root Mock Location Engine** (`MockLocationService`): `ForegroundService` tipe `location` dengan injeksi `LocationManager` + `FusedLocationProviderClient` dan notifikasi kontrol cepat (*Hentikan*).
- **Guided Non-Root Setup Wizard** (`SetupWizardSheet`): pengecekan otomatis izin lokasi, izin notifikasi Android 13+, dan status *Developer Options → Select mock location app* dengan tombol pintas ke pengaturan.
- **Peta Gratis OpenStreetMap** (`MyMockMapView` via OSMDroid) dengan tap/geser pin, tombol Start/Stop, dan reverse geocoding Nominatim.
- **Search Cepat** (`SearchOverlayBar`): pencarian nama tempat/alamat (OSM Nominatim) serta parsing koordinat langsung (`CoordinateParser` + unit test).
- **Pin Favorit & Riwayat** (`PinnedScreen`, `HistoryScreen`): penyimpanan lokal Room Database, pin-to-top, filter pencarian, rename, hapus, dan aktivasi 1-tap.
- GitHub Actions CI (`.github/workflows/android-ci.yml`) untuk unit test dan build Debug APK otomatis.

### Changed
- Finalisasi dan persetujuan [PRD.md](./PRD.md): Map SDK gratis (MapLibre / OpenStreetMap), Application ID netral `com.mymock.app`, dan distribusi awal APK via GitHub Releases.

## [0.1.0] - 2026-12-27

### Added
- Dokumen spesifikasi produk awal ([PRD.md](./PRD.md)) mengikuti standar PRD-as-Code.
- Kebijakan version control, Semantic Versioning, branching, dan commit ([VERSIONING.md](./VERSIONING.md)).
- Dokumentasi awal repositori ([README.md](./README.md)) dan konfigurasi `.gitignore` khusus Native Android (Kotlin/Gradle).
- Inisialisasi repositori Git lokal dan koneksi ke GitHub remote (`https://github.com/m28aditya2899/MyMock.git`).
