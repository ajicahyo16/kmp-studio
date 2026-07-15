# Phase 2 — Device Engine

Status: ✅ Selesai

## Tujuan

Membuat engine viewport perangkat berbasis logical dp tanpa mengemulasikan hardware atau runtime mobile.

## Checklist

- [x] Tambahkan `DeviceModel`
- [x] Tambahkan `DeviceInsets`
- [x] Tambahkan `DeviceSystemBars`
- [x] Tambahkan `DeviceCutout`
- [x] Tambahkan enum platform, category, navigation, dan orientation
- [x] Buat `DeviceRegistry`
- [x] Tambahkan minimal empat preset device
- [x] Buat `DeviceFrame`
- [x] Implementasikan portrait dan landscape
- [x] Implementasikan visual scaling dengan `graphicsLayer`
- [x] Pastikan scale tidak mengubah logical viewport
- [x] Tambahkan border, shadow, dan rounded clipping
- [x] Tambahkan safe-area overlay
- [x] Tambahkan cutout overlay
- [x] Tambahkan system status/navigation bar mock
- [x] Buat `AppWindowInfo` dan `AppInsets`
- [x] Sediakan environment melalui Composition Local
- [x] Hubungkan device selector ke inspector
- [x] Hubungkan orientation selector ke inspector
- [x] Hubungkan scale selector ke inspector
- [x] Tambahkan toggle frame, safe area, dan system bars
- [x] Tambahkan unit test untuk kalkulasi pure function
- [x] Compile dan jalankan aplikasi

## Struktur target

```text
ui-studio/src/desktopMain/kotlin/studio/
├── devices/
│   ├── DeviceModel.kt
│   ├── DeviceRegistry.kt
│   ├── DeviceFrame.kt
│   ├── DeviceCutoutOverlay.kt
│   └── SystemBars.kt
└── environment/
    └── SimulatedAppEnvironment.kt
```

## Preset minimum

- iPhone Pro
- Pixel Standard
- Galaxy Standard
- Android Tablet

Preset hanya merepresentasikan viewport, density metadata, safe area, cutout, corner radius, dan system bars.

## Acceptance criteria

- [x] User dapat memilih minimal empat device
- [x] User dapat mengganti portrait/landscape
- [x] User dapat memilih skala visual
- [x] Device berada di tengah canvas
- [x] Logical dp tetap sama saat skala berubah
- [x] Safe area dapat ditampilkan atau disembunyikan
- [x] Konten terpotong sesuai corner radius viewport
- [x] Cutout dan system bars hanya menjadi overlay visual
- [x] Shared UI tidak membaca nama device

## Verifikasi

```bash
./run_gradle.sh :ui-studio:compileKotlinDesktop
./run_gradle.sh :ui-studio:desktopTest
./run_gradle.sh :ui-studio:run
```

## Catatan implementasi

- `DeviceFrame` memakai wrapper berukuran visual dan `graphicsLayer` pada viewport logical agar scaling tidak mengubah constraint shared UI.
- `AppWindowInfo` dan `AppInsets` ditempatkan di module `composeApp` agar production composable dapat memakai abstraction yang sama.
- Verifikasi terakhir: `desktopTest` dan `compileKotlinDesktop` berhasil; aplikasi tetap berjalan pada smoke test.
