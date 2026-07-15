# KMP UI Studio Starter

Starter Compose Multiplatform lengkap untuk Android, iOS, dan UI Studio Desktop.

## Struktur

```text
composeApp/   shared UI dan business code
androidApp/  launcher Android
iosApp/      launcher SwiftUI/Xcode
ui-studio/   preview, device simulation, screenshot, dan accessibility tools
```

Kode aplikasi sehari-hari diletakkan di `composeApp/src/commonMain`. Launcher platform sengaja tipis dan hanya menghubungkan shared `App()` ke lifecycle native.

## Menjalankan

UI Studio:

```bash
./run_gradle.sh :ui-studio:run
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
5. Daftarkan screen/component ke registry `ui-studio` untuk preview.
6. Gunakan `androidMain` atau `iosMain` hanya untuk implementasi yang benar-benar platform-specific.

## Verifikasi

```bash
./run_gradle.sh :composeApp:jvmTest :ui-studio:desktopTest :ui-studio:compileKotlinDesktop
./run_gradle.sh :androidApp:assembleDebug
./run_gradle.sh :composeApp:linkDebugFrameworkIosSimulatorArm64
```

Minimum platform saat ini: Android 7.0/API 24 dan iOS 17.2.
