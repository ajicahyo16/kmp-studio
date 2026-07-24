# Quick Start Guide - Running UI Studio

## Menjalankan UI Studio

Gunakan perintah berikut untuk menjalankan UI Studio:

```bash
./run_gradle.sh :ui-studio-app:run
```

**Catatan:** Jangan gunakan `:hotRunDesktop` karena membutuhkan JDK 21 dari JetBrains yang belum terkonfigurasi.

## Testing Material You Fix

Material You crash (Index 36 out of bounds) sudah diperbaiki. Untuk test:

1. Jalankan Studio:
   ```bash
   ./run_gradle.sh :ui-studio-app:run
   ```

2. Pilih screen "Profile Example" dari sidebar

3. Buka Inspector panel (panel kanan)

4. Aktifkan toggle **"Material You preview"**

5. Coba ubah:
   - Seed color (klik color picker)
   - Style (TonalSpot, Vibrant, Expressive, dll)
   - Contrast level (slider)
   - Light/Dark mode

6. Verify tidak ada crash

## Known Issues

### Hot Reload Tidak Tersedia
Issue: `Cannot find a Java installation matching: {languageVersion=21, vendor=JetBrains}`

**Workaround:** Gunakan regular run task (`:ui-studio-app:run`) tanpa hot reload. Hot reload membutuhkan JDK 21 khusus dari JetBrains.

## Phase 1 Features

### Snapshot Export
Klik tombol **"Snapshot"** di toolbar untuk export struktur UI semantik ke JSON:
- Output: `~/Desktop/studio-snapshots/`
- Format: `{screenId}_{stateId}_{deviceId}_{theme}_{timestamp}.json`

### Studio Tags
Semua elemen di Profile Example sudah memiliki `studioTag` untuk identifikasi stabil:
- `profile.followButton`
- `profile.messageButton`
- `profile.displayName`
- dll

Lihat `docs/PHASE1_SUMMARY.md` untuk detail lengkap.
