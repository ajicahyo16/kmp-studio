# Phase 3 — Screen Engine

Status: ✅ Selesai

## Tujuan

Mengganti daftar screen hard-coded dengan registry serta menyediakan preview state dan fake data deterministic.

## Checklist

- [x] Buat `StudioScreenDefinition`
- [x] Buat `StudioPreviewState`
- [x] Buat `StudioScreenRegistry`
- [x] Tambahkan pencarian screen
- [x] Kelompokkan screen berdasarkan category
- [x] Hubungkan sidebar ke registry
- [x] Tambahkan selected preview state ke `StudioState`
- [x] Tampilkan state selector sesuai screen aktif
- [x] Buat preview data Timeline
- [x] Buat preview data Profile
- [x] Buat preview data Chat Room
- [x] Pastikan fake data stabil dan deterministic
- [x] Validasi fallback untuk screen/state yang tidak ditemukan
- [x] Compile dan jalankan aplikasi

## Struktur target

```text
ui-studio/src/desktopMain/kotlin/studio/
├── registry/
│   ├── StudioScreenDefinition.kt
│   └── StudioScreenRegistry.kt
└── previewdata/
    ├── TimelinePreviewData.kt
    ├── ProfilePreviewData.kt
    └── ChatRoomPreviewData.kt
```

## Preview state minimum

Setiap screen menyediakan state yang relevan. Kandidat awal:

- Default
- Loading
- Empty
- Error
- Long content atau large dataset

## Acceptance criteria

- [x] Sidebar tidak lagi menggunakan daftar screen lokal
- [x] User dapat mencari dan memilih screen
- [x] Preview state mengikuti screen aktif
- [x] Mengganti state langsung memperbarui canvas
- [x] Fake data tidak berubah pada recomposition
- [x] ID screen/state invalid tidak menyebabkan Studio crash

## Verifikasi

```bash
./run_gradle.sh :ui-studio:compileKotlinDesktop
./run_gradle.sh :ui-studio:desktopTest
./run_gradle.sh :ui-studio:run
```

## Catatan implementasi

- Registry memiliki Timeline, Profile, dan Chat Room dengan lima state deterministic per screen.
- Search mencocokkan nama screen dan category secara case-insensitive.
- Berpindah screen selalu mereset preview state ke default screen tujuan.
- Lookup invalid tidak memutasi state; rendering memakai fallback registry/state yang aman.
- Phase ini masih merender shared placeholder dengan data registry. Pure production composable dibuat pada Phase 4.
- Verifikasi terakhir: `desktopTest` dan `compileKotlinDesktop` menghasilkan `BUILD SUCCESSFUL`; smoke test runtime berjalan tanpa crash.
