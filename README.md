# KMP UI Studio Starter

[![CI](https://github.com/ajicahyo16/kmp-studio/actions/workflows/ci.yml/badge.svg)](https://github.com/ajicahyo16/kmp-studio/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Starter Compose Multiplatform lengkap untuk Android, iOS, dan UI Studio Desktop.

Fitur inspection, diagnostics, state matrix, AI context, dan MCP Phase 7 didokumentasikan di [docs/PHASE7_AI_FEATURES.md](docs/PHASE7_AI_FEATURES.md).

## 🚀 Quick Start

**Menjalankan UI Studio:**
```bash
./run_gradle.sh :ui-studio-app:run
```

📖 **[Panduan Lengkap →](docs/QUICKSTART.md)**

## ✨ Recent Updates

- **Phase 1 Complete** (2026-07-17): Element Identification & Semantic UI Snapshot
  - `Modifier.studioTag()` untuk identifikasi elemen stabil
  - Semantic snapshot export ke JSON untuk AI agents
  - [Detail lengkap →](docs/PHASE1_SUMMARY.md)

- **Material You Fix** (2026-07-17): Color space crash resolved
  - [Fix details →](docs/MATERIAL_YOU_FIX.md)

## Struktur

```text
composeApp/       shared UI dan business code production
androidApp/      launcher Android
iosApp/          launcher SwiftUI/Xcode
ui-studio-core/  reusable Desktop engine tanpa dependency ke aplikasi
ui-studio-app/   launcher, registry, preview data, dan adapter milik project
```

Kode aplikasi sehari-hari diletakkan di `composeApp/src/commonMain`. Launcher platform sengaja tipis dan hanya menghubungkan shared `App()` ke lifecycle native.

Dependency Studio dibuat satu arah:

```text
ui-studio-app ──→ ui-studio-core
       └────────→ composeApp

composeApp tidak bergantung pada module Studio.
```

## Menjalankan

UI Studio:

```bash
./run_gradle.sh :ui-studio-app:run
```

Android:

```bash
./run_gradle.sh :androidApp:assembleDebug
```

APK tersedia di `androidApp/build/outputs/apk/debug/androidApp-debug.apk`. Module `androidApp` juga dapat dijalankan langsung dari Android Studio.

iOS:

```bash
open iosApp/iosApp.xcodeproj
```

Pilih scheme `iosApp`, pilih simulator, lalu Run. Xcode otomatis membangun framework `ComposeApp` memakai JDK 17 dari `run_gradle.sh`.

## Memulai aplikasi baru

1. Ganti `applicationId` dan namespace di `androidApp/build.gradle.kts`.
2. Ganti `PRODUCT_BUNDLE_IDENTIFIER` dan Development Team pada project Xcode.
3. Ganti isi awal `composeApp/src/commonMain/kotlin/studio/shared/App.kt`.
4. Tambahkan screen, component, domain, dan data layer di `composeApp/src/commonMain`.
5. Daftarkan screen/component ke registry di `ui-studio-app` untuk preview.
6. Gunakan `androidMain` atau `iosMain` hanya untuk implementasi yang benar-benar platform-specific.

## Verifikasi

```bash
./run_gradle.sh :composeApp:jvmTest :ui-studio-core:desktopTest :ui-studio-app:desktopTest
./run_gradle.sh :androidApp:assembleDebug
./run_gradle.sh :composeApp:linkDebugFrameworkIosSimulatorArm64
```

Minimum platform saat ini: Android 7.0/API 24 dan iOS 17.2.

## Memakai Studio di existing project

Salin `ui-studio-core` dan `ui-studio-app`, masukkan keduanya ke `settings.gradle.kts`, lalu arahkan dependency launcher ke shared UI module milik project. Studio menerima registry milik project dan menyediakan typed registration API:

```kotlin
studioScreen(
    id = "profile-example",
    name = "Profile Example",
    states = ProfileExamplePreviewData.states,
) { state ->
    ProfileExampleScreen(state = state, onAction = ::emitEvent)
}
```

`ui-studio-core` berisi engine reusable dan tidak boleh bergantung pada UI aplikasi. Registrasi screen, preview data, serta adapter theme/environment ditempatkan di `ui-studio-app`. `ProjectPreviewHost` menjadi jembatan antara environment Studio dan `CompositionLocal` milik aplikasi.

Lihat [panduan integrasi existing project](docs/EXISTING_PROJECT_INTEGRATION.md) untuk konfigurasi Gradle, preview data, registry, dan launcher.

## Material You Theme Lab

Aktifkan `Material You preview` dari Inspector untuk menguji seed color, palette style, contrast, serta light/dark mode. Generator tonal Studio berada di `ui-studio-core`, sedangkan `ProjectPreviewHost` meneruskan color scheme hasil preview ke theme aplikasi. Studio tidak membaca wallpaper Android secara otomatis; warna wallpaper asli tetap membutuhkan Android runtime atau seed yang diekspor dari perangkat.

## License

Project ini tersedia dengan [MIT License](LICENSE).

## Isi template yang boleh dihapus

Template sengaja menyertakan satu `Profile Example` sebagai referensi lengkap untuk UI state, action, preview data, dan `studioScreen(...)`. Folder `screens/examples` aman dihapus setelah screen aplikasi pertama didaftarkan.

Folder `screens/sandbox` bersifat opsional dan hanya dipakai untuk menguji navigation/back serta runtime simulation di Studio. Panduan ringkas tersedia langsung di [`screens/README.md`](composeApp/src/commonMain/kotlin/studio/shared/ui/screens/README.md).
