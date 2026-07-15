# Phase 2.1 — Device Calibration Foundation

Status: ✅ Selesai

## Tujuan

Mengganti preset viewport sederhana dengan model profile yang dapat menyimpan hasil pengukuran runtime per orientasi tanpa mengklaim semua data sebagai simulasi hardware sempurna.

## Checklist

- [x] Tambahkan konfigurasi eksplisit untuk portrait dan landscape
- [x] Pisahkan safe drawing, system bar, system gesture, dan display cutout insets
- [x] Tambahkan metadata akurasi `Measured`, `Estimated`, dan `Generic`
- [x] Tambahkan metadata OS dan sumber kalibrasi
- [x] Gunakan konfigurasi orientation aktif pada `DeviceFrame`
- [x] Gunakan safe drawing insets untuk Composition Local shared UI
- [x] Gunakan system bar insets hanya untuk chrome overlay
- [x] Sesuaikan warna system chrome dengan light/dark theme
- [x] Tampilkan label akurasi profile pada canvas dan inspector
- [x] Validasi profile registry saat startup
- [x] Tambahkan unit test profile dan orientation
- [x] Compile dan jalankan smoke test

## Batas scope

Phase ini membuat fondasi data calibrated profile. Pengambilan data otomatis dari device memerlukan module recorder Android dan iOS, sehingga belum termasuk scope project Desktop saat ini.

Semua profile awal diberi label `Estimated` atau `Generic`. Label `Measured` hanya boleh digunakan setelah data diekspor dari runtime device/simulator yang jelas.

## Struktur data

```text
DeviceModel
├── portrait: DeviceConfiguration
├── landscape: DeviceConfiguration
└── calibration: DeviceCalibration

DeviceConfiguration
├── viewport
├── safeDrawingInsets
├── systemBarInsets
├── systemGestureInsets
├── displayCutoutInsets
├── navigationType
└── cutout
```

## Acceptance criteria

- [x] Landscape tidak dihitung hanya dengan memutar inset portrait
- [x] Safe area production UI terpisah dari overlay status bar
- [x] UI menunjukkan tingkat kepercayaan setiap preset
- [x] Profile invalid ditolak oleh registry
- [x] Shared UI tetap tidak membaca nama device
- [x] Unit test berhasil
- [x] Desktop runtime tidak crash

## Verifikasi

```bash
./run_gradle.sh :ui-studio:desktopTest
./run_gradle.sh :ui-studio:compileKotlinDesktop
./run_gradle.sh :ui-studio:run
```

## Tahap lanjutan

- Android Device Profile Recorder
- iOS Device Profile Recorder
- Import/export calibrated profile JSON
- Cutout path, bukan hanya bentuk geometris sederhana
- Screenshot overlay dan pixel-diff tooling

## Catatan implementasi

- Seluruh profile awal tetap berlabel `Estimated` atau `Generic`; belum ada profile yang diklaim `Measured`.
- Registry memvalidasi viewport, density, dan inset non-negatif pada startup.
- Test mencakup profile registry, pemilihan konfigurasi orientation, invalid profile, dan Fit scale.
- Verifikasi terakhir: `desktopTest` dan `compileKotlinDesktop` menghasilkan `BUILD SUCCESSFUL`; smoke test runtime tetap berjalan tanpa crash.
