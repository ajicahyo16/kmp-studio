# Phase 2.2 — Device Viewport Catalog

Status: ✅ Selesai

## Tujuan

Memperluas registry berdasarkan unique iPhone viewport dan menyimpan physical resolution, DPR, release year, serta aliases secara terpisah dari logical layout.

Sumber viewport awal: [Screen Size Checker](https://screensizechecker.com/devices/iphone-viewport-sizes), diperbarui 8 Februari 2026 menurut halaman sumber.

## Checklist

- [x] Ganti metadata `density` ambigu dengan `devicePixelRatio` pada variant
- [x] Tambahkan physical width dan height
- [x] Tambahkan release year
- [x] Tambahkan aliases/model variants untuk viewport yang sama
- [x] Tambahkan sembilan unique iPhone viewport families
- [x] Pertahankan ID `iphone-pro` untuk kompatibilitas profile sebelumnya
- [x] Tampilkan variant dan DPR pada inspector
- [x] Simpan URL sumber pada calibration metadata
- [x] Jangan gunakan DPR untuk constraint logical Compose
- [x] Deteksi resolution ÷ DPR yang berbeda dari viewport sebagai warning, bukan error
- [x] Tambahkan unit test catalog
- [x] Compile dan smoke test Desktop

## Unique iPhone viewport

| Viewport | Family contoh |
|---|---|
| 440 × 956 | iPhone 17 Pro Max |
| 402 × 874 | iPhone 17 / 17 Pro |
| 420 × 912 | iPhone 17 Air |
| 430 × 932 | iPhone 15/16 Pro Max |
| 393 × 852 | iPhone 14/15/16 Pro |
| 428 × 926 | iPhone Plus dan older Pro Max |
| 390 × 844 | iPhone standard |
| 375 × 812 | iPhone mini |
| 375 × 667 | iPhone SE |

## Aturan data

- `DeviceConfiguration.widthDp/heightDp` menentukan logical layout.
- DPR tidak boleh mengubah constraint `DeviceFrame`.
- Physical resolution digunakan sebagai metadata dan fondasi screenshot export.
- Beberapa model dengan viewport sama dapat memiliki hardware chrome berbeda; profile family tetap berstatus `Estimated`.
- Resolution ÷ DPR tidak selalu identik dengan logical viewport, misalnya iPhone mini.

## Acceptance criteria

- [x] Semua unique viewport dari tabel sumber tersedia
- [x] Model dengan viewport identik dikelompokkan sebagai variants
- [x] Inspector menunjukkan viewport, resolution, DPR, dan model aliases
- [x] Profile tetap jujur sebagai `Estimated`/`Generic`
- [x] Catalog tests berhasil
- [x] Desktop runtime tidak crash

## Verifikasi

```bash
./run_gradle.sh :ui-studio:desktopTest
./run_gradle.sh :ui-studio:compileKotlinDesktop
./run_gradle.sh :ui-studio:run
```

## Catatan implementasi

- Catalog berisi 9 unique iPhone viewport families dan 25 model aliases dari tabel sumber.
- `DeviceVariant` menyimpan model, physical resolution, DPR, dan release year.
- Kasus iPhone mini dipertahankan sebagai warning karena resolution ÷ DPR berbeda dari logical viewport; data tersebut tidak ditolak.
- Profile family berfokus pada responsive layout. Model aliases dalam family yang sama masih dapat mempunyai notch/system chrome berbeda.
- Verifikasi terakhir: seluruh test dan compile menghasilkan `BUILD SUCCESSFUL`; smoke test Desktop berjalan tanpa crash.
