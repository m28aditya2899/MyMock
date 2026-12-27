# Changelog

Semua perubahan penting pada proyek **MyMock** akan didokumentasikan di file ini.

Format mengacu pada [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) dan proyek ini mengikuti [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Changed
- Finalisasi dan persetujuan [PRD.md](./PRD.md): Map SDK gratis (MapLibre / OpenStreetMap), Application ID netral `com.mymock.app`, dan distribusi awal APK via GitHub Releases.

### Planned (MVP v1.0.0)
- Inisialisasi proyek Native Android (Kotlin + Jetpack Compose + Material 3).
- Non-Root Mock Location Engine (`LocationManager` + `FusedLocationProviderClient` + `ForegroundService`).
- Guided Setup Wizard untuk aktivasi izin & *Developer Options*.
- Peta interaktif dengan tap/drag pin dan kontrol Start/Stop.
- Pencarian alamat & koordinat (*Search*).
- Manajemen lokasi favorit tersemat (*Pin*) & riwayat lokasi (*History*) berbasis Room Database.

## [0.1.0] - 2026-12-27

### Added
- Dokumen spesifikasi produk awal ([PRD.md](./PRD.md)) mengikuti standar PRD-as-Code.
- Kebijakan version control, Semantic Versioning, branching, dan commit ([VERSIONING.md](./VERSIONING.md)).
- Dokumentasi awal repositori ([README.md](./README.md)) dan konfigurasi `.gitignore` khusus Native Android (Kotlin/Gradle).
- Inisialisasi repositori Git lokal dan koneksi ke GitHub remote (`https://github.com/m28aditya2899/MyMock.git`).
