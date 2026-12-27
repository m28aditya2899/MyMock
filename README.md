# MyMock

Aplikasi Android native untuk simulasi lokasi GPS (**Mock Location / Fake GPS**) **tanpa akses root**, dirancang ramah pengguna (*user-friendly*) dengan pencarian lokasi cepat (*Search*), pemasangan pin interaktif di peta, serta daftar lokasi favorit tersemat (*Pinned*) dan riwayat (*History*).

## Status Proyek

- **Fase Saat Ini**: Beta MVP (`v0.9.0` / `versionCode = 900`) — Debug APK & unit test terverifikasi
- **Application ID**: `com.mymock.app`
- **Stack**: Native Android — Kotlin, Jetpack Compose, Material 3, Hilt, Room, MapLibre Vector SDK + OpenFreeMap (2D/3D) + Nominatim, Foreground Service

## Fitur Utama (MVP v1.0)

- **Tanpa Akses Root**: Menggunakan API resmi Android (*Developer Options → Select mock location app*).
- **Setup Wizard Ramah Pengguna**: Deteksi otomatis izin & *Developer Options* disertai panduan langkah demi langkah.
- **Peta Interaktif & Pin**: Geser/ketuk peta untuk menentukan titik koordinat secara akurat dengan tombol Start/Stop satu sentuhan.
- **Search Cepat**: Cari nama tempat/alamat maupun input langsung koordinat (`latitude, longitude`).
- **Pin Favorit & Riwayat**: Simpan lokasi yang sering dipakai, sematkan (*Pin to Top*), cari dalam daftar tersimpan, dan aktifkan ulang dari *History* dalam 1 tap.
- **UI Mudah Dikustomisasi**: Token tema terpusat di `app/src/main/java/com/mymock/app/ui/theme/Theme.kt` dan layar modular di `ui/screens/` & `ui/components/`.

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
