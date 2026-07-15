# Phase 11 — Accessibility Tools

Status: ✅ Selesai

## Scope

- [x] Touch-target overlay
- [x] High contrast dan grayscale
- [x] Color-vision filters
- [x] Reduce motion metadata
- [x] Text clipping/overflow diagnostics
- [x] Preset font-scale accessibility

## Acceptance criteria

- [x] Overlay tidak mengubah production constraints
- [x] Accessibility state dapat diterapkan pada seluruh multi-device preview
- [x] Diagnostics menjelaskan component, masalah, severity, dan rekomendasi

## Fitur

- Grid referensi 48 × 48 dp untuk memeriksa ukuran minimum hit area.
- Filter `High contrast`, `Grayscale`, `Protanopia`, `Deuteranopia`, dan `Tritanopia` menggunakan color matrix pada hasil render.
- Preset font scale: 1×, 1.15×, 1.3×, 1.5×, dan 2×.
- `reduceMotion` diteruskan melalui `LocalAppWindowInfo`, sehingga komponen production dapat membaca preference tanpa bergantung pada Studio.
- Diagnostic banner untuk inspeksi clipping, ellipsis, dan wrapping.
- Audit findings berdasarkan screen, viewport, font scale, dan mode simulasi aktif.
- Seluruh pengaturan disimpan melalui workspace preferences.

## Verifikasi

```bash
./run_gradle.sh :composeApp:jvmTest :ui-studio:desktopTest :ui-studio:compileKotlinDesktop
./run_gradle.sh :ui-studio:run
```

Hasil: seluruh test dan compile sukses; aplikasi terbuka tanpa runtime exception.

## Catatan Implementasi

- Filter dan overlay diterapkan setelah content production selesai di-layout. Karena itu keduanya tidak menambah padding atau mengubah constraints screen.
- State accessibility yang sama diteruskan ke setiap `DevicePreview`, termasuk multi-device mode.
- Touch-target grid saat ini merupakan penggaris visual, bukan pengukuran otomatis setiap semantics node.
- Text diagnostic saat ini menggabungkan heuristic viewport/font-scale dengan inspeksi visual. Pembacaan bounds dan overflow dari Semantics tree dapat menjadi pengembangan lanjutan.
