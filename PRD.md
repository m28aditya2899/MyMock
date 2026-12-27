# Product Requirements Document (PRD)

**Project**: MyMock — Non-Root Android Mock Location App
**Application ID**: `com.mymock.app`
**Version**: 1.0.0
**Status**: Approved
**Created**: 2026-12-27
**Last Updated**: 2026-12-27
**Repository**: https://github.com/m28aditya2899/MyMock.git

---

## 1. Executive Summary

**MyMock** adalah aplikasi Android native berbasis Kotlin dan Jetpack Compose yang memungkinkan pengguna mensimulasikan lokasi GPS (*Mock Location / Fake GPS*) **tanpa memerlukan akses root**. Aplikasi ini memanfaatkan mekanisme resmi Android melalui *Developer Options → Select mock location app* dengan pengalaman pengguna yang ramah pemula (*user-friendly*), tampilan modern Material 3, pencarian lokasi cepat (*Search*), pemasangan pin langsung di peta (*Map Pin*), serta manajemen daftar lokasi favorit tersemat (*Pinned Locations*) dan riwayat (*History*).

---

## 2. Problem Statement

**Problem**: Developer, QA tester, dan pengguna Android sering membutuhkan simulasi lokasi GPS (misalnya untuk menguji fitur *geofencing*, aplikasi pengiriman, pencarian lokasi cabang terdekat, atau pengujian multi-wilayah). Namun, banyak aplikasi mock GPS yang ada di pasaran memiliki antarmuka usang, dipenuhi iklan mengganggu, memerlukan akses root, tidak menyediakan panduan aktivasi *Developer Options* yang jelas, serta kurang praktis untuk mencari dan menyematkan titik lokasi yang sering digunakan berulang kali.

**Target Users**:
- **Android / Mobile Developers & QA Testers** yang menguji aplikasi berbasis lokasi tanpa harus berpindah tempat secara fisik.
- **Pengguna Umum Non-Teknis** yang membutuhkan aplikasi simulasi lokasi yang bersih, mudah dipahami, dan bekerja tanpa proses rooting yang berisiko.

**Current Pain Points**:
- Proses pengaturan *Developer Options* dan izin lokasi membingungkan bagi pengguna baru.
- Sulit mencari alamat atau memasukkan koordinat (`lat, lng`) dengan cepat.
- Tidak ada pengelolaan lokasi favorit (*pin*) dan riwayat (*history*) yang rapi dan mudah dicari.
- Layanan mock GPS sering berhenti mendadak ketika pengguna berpindah ke aplikasi lain (*background process kill*).

---

## 3. Goals & Success Metrics

| Goal | Metric | Target |
|---|---|---|
| Aktivasi mudah bagi pengguna baru | Waktu dari install hingga mock lokasi pertama aktif | < 60 detik (via Setup Wizard) |
| Pencarian lokasi responsif | Latensi pencarian alamat/koordinat | < 1.5 detik |
| Stabilitas simulasi di latar belakang | Sesi mock bertahan tanpa *force-stop* saat pindah app | >= 99% sesi stabil (Foreground Service) |
| Kualitas & reliabilitas aplikasi | Crash-free sessions | >= 99.5% |
| Akses ulang lokasi favorit cepat | Jumlah tap untuk mengaktifkan lokasi yang di-pin | <= 2 tap dari layar utama |

---

## 4. User Personas

### Persona 1: Raka — QA Engineer & Mobile Developer
- **Role**: QA Automation / Android Developer di perusahaan teknologi logistik.
- **Goals**: Berpindah antar 5–10 titik lokasi pengujian (Jakarta, Bandung, Surabaya) dengan cepat tanpa repot mengetik ulang koordinat setiap kali tes.
- **Frustrations**: Aplikasi lain penuh iklan pop-up, koordinat tidak tersimpan rapi, dan mock mati sendiri saat membuka aplikasi yang sedang diuji.
- **Key Behaviors**: Menggunakan fitur **Search** untuk mencari titik baru, melakukan **Pin** pada lokasi pengujian utama, dan beralih lokasi lewat tab **Pinned / History**.

### Persona 2: Dina — Pengguna Umum Non-Teknis
- **Role**: Pengguna Android sehari-hari (HP standar non-root).
- **Goals**: Menggunakan simulasi lokasi dengan cepat tanpa harus mengerti istilah teknis Android yang rumit.
- **Frustrations**: Bingung saat muncul pesan error "Enable mock locations" tanpa petunjuk cara mengaktifkannya.
- **Key Behaviors**: Mengikuti panduan visual langkah demi langkah, menggeser pin di peta secara intuitif, lalu menekan satu tombol besar **Start / Stop Mock**.

---

## 5. Feature Requirements

### MVP Features (Must Have — v1.0)
- [x] **F1 — Non-Root Mock Location Engine**:
  - Menginjeksi koordinat GPS buatan menggunakan API resmi Android (`LocationManager` test provider & `FusedLocationProviderClient.setMockLocation`) tanpa akses root.
  - Berjalan sebagai `ForegroundService` (`foregroundServiceType="location"`) dengan notifikasi persisten yang menampilkan nama/koordinat aktif serta tombol **Stop** cepat langsung dari notifikasi.
  - *Acceptance criteria*: Lokasi palsu terbaca konsisten oleh aplikasi peta/lokasi lain di perangkat, tetap aktif saat aplikasi di-minimize, dan langsung kembali ke lokasi asli saat tombol Stop ditekan.
- [x] **F2 — User-Friendly Non-Root Setup Wizard**:
  - Memeriksa otomatis status izin (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `POST_NOTIFICATIONS` untuk Android 13+) dan apakah MyMock sudah dipilih di *Developer Options → Select mock location app*.
  - Menampilkan panduan visual singkat + tombol pintas (*deep link*) langsung ke halaman *Settings / Developer Options* jika belum aktif.
  - *Acceptance criteria*: Pengguna tidak pernah menemui error mentah (`SecurityException`); setiap prasyarat yang kurang langsung diarahkan dengan instruksi jelas.
- [x] **F3 — Interactive Map & Pin Placement**:
  - Layar utama menampilkan peta interaktif *full-screen* dengan pin tengah / *tap-to-pin* yang presisi.
  - Menampilkan kartu informasi ringkas berisi nama lokasi/alamat (*reverse geocoding*) dan koordinat (`Lat, Lng`) secara real-time.
  - Tombol **Start Mock / Stop Mock** yang kontras dan mudah dijangkau (ibu jari) serta tombol kembali ke lokasi GPS asli (*My Location*).
  - *Acceptance criteria*: Pengguna dapat menggeser peta atau mengetuk titik tertentu, melihat koordinat ter-update seketika, dan mengaktifkan mock dengan 1 tombol.
- [x] **F4 — Location Search (Alamat, Tempat & Koordinat)**:
  - Search bar di bagian atas peta dengan dukungan pencarian nama tempat/alamat (*geocoding*) dan parsing koordinat langsung (format `-6.2088, 106.8456`).
  - Menampilkan daftar saran hasil pencarian (*autocomplete/results list*); mengetuk hasil akan memindahkan kamera & pin peta langsung ke titik tersebut.
  - *Acceptance criteria*: Pencarian teks maupun koordinat mengembalikan hasil akurat dan memindahkan pin peta dengan animasi halus.
- [x] **F5 — Pin & Favorite Locations (Saved Mocks)**:
  - Pengguna dapat menyimpan lokasi saat ini ke daftar Favorit dengan label kustom (mis. "Kantor Pusat", "Gudang Barat") dan menyematkannya (*Pin to Top*).
  - Fitur pencarian/filter di dalam daftar Saved/Pinned Mocks, edit label, unpin, hapus, serta 1-tap untuk memilih & langsung memindahkan pin atau mengaktifkan mock.
  - *Acceptance criteria*: Data tersimpan permanen di perangkat (Room DB); item yang di-pin selalu tampil di urutan teratas daftar.
- [x] **F6 — Mock History (Riwayat Lokasi)**:
  - Setiap lokasi yang diaktifkan otomatis tercatat di riwayat lengkap dengan waktu terakhir digunakan (*timestamp*).
  - Mendukung pencarian di riwayat, tombol cepat untuk menyematkan (*Pin*) riwayat menjadi favorit, hapus per item, dan bersihkan seluruh riwayat.
  - *Acceptance criteria*: Aktivasi mock mencatat entri riwayat tanpa duplikasi beruntun (memperbarui timestamp jika koordinat sama), dan dapat dipanggil ulang dalam 1 tap.
- [x] **F7 — Modern Material 3 UI & Experience**:
  - Antarmuka bersih mengikuti *Material Design 3* (tema Modern Dark Slate rendah silau, mode *immersive status bar*, Bahasa Indonesia resmi & ramah awam).
  - Navigasi sederhana (Peta Utama, Tersimpan, Riwayat, dan Pengaturan).
- [x] **F8 — Pemeriksaan Pembaruan Aplikasi (Check Update via GitHub Releases)**:
  - Memeriksa versi rilis terbaru secara otomatis (diam-diam saat aplikasi dibuka) maupun manual melalui tab **Pengaturan → Periksa Pembaruan** dengan membandingkan versi SemVer terhadap GitHub Releases API (`releases/latest`).
  - Menampilkan dialog catatan rilis + tombol **Unduh Pembaruan** (langsung ke aset `.apk` atau halaman GitHub Releases) serta penanda titik pada tab Pengaturan saat versi baru tersedia.

### Phase 2 Features (Should Have — v1.x)
- [ ] **Quick Settings Tile**: Toggle Start/Stop mock lokasi terakhir langsung dari Quick Settings Android.
- [ ] **Simulasi Pergerakan (Joystick & Route Playback)**: Overlay joystick opsional dan simulasi rute dari titik A ke B dengan kecepatan jalan kaki / kendaraan.
- [ ] **Pengaturan Lanjutan GPS**: Konfigurasi custom *accuracy* (meter), *altitude*, *bearing*, *speed*, dan interval injeksi (ms), plus *jitter* ringan agar koordinat tampak natural.
- [ ] **Import & Export Lokasi**: Ekspor dan impor daftar lokasi favorit dalam format `JSON` atau `GPX`.

### Future Features (Nice to Have — v2.0+)
- [ ] **Backup & Restore Opsional**: Cadangan terenkripsi lokal / Google Drive.
- [ ] **Penjadwalan Mock**: Mengaktifkan atau menghentikan mock secara otomatis pada jam tertentu.
- [ ] **Multi-Bahasa**: Dukungan penuh Bahasa Indonesia & Bahasa Inggris.

---

## 6. Technical Architecture

### Stack Decision

| Layer | Technology | Rationale |
|---|---|---|
| Platform & Language | Native Android — Kotlin 2.x | Performa optimal, akses langsung ke Android Location API tanpa bridge overhead |
| Min / Target SDK | `minSdk = 26` (Android 8.0), `targetSdk = 35` (Android 15) | Cakupan >95% perangkat Android aktif + dukungan modern Foreground Service & Material You |
| UI Framework | Jetpack Compose + Material 3 | UI deklaratif, responsif, mudah dipelihara, konsisten dengan standar Android modern |
| Architecture | Clean Architecture + MVVM (UDF + `StateFlow`) | Pemisahan jelas antara UI, Domain (Use Cases), dan Data/Service agar mudah diuji |
| Dependency Injection | Hilt (Dagger Hilt) | Standar industri Android untuk manajemen lifecycle dependency (Service, ViewModel, DB) |
| Local Database | Room (SQLite) + Jetpack DataStore | Penyimpanan offline-first yang cepat untuk Pinned/History & preferensi pengguna |
| Map & Geocoding | MapLibre / OpenStreetMap + Nominatim / Android Geocoder (abstraksi `MapProvider`) | 100% gratis tanpa API key berbayar/billing; tetap modular melalui abstraksi `MapProvider` |
| Mock Engine | `LocationManager` + `FusedLocationProviderClient` + `ForegroundService` | Kompatibel luas lintas perangkat non-root dan tahan terhadap background killer Android |
| Async & Concurrency | Kotlin Coroutines + Flow | Manajemen thread aman untuk loop injeksi lokasi & query database reaktif |
| Testing & Quality | JUnit 5, MockK, Compose UI Test, Android Lint | Menjamin reliabilitas logika koordinat, mock engine, dan alur UI |
| Version Control & Distribution | Git + GitHub (`MyMock`) + GitHub Releases (APK) | Semantic Versioning, Conventional Commits, dan distribusi APK langsung via GitHub Releases |

### Architecture Decisions (ADRs)
- **ADR-001 — Non-Root Official Mock API**: Menggunakan mekanisme resmi Android *Developer Options → Select mock location app* demi keamanan perangkat pengguna, kompatibilitas luas, dan kepatuhan standar Android.
- **ADR-002 — Offline-First Local Storage (Room)**: Seluruh data lokasi tersemat dan riwayat disimpan lokal di perangkat (tanpa server backend di MVP) untuk kecepatan instan dan menjaga privasi penuh pengguna.
- **ADR-003 — Foreground Service untuk Mock Session**: Loop pembaruan koordinat dijalankan dalam `ForegroundService` tipe `location` agar OS Android tidak mematikan simulasi saat pengguna berpindah ke aplikasi lain.
- **ADR-004 — Map & Geocoding Gratis (OpenStreetMap / MapLibre)**: Menggunakan MapLibre / OpenStreetMap + Nominatim / Android Geocoder agar 100% gratis tanpa kartu kredit/billing, dengan abstraksi `MapProvider` agar tetap modular.
- **ADR-005 — Identitas Paket Netral & Distribusi GitHub Releases**: Menggunakan Application ID `com.mymock.app` (netral tanpa mencantumkan username pribadi) dan mendistribusikan rilis awal sebagai APK melalui **GitHub Releases**.

---

## 7. Data Model (High-Level)

```text
SavedLocation (Room Table: saved_locations)
├── id: Long (PK, AutoGenerate)
├── name: String (label kustom pengguna)
├── address: String? (hasil reverse geocoding)
├── latitude: Double
├── longitude: Double
├── isPinned: Boolean (true = tampil di bagian teratas)
├── pinOrder: Int (urutan manual/prioritas)
├── createdAt: Long (epoch millis)
└── updatedAt: Long (epoch millis)

MockHistory (Room Table: mock_history)
├── id: Long (PK, AutoGenerate)
├── label: String
├── address: String?
├── latitude: Double
├── longitude: Double
├── usedAt: Long (epoch millis)
└── savedLocationId: Long? (FK opsional -> saved_locations.id, ON DELETE SET NULL)

MockSessionState (In-Memory StateFlow + DataStore Preferences)
├── isMocking: Boolean
├── activeLatitude: Double?
├── activeLongitude: Double?
├── activeLabel: String?
├── accuracyMeters: Float (default: 5.0f)
├── updateIntervalMs: Long (default: 1000L)
└── startedAt: Long?
```

---

## 8. User Flows

### Primary Flow 1: First-Time Non-Root Setup
1. Pengguna membuka MyMock pertama kali.
2. Aplikasi mengecek izin lokasi & notifikasi, lalu meminta izin dengan penjelasan singkat yang ramah.
3. Aplikasi memeriksa apakah MyMock sudah ditetapkan sebagai *Mock Location App* di *Developer Options*.
4. Jika belum, aplikasi menampilkan *Setup Bottom Sheet* berisi 3 langkah singkat + tombol **"Buka Developer Options"**.
5. Pengguna memilih **MyMock** di pengaturan Android lalu kembali ke aplikasi → Status berubah menjadi **"Siap Digunakan"** (hijau).

### Primary Flow 2: Search & Activate Mock Location
1. Di layar peta utama, pengguna mengetuk kolom **Search** dan mengetik nama lokasi (mis. `"Monas Jakarta"`) atau koordinat (`"-6.1754, 106.8272"`).
2. Sistem menampilkan daftar hasil pencarian relevan.
3. Pengguna memilih satu hasil → Kamera peta berpindah halus ke titik tersebut dan pin terkunci di lokasi target.
4. Pengguna menekan tombol **Start Mock**.
5. Sistem menjalankan `ForegroundService`, menginjeksi koordinat secara berkala, menampilkan notifikasi aktif dengan tombol **Stop**, dan otomatis menyimpan entri ke **History**.

### Primary Flow 3: Pin Favorite & Quick Switch
1. Dari kartu lokasi di peta (atau dari tab **History**), pengguna mengetuk ikon **Pin / Save**.
2. Pengguna memberi nama singkat (mis. `"Kantor Bandung"`) dan menyimpan.
3. Di lain waktu, pengguna membuka daftar **Pinned**, mencari lokasi dengan cepat melalui filter pencarian, lalu mengetuk lokasi tersebut → Peta berpindah & mock langsung aktif.

---

## 9. Non-Functional Requirements

| Requirement | Target |
|---|---|
| Performance | Cold start < 1.5 detik; interaksi peta 60 fps; query Room < 50 ms |
| Battery Efficiency | Pembaruan koordinat hemat daya (default interval 1 detik) dan berhenti total (0 background wake) saat mock dihentikan |
| Privacy & Security | 100% lokal (tidak mengirim riwayat lokasi ke server pihak ketiga); validasi izin runtime sesuai Android 13–15 |
| Compatibility | Berjalan tanpa root pada Android 8.0 (API 26) hingga Android 15 (API 35) |
| Accessibility & Usability | Kontras warna sesuai WCAG AA (Material 3), target sentuh minimal `48dp x 48dp`, teks ringkas berbahasa sederhana |

---

## 10. Out of Scope

- **Fitur Root / Bypass Anti-Mock Detection**: Tidak menyediakan modul Magisk/LSPosed/Xposed untuk memanipulasi sistem atau menyembunyikan flag `Location.isMock()` dari aplikasi dengan kebijakan anti-spoofing ketat.
- **Versi iOS / Web**: Fokus v1.0 khusus Native Android.
- **Autentikasi & Cloud Backend**: Tidak ada registrasi/login atau server backend pada v1.0.
- **Mock Network / API Interceptor**: Cakupan produk khusus simulasi lokasi GPS (*Mock Location*).

---

## 11. Open Questions (Resolved)

- [x] **Pilihan Map SDK untuk MVP**: **Diputuskan** — Menggunakan **MapLibre / OpenStreetMap** + Nominatim / Android Geocoder (100% gratis tanpa API key berbayar).
- [x] **Application ID / Package Name**: **Diputuskan** — Menggunakan `com.mymock.app` (nama netral **MyMock**, tanpa mencantumkan username pribadi).
- [x] **Target Distribusi Rilis**: **Diputuskan** — Rilis awal didistribusikan dalam bentuk APK melalui **GitHub Releases**.

---

## 12. Approval & Sign-off

| Stakeholder | Role | Status |
|---|---|---|
| Product Owner | Product | ✅ Approved |
| Engineering / AI Agent | Technical Architect | ✅ Approved |
