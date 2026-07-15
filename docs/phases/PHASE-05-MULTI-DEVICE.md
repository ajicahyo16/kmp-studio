# Phase 5 — Multi-Device Mode

Status: ✅ Selesai

## Tujuan

Merender screen dan preview state yang sama pada beberapa viewport perangkat sekaligus.

## Checklist

- [x] Tambahkan `selectedDeviceIds` ke `StudioState`
- [x] Tambahkan `multiDeviceMode` ke `StudioState`
- [x] Buat multi-device selector
- [x] Tambahkan toggle Single/Multi
- [x] Render satu device pada Single mode
- [x] Render beberapa device pada Multi mode
- [x] Gunakan layout horizontal atau gallery yang dapat di-scroll
- [x] Tampilkan nama device
- [x] Tampilkan ukuran viewport
- [x] Pertahankan primary selected device
- [x] Bagikan selected screen ke semua device
- [x] Bagikan preview state ke semua device
- [x] Hitung Fit scale per device
- [x] Pastikan device tidak terpotong saat Fit aktif
- [x] Uji kombinasi phone dan tablet

## State target

```text
selectedDeviceIds: Set<String>
multiDeviceMode: Boolean
scale: Float
fitToCanvas: Boolean
```

## Acceptance criteria

- [x] Single mode tetap berfungsi seperti Phase 2
- [x] User dapat memilih lebih dari satu device
- [x] Semua device menampilkan screen yang sama
- [x] Semua device menampilkan preview state yang sama
- [x] Setiap device mempertahankan logical viewport masing-masing
- [x] Canvas dapat di-scroll ketika semua device tidak muat
- [x] Fit scale dihitung tanpa menghasilkan scale di atas batas default

## Verifikasi

```bash
./run_gradle.sh :ui-studio:desktopTest
./run_gradle.sh :ui-studio:compileKotlinDesktop
./run_gradle.sh :ui-studio:run
```

## Catatan implementasi

- Multi mode menggunakan `LazyRow` dengan key device yang stabil.
- Selection tidak boleh kosong; bila primary device dihapus, device terpilih berikutnya dipromosikan otomatis.
- Memilih device melalui selector Single juga menambahkannya ke gallery selection.
- Fit scale dihitung per device berdasarkan batas lebar item dan tinggi canvas; logical constraints viewport tetap tidak berubah.
- Semua device menerima `StudioScreenDefinition` dan preview-state ID yang sama. Local interaction state tetap terisolasi per preview instance.
- Foldable belum tersedia di registry sehingga kombinasi runtime yang diverifikasi saat ini adalah phone dan tablet.
- Verifikasi terakhir: seluruh JVM/Desktop test dan compile menghasilkan `BUILD SUCCESSFUL`; smoke test runtime berjalan tanpa crash.
