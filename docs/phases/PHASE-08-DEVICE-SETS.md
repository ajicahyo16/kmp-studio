# Phase 8 — Device Sets & Better Picker

Status: ✅ Selesai

## Scope

- Search dan group device berdasarkan platform/category
- Favorite device
- Select all/clear dengan invariant minimal satu device
- Named device sets seperti Phone QA dan Responsive
- Compact multi-device controls
- Simpan primary device secara eksplisit

## Checklist

- [x] Tambahkan Responsive Compact 360 × 800
- [x] Tambahkan Responsive Medium 600 × 900
- [x] Tambahkan Responsive Expanded 840 × 1100
- [x] Tambahkan Phone QA set
- [x] Tambahkan Responsive set
- [x] Tambahkan Apple Phones set
- [x] Tambahkan Android Phones set
- [x] Tambahkan search berdasarkan model/manufacturer/category
- [x] Group berdasarkan platform dan category
- [x] Tambahkan favorite device
- [x] Tambahkan Select All dan Primary Only
- [x] Tandai primary device pada picker
- [x] Tambahkan unit tests
- [x] Compile dan smoke test Desktop

## Acceptance criteria

- [x] User dapat mengaktifkan satu device set dalam satu tindakan
- [x] Device list panjang tetap mudah dicari
- [x] Selection invariant dan Fit scale tetap terjaga

## Catatan implementasi

- Quick set tersedia untuk Phone QA, Responsive, Apple Phones, dan Android Phones.
- Responsive set memakai viewport logical 360 × 800, 600 × 900, dan 840 × 1100 tanpa system chrome.
- Search mencocokkan family name, manufacturer, category, dan model aliases.
- Favorites diurutkan lebih dahulu tanpa mengubah selection.
- Select All dan named set mempertahankan primary device jika masih termasuk dalam hasil selection.
- Primary Only menghapus device lain tanpa pernah menghasilkan selection kosong.
- Test menemukan regresi primary-device pada implementasi awal; selection rule sudah diperbaiki.
- Verifikasi terakhir: seluruh JVM/Desktop test dan compile menghasilkan `BUILD SUCCESSFUL`; smoke test runtime berjalan tanpa crash.
