# MyMock

Aplikasi Android native untuk simulasi lokasi GPS (**Mock Location / Fake GPS**) **tanpa akses root**, dirancang ramah pengguna (*user-friendly*) dengan pencarian lokasi cepat (*Search*), pemasangan pin interaktif di peta, serta daftar lokasi favorit tersemat (*Pinned*) dan riwayat (*History*).

## Status Proyek

- **Fase Saat Ini**: Phase 0 — Perencanaan (PRD & Version Control Setup)
- **Versi Dokumen**: `v0.1.0`
- **Target Stack**: Native Android — Kotlin, Jetpack Compose, Material 3, Hilt, Room, Foreground Service

## Fitur Utama (MVP v1.0)

- **Tanpa Akses Root**: Menggunakan API resmi Android (*Developer Options → Select mock location app*).
- **Setup Wizard Ramah Pengguna**: Deteksi otomatis izin & *Developer Options* disertai panduan langkah demi langkah.
- **Peta Interaktif & Pin**: Geser/ketuk peta untuk menentukan titik koordinat secara akurat dengan tombol Start/Stop satu sentuhan.
- **Search Cepat**: Cari nama tempat/alamat maupun input langsung koordinat (`latitude, longitude`).
- **Pin Favorit & Riwayat**: Simpan lokasi yang sering dipakai, sematkan (*Pin to Top*), cari dalam daftar tersimpan, dan aktifkan ulang dari *History* dalam 1 tap.

## Dokumentasi Proyek

- [PRD.md](./PRD.md) — Product Requirements Document (spesifikasi produk, fitur, arsitektur, data model, user flows)
- [VERSIONING.md](./VERSIONING.md) — Standar Semantic Versioning, Android `versionCode`, Branching Strategy, dan Conventional Commits
- [CHANGELOG.md](./CHANGELOG.md) — Catatan riwayat perubahan tiap versi

## Struktur Repositori (Rencana)

```text
MyMock/
├── PRD.md              # Spesifikasi produk (PRD-as-Code)
├── VERSIONING.md       # Aturan version control & rilis
├── CHANGELOG.md        # Riwayat perubahan
├── README.md           # Dokumentasi utama repositori
└── (app/)              # Kode sumber Android (dibuat setelah PRD disetujui)
```
