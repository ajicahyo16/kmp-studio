# Phase 9 — Persistence & Resizable Panels

Status: ✅ Selesai

## Scope

- Persist screen, state, devices, theme, scale, locale, dan font scale
- Persist collapsed state serta ukuran panel
- Sidebar collapsible
- Inspector dapat di-resize dan dipindah kiri/kanan
- Gunakan JSON/Preferences Desktop tanpa database

## Checklist

- [x] Tambahkan Desktop Preferences store
- [x] Auto-save setiap perubahan Studio state
- [x] Validasi preview dan device ID saat restore
- [x] Fallback enum dan setting corrupt
- [x] Clamp scale, font, keyboard, dan panel size
- [x] Persist panel collapsed state
- [x] Sidebar collapse/expand
- [x] Sidebar horizontal resize
- [x] Inspector horizontal resize
- [x] Inspector dock kiri/kanan
- [x] Tambahkan persistence dan panel tests
- [x] Compile dan smoke test Desktop

## Acceptance criteria

- [x] Restart aplikasi memulihkan workspace terakhir
- [x] File setting corrupt memakai fallback default
- [x] Resize panel tidak mengganggu logical device viewport

## Catatan implementasi

- Persistence memakai `java.util.prefs.Preferences` pada node `studio/kmp-ui-studio`; tidak ada database.
- Preview ID, state ID, primary/selected/favorite devices, appearance, environment, serta panel layout dipulihkan saat startup.
- Invalid ID dibuang, enum invalid memakai fallback, dan nilai numerik di-clamp.
- `StudioStateHolder` mempublikasikan setiap perubahan ke settings store; Preferences dibiarkan melakukan asynchronous backing-store sync agar drag resize tidak tersendat.
- Sidebar dapat collapse dan di-resize antara 180–420 dp.
- Floating Inspector dapat collapse, di-resize antara 260–480 dp, dan di-dock ke kiri/kanan canvas.
- Resize hanya mengubah Studio chrome; logical device viewport tetap berasal dari profile.
- Tests mencakup round trip, corrupt values, state callback, panel clamping, dan selection restore.
- Verifikasi terakhir: seluruh JVM/Desktop test dan compile menghasilkan `BUILD SUCCESSFUL`; smoke test runtime berjalan tanpa crash.
