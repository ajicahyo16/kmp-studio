# Phase 7 — Component Registry & Preview DSL

Status: ✅ Selesai

## Tujuan

Menampilkan production component dari `commonMain` secara individual dan menyediakan DSL type-safe agar preview baru mudah didaftarkan.

## Checklist

- [x] Tambahkan `StudioPreviewKind`
- [x] Buat type-safe preview DSL
- [x] Buat combined preview registry
- [x] Tambahkan production `AppButton`
- [x] Tambahkan production `UserAvatar`
- [x] Tambahkan production `PostCard`
- [x] Buat deterministic component preview states
- [x] Tambahkan section Components pada sidebar
- [x] Render component di device environment yang sama
- [x] Hubungkan component actions ke event log
- [x] Tambahkan registry/DSL tests
- [x] Compile dan smoke test Desktop

## Acceptance criteria

- [x] Screen registry tetap bekerja
- [x] Component dapat dicari berdasarkan nama/category
- [x] Component tidak diduplikasi di module Desktop
- [x] Component preview state dapat diganti
- [x] Component tetap interaktif
- [x] Invalid component ID tidak menyebabkan crash

## Verifikasi

```bash
./run_gradle.sh :composeApp:jvmTest
./run_gradle.sh :ui-studio:desktopTest
./run_gradle.sh :ui-studio:compileKotlinDesktop
./run_gradle.sh :ui-studio:run
```

## Catatan implementasi

- `StudioPreviewRegistry` menggabungkan screen dan component tanpa mengubah registry screen yang sudah ada.
- DSL `studioComponent` memvalidasi state, renderer, dan duplicate state ID saat definition dibuat.
- Sidebar memisahkan section Screens dan Components serta tetap memakai pencarian global.
- `AppButton`, `UserAvatar`, dan `PostCard` berada di `composeApp/commonMain`; Desktop hanya mendefinisikan state preview dan local interaction adapter.
- Component actions dicatat oleh event logger yang sama dengan screen actions.
- Verifikasi terakhir: seluruh JVM/Desktop test dan compile menghasilkan `BUILD SUCCESSFUL`; smoke test runtime berjalan tanpa crash.
