# MyMock

Aplikasi Android native untuk simulasi lokasi GPS (**Mock Location / Fake GPS**) **tanpa akses root**, dirancang ramah pengguna (*user-friendly*) dengan pencarian lokasi cepat (*Search*), pemasangan pin interaktif di peta, serta daftar lokasi favorit tersemat (*Pinned*) dan riwayat (*History*).

## Status Proyek

- **Rilis Publik Terbaru**: `v1.0.1` (`versionCode = 10001`) — [Unduh APK di GitHub Releases](https://github.com/m28aditya2899/MyMock/releases/latest)
- **Application ID**: `com.mymock.app`
- **Minimum Android**: Android 8.0 (API 26) — Target Android 15 (API 35)
- **Stack**: Native Android — Kotlin, Jetpack Compose, Material 3, Hilt, Room, MapLibre Vector SDK + OpenFreeMap (2D/3D) + Nominatim, Foreground Service

## Fitur Utama (v1.0.0)

- **Tanpa Akses Root**: Menggunakan API resmi Android (*Opsi Pengembang → Pilih aplikasi lokasi palsu*).
- **Panduan Pengaturan Awal**: Deteksi otomatis izin lokasi, notifikasi, dan Opsi Pengembang dengan panduan langkah demi langkah berbahasa Indonesia ramah awam.
- **Peta Vektor Modern 2D & 3D**: Berbasis *MapLibre + OpenFreeMap Liberty* (100% gratis tanpa API key), lengkap dengan tombol cepat **`2D | 3D`**, gedung 3D timbul, dan nama jalan tajam.
- **Pencarian Cepat**: Cari nama tempat/alamat maupun ketik koordinat langsung (`latitude, longitude`).
- **Tersimpan & Riwayat Aktif**: Simpan lokasi favorit (*pin*), ubah nama, cari daftar tersimpan, serta lihat indikator **`● Aktif`** dan tombol **Play ↔ Stop** langsung di tempat.
- **Periksa Pembaruan Otomatis**: Terhubung langsung ke **GitHub Releases** untuk memberi tahu pengguna saat versi baru tersedia.

## Build Lokal

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

Output Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Dokumentasi Proyek

- [PRD.md](./PRD.md) — Product Requirements Document (spesifikasi produk, fitur, arsitektur, data model, user flows)
- [VERSIONING.md](./VERSIONING.md) — Standar Semantic Versioning, Android `versionCode`, Branching Strategy, dan Conventional Commits
- [CHANGELOG.md](./CHANGELOG.md) — Catatan riwayat perubahan tiap versi

## Struktur Repositori

```text
MyMock/
├── .github/workflows/android-ci.yml
├── PRD.md
├── VERSIONING.md
├── CHANGELOG.md
├── README.md
└── app/src/main/java/com/mymock/app/
    ├── core/          # CoordinateParser, MockEnvironmentChecker
    ├── data/          # Room DB, DataStore, NominatimGeocoder, LocationRepository
    ├── domain/model/  # Domain models
    ├── service/       # Non-root MockLocationService (ForegroundService)
    └── ui/            # Theme, Screens (Map, Pinned, History), Components
```
