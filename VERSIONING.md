# Versioning & Git Workflow Policy

Dokumen ini mendefinisikan standar **Version Control**, **Semantic Versioning**, **Branching Strategy**, dan **Release Management** untuk proyek Android **MyMock**.

---

## 1. Semantic Versioning (SemVer)

MyMock mengikuti [Semantic Versioning 2.0.0](https://semver.org/) dengan format `MAJOR.MINOR.PATCH` (dan suffix opsional `-alpha.N` / `-beta.N` / `-rc.N` untuk pra-rilis):

- **MAJOR (`X.0.0`)**: Perubahan arsitektur besar atau perubahan tidak kompatibel (mis. migrasi skema database besar atau rilis perdana `1.0.0`).
- **MINOR (`0.X.0`)**: Penambahan fitur baru yang tetap kompatibel ke belakang (mis. penambahan *Quick Settings Tile* atau *Route Playback*).
- **PATCH (`0.0.X`)**: Perbaikan bug, peningkatan performa, atau pembaruan dokumentasi/konfigurasi minor.

### Pemetaan Versi Android (`build.gradle.kts`)

Setiap rilis wajib menyinkronkan `versionName` dan `versionCode` dengan rumus deterministik agar selalu meningkat (*monotonic*):

```text
versionCode = (MAJOR * 10000) + (MINOR * 100) + PATCH
```

| Milestone | Git Tag | `versionName` | `versionCode` | Keterangan |
|---|---|---|---|---|
| Setup PRD & Repo | `v0.1.0` | `0.1.0` | `100` | Inisialisasi PRD & version control |
| Alpha Build | `v0.2.0` | `0.2.0` | `200` | Skeleton Android + Setup Wizard + Map |
| Beta Build | `v0.9.0` | `0.9.0` | `900` | Fitur MVP lengkap untuk pengujian |
| Rilis MVP Perdana | `v1.0.0` | `1.0.0` | `10000` | Rilis stabil pertama |
| Bugfix MVP | `v1.0.1` | `1.0.1` | `10001` | Perbaikan bug minor |
| Rilis Phase 2 | `v1.1.0` | `1.1.0` | `10100` | Penambahan fitur Phase 2 |

---

## 2. Branching Strategy

Menggunakan **GitHub Flow** yang ringkas dan disiplin:

| Branch | Tujuan | Aturan |
|---|---|---|
| `main` | Kode stabil & siap rilis | Selalu dalam keadaan buildable & lulus test; setiap rilis diberi tag `vX.Y.Z` |
| `feat/<slug>` | Pengembangan fitur baru | Dibuat dari `main`, contoh: `feat/mock-location-service`, `feat/search-pin` |
| `fix/<slug>` | Perbaikan bug | Dibuat dari `main`, contoh: `fix/foreground-service-android15` |
| `docs/<slug>` | Pembaruan PRD, README, panduan | Contoh: `docs/update-prd-map-provider` |
| `chore/<slug>` | Setup Gradle, CI, dependensi | Contoh: `chore/setup-github-actions` |
| `release/vX.Y.Z` | Persiapan rilis (opsional) | Bump versi, finalisasi `CHANGELOG.md`, lalu merge ke `main` & tag |

---

## 3. Conventional Commits

Semua commit wajib mengikuti format [Conventional Commits](https://www.conventionalcommits.org/):

```text
<type>(<scope>): <deskripsi singkat imperative>
```

**Daftar `<type>` utama**:
- `feat`: Fitur baru (menaikkan `MINOR`)
- `fix`: Perbaikan bug (menaikkan `PATCH`)
- `docs`: Perubahan dokumentasi (`PRD.md`, `README.md`, `CHANGELOG.md`)
- `refactor`: Perubahan struktur kode tanpa mengubah perilaku fitur
- `style`: Formatting kode (ktlint, whitespace)
- `test`: Menambah atau memperbaiki unit/UI test
- `build`: Perubahan Gradle, dependensi, atau konfigurasi Android SDK
- `ci`: Perubahan GitHub Actions / workflow otomatisasi
- `chore`: Tugas pemeliharaan repo lainnya

**Contoh commit**:
- `docs(init): add PRD, versioning policy, and initial repository setup`
- `feat(mock-engine): implement non-root LocationManager foreground service`
- `feat(pinned): add Room database and pin-to-top favorite locations`
- `fix(search): handle negative latitude coordinates in search bar parser`

---

## 4. Prosedur Rilis & Tagging

1. Pastikan seluruh perubahan fitur/perbaikan sudah ter-merge di `main` dan semua tes lolos.
2. Perbarui `versionCode` dan `versionName` di `app/build.gradle.kts`.
3. Pindahkan catatan dari bagian `[Unreleased]` ke versi baru `[X.Y.Z] - YYYY-MM-DD` di `CHANGELOG.md`.
4. Commit perubahan rilis:
   ```bash
   git commit -m "chore(release): bump version to v1.0.0"
   ```
5. Buat annotated tag dan push ke GitHub:
   ```bash
   git tag -a v1.0.0 -m "Release v1.0.0 — MyMock MVP"
   git push origin main --follow-tags
   ```
