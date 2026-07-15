# Phase 1 — Studio Shell

Status: ✅ Selesai

## Tujuan

Membuat fondasi project Compose Multiplatform yang dapat menjalankan aplikasi Desktop dengan layout utama UI Studio.

## Checklist

- [x] Gradle Wrapper tersedia
- [x] Module `composeApp` tersedia untuk shared UI
- [x] Module `ui-studio` bergantung pada `composeApp`
- [x] Desktop entry point tersedia
- [x] Window berjudul `KMP UI Studio`
- [x] Root layout memiliki toolbar, sidebar, canvas, dan inspector
- [x] `StudioState` dan `StudioStateHolder` tersedia
- [x] Sidebar menampilkan Timeline, Profile, dan Chat Room
- [x] Screen dummy dapat dipilih
- [x] Canvas merender composable dari module shared
- [x] Inspector awal tersedia
- [x] Light/dark theme dapat diganti
- [x] Project berhasil di-compile
- [x] Aplikasi berhasil dijalankan

## File utama

```text
composeApp/
├── build.gradle.kts
└── src/commonMain/kotlin/studio/shared/SharedScreen.kt

ui-studio/
├── build.gradle.kts
└── src/desktopMain/kotlin/studio/
    ├── app/Main.kt
    ├── app/UiStudioApp.kt
    ├── canvas/StudioCanvas.kt
    ├── inspector/StudioInspector.kt
    ├── sidebar/StudioSidebar.kt
    └── state/StudioState.kt
```

## Verifikasi

```bash
./run_gradle.sh :ui-studio:compileKotlinDesktop
./run_gradle.sh :ui-studio:run
```

Hasil verifikasi terakhir: `BUILD SUCCESSFUL`.

## Acceptance criteria

- [x] Desktop window dapat dibuka
- [x] Ketiga panel utama terlihat
- [x] Pemilihan screen mengubah canvas
- [x] Module Desktop menggunakan module shared
- [x] Build tidak bergantung pada Android emulator atau iOS simulator

## Catatan implementasi

- UI screen masih berupa shared placeholder. Production screen dan preview data masuk pada Phase 3 dan 4.
- Device controls sengaja belum dibuat karena merupakan scope Phase 2.
