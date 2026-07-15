# Phase 10 — Screenshot Capture & Comparison

Status: ✅ Selesai

## Scope

- Capture viewport dengan/tanpa frame
- Export pada logical atau physical resolution
- Baseline naming deterministic
- Side-by-side, opacity overlay, dan difference heatmap
- Approve/update baseline

## Checklist

- [x] Capture Compose subtree tanpa Studio chrome
- [x] Viewport-only mode
- [x] Device-frame mode
- [x] Deterministic PNG naming
- [x] Current dan baseline directories
- [x] Approve/update baseline
- [x] Per-pixel difference metric
- [x] Difference heatmap PNG
- [x] Side-by-side preview
- [x] 50% opacity overlay
- [x] Difference preview
- [x] Toolbar dan Inspector controls
- [x] Tambahkan screenshot service tests
- [x] Compile dan smoke test capture

## Acceptance criteria

- [x] Screenshot tidak menyertakan Studio chrome
- [x] DPR metadata digunakan untuk physical export
- [x] Geometry diff dapat diperiksa terpisah dari platform text-rendering diff melalui overlay dan heatmap

## Output

- Capture terbaru: `screenshots/current/`
- Baseline yang disetujui: `screenshots/baseline/`
- Difference heatmap: `screenshots/difference/`
- Nama file memuat screen, device, theme, state, mode, dan resolusi sehingga stabil untuk regression test.
- Mode `Logical` mengekspor ukuran viewport Compose; mode `Physical` melakukan upscale berdasarkan resolusi fisik dan DPR profil device.

## Verifikasi

```bash
./run_gradle.sh :composeApp:jvmTest :ui-studio:desktopTest :ui-studio:compileKotlinDesktop
./run_gradle.sh :ui-studio:run
```

Hasil: seluruh test dan compile sukses; aplikasi desktop terbuka tanpa runtime exception.

## Catatan Implementasi

- Capture menggunakan Compose `GraphicsLayer`, sehingga toolbar, picker, dan Inspector Studio tidak ikut dalam PNG.
- Baseline sengaja tidak diabaikan Git agar dapat direview dan dibagikan. Folder `current` dan `difference` bersifat hasil sementara dan masuk `.gitignore`.
- Per-pixel metric bersifat exact. Perbedaan rasterisasi font antar OS/JDK tetap muncul sebagai diff; overlay dan heatmap membantu membedakannya secara visual dari perubahan layout. Klasifikasi otomatis geometry-versus-text berada di luar scope phase ini.
