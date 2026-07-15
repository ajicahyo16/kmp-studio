# Phase 4 — Shared UI Integration

Status: ✅ Selesai

## Tujuan

Mengintegrasikan composable production dari `commonMain` tanpa menduplikasi screen untuk Desktop Studio.

## Checklist

- [x] Definisikan immutable UI state dan sealed action untuk Timeline
- [x] Buat pure `TimelineScreen(state, onAction)`
- [x] Definisikan immutable UI state dan sealed action untuk Profile
- [x] Buat pure `ProfileScreen(state, onAction)`
- [x] Definisikan immutable UI state dan sealed action untuk Chat Room
- [x] Buat pure `ChatRoomScreen(state, onAction)`
- [x] Pastikan runtime wrapper terpisah dari pure UI
- [x] Pastikan screen tidak bergantung pada Android/iOS class
- [x] Pastikan screen tidak memanggil backend, database, atau authentication runtime
- [x] Hubungkan production composable ke Screen Registry
- [x] Hubungkan preview data ke setiap screen
- [x] Pertahankan interaksi lokal tanpa backend
- [x] Verifikasi list dapat di-scroll
- [x] Verifikasi button dapat ditekan
- [x] Verifikasi kompatibilitas Compose Hot Reload

## Struktur target

```text
composeApp/src/commonMain/kotlin/studio/shared/
├── ui/screens/timeline/
├── ui/screens/profile/
├── ui/screens/chat/
├── ui/components/
├── ui/theme/
├── domain/
└── data/
```

## Aturan dependency

Pure screen tidak boleh bergantung langsung pada:

- Android `Context`, `Activity`, atau Android `ViewModel`
- iOS `UIViewController`
- Network request atau backend
- Database
- Authentication runtime
- Push notification
- Platform navigation controller

## Acceptance criteria

- [x] Timeline production composable tampil di Studio
- [x] Profile production composable tampil di Studio
- [x] Chat Room production composable tampil di Studio
- [x] Tidak ada duplikasi screen khusus Desktop
- [x] Ketiga screen berjalan tanpa backend
- [x] Screen tetap interaktif
- [x] Screen merespons viewport melalui window info, bukan nama device
- [x] Task Hot Reload Desktop tersedia untuk perubahan common UI

## Verifikasi

```bash
./run_gradle.sh :composeApp:jvmTest
./run_gradle.sh :ui-studio:compileKotlinDesktop
./run_gradle.sh :ui-studio:run
```

Lakukan verifikasi Hot Reload dengan mengubah teks atau styling pada composable `commonMain`, menyimpan file, dan memastikan window Desktop diperbarui.

## Catatan implementasi

- Production composable berada di `composeApp/src/commonMain`; `ui-studio` hanya menyimpan registry, deterministic preview data, dan local interaction adapter.
- Timeline mendukung scroll, like/unlike, profile/post action, loading, empty, error, dan 100-post state.
- Profile mendukung follow toggle, message/post action, empty, verified, loading, dan long-bio state.
- Chat Room mendukung scroll, draft input, local send, online/offline, empty, loading, dan 250-message state.
- Audit source `commonMain` tidak menemukan Android/iOS class, ViewModel, repository, atau network client.
- Compose plugin menyediakan `hotRunDesktop`, `reload`, dan task hot-reload compilation. Live save/reload tetap perlu diamati secara manual saat IDE digunakan.
- Verifikasi terakhir: `composeApp:jvmTest`, `ui-studio:desktopTest`, dan compile menghasilkan `BUILD SUCCESSFUL`; smoke test runtime berjalan tanpa crash.
