# Phase 6 — Developer Utilities

Status: ✅ Selesai

## Tujuan

Menambahkan alat bantu pengembangan setelah alur preview utama stabil.

## Checklist MVP utilities

- [x] Tambahkan event logger
- [x] Tampilkan event log sederhana
- [x] Tambahkan Reset Preview State
- [x] Gunakan Compose Hot Reload sebagai reload mechanism
- [x] Tambahkan keyboard shortcuts
- [x] Tambahkan grid overlay
- [x] Tambahkan keyboard simulation
- [x] Tambahkan keyboard behavior: Resize, Overlay, dan Pan
- [x] Tambahkan font scale
- [x] Tambahkan locale selector
- [x] Tambahkan responsive width helpers
- [x] Tambahkan fallback untuk screen/state invalid
- [x] Compile dan jalankan aplikasi

## Keyboard shortcuts

| Shortcut | Action |
|---|---|
| Cmd/Ctrl + K | Fokus pencarian screen |
| Cmd/Ctrl + R | Reset preview state |
| Cmd/Ctrl + D | Toggle dark mode |
| Cmd/Ctrl + G | Toggle grid |
| Cmd/Ctrl + M | Toggle multi-device |
| Cmd/Ctrl + 0 | Fit device |
| Cmd/Ctrl + + | Zoom in |
| Cmd/Ctrl + - | Zoom out |

## Optional setelah MVP

- [ ] Screenshot export PNG
- [ ] Screenshot dengan/tanpa device frame
- [ ] Custom device dialog
- [ ] Persistence setting Desktop
- [ ] Favorite dan recent screens
- [ ] Resizable sidebar dan inspector

## Acceptance criteria

- [x] Action screen dapat dicatat tanpa backend
- [x] Reset mengembalikan preview ke state awal
- [x] Shortcut mendukung Cmd pada macOS dan Ctrl pada Desktop lain
- [x] Grid dan keyboard simulation dapat diaktifkan/dimatikan
- [x] Utility tidak mengubah production composable
- [x] Kegagalan lookup registry tidak menutup seluruh Studio

## Verifikasi

```bash
./run_gradle.sh :composeApp:jvmTest
./run_gradle.sh :ui-studio:desktopTest
./run_gradle.sh :ui-studio:compileKotlinDesktop
./run_gradle.sh :ui-studio:run
```

## Catatan implementasi

- Toolbar menyediakan Search, Reset, dan Single/Multi toggle serta status screen/device.
- Reset menaikkan `previewInstanceKey`, sehingga seluruh local interaction state dibuat ulang tanpa restart aplikasi.
- Event logger menyimpan maksimal 100 event terbaru dan Inspector menampilkan 10 event terakhir.
- Keyboard simulation mendukung Resize, Overlay, dan Pan dengan tinggi 160–420 dp.
- Font scale disimulasikan melalui `LocalDensity` dengan density logical tetap sama; locale tersedia pada `AppWindowInfo`.
- Responsive helper menggunakan batas Compact `<600dp`, Medium `<840dp`, dan Expanded `>=840dp`.
- Shortcut: Cmd/Ctrl+K, R, D, G, M, 0, +, dan -.
- Tombol reload manual tidak ditambahkan karena Compose Hot Reload menyediakan `hotRunDesktop` dan `reload`; Reset menangani local preview state.
- Screenshot export, custom device persistence, favorites, dan resizable panels tetap optional setelah MVP.
- Verifikasi terakhir: seluruh JVM/Desktop test dan compile menghasilkan `BUILD SUCCESSFUL`; smoke test runtime berjalan tanpa crash.
