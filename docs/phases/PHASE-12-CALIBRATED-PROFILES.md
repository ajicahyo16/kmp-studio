# Phase 12 — Calibrated Profile Import

Status: ✅ Selesai

## Scope

- [x] Schema JSON versioned
- [x] Import/export calibrated device profile
- [x] Android dan iOS recorder contract
- [x] Cutout bounds/path
- [x] Validation report serta migration
- [x] Label Measured/Estimated/Generic

## Acceptance criteria

- [x] Profile invalid tidak masuk registry
- [x] Source, OS, capture time, dan navigation mode tersedia
- [x] Measured hanya digunakan untuk data runtime nyata
- [x] Import tidak menimpa built-in profile secara diam-diam

## Schema dan contract

- Schema aktif: `schemaVersion: 1`.
- Schema v0 dapat dimigrasikan ke v1; versi di atas versi aktif ditolak.
- Recorder metadata berisi `platform`, `runtimeMeasured`, dan `version`.
- Profile `Measured` wajib memiliki recorder runtime, `capturedAt`, dan platform recorder yang sama dengan device.
- Desktop/generic profile tidak dapat mengklaim label `Measured`.
- Cutout mendukung bentuk bawaan serta bounds dengan optional `pathData`.

## Import dan export

- JSON dapat ditempel, divalidasi, lalu di-import melalui Inspector.
- Profile tersimpan di `device-profiles/<id>.json` dan dimuat kembali saat Studio dibuka.
- Built-in ID selalu dilindungi dari overwrite.
- Imported ID yang sama ditolak kecuali caller meminta replacement secara eksplisit.
- Export profile terpilih menampilkan JSON di Inspector dan menulis file lokal.
- JSON recorder asli dipertahankan untuk menjaga provenance profile `Measured`.

## Verifikasi

```bash
./run_gradle.sh :composeApp:jvmTest :ui-studio:desktopTest :ui-studio:compileKotlinDesktop
./run_gradle.sh :ui-studio:run
```

Hasil: seluruh test dan compile sukses; aplikasi terbuka tanpa runtime exception.

## Catatan Implementasi

- Validation report memisahkan error dan calibration warning. Hanya report tanpa error yang dapat masuk registry.
- Test mencakup JSON round-trip, metadata source/OS/navigation, aturan `Measured`, collision built-in, dan explicit replacement.
- `pathData` disimpan secara lossless dalam profile. Preview Phase 12 menggunakan cutout bounds sebagai fallback visual; parsing path vector presisi dapat ditambahkan tanpa mengubah schema.
