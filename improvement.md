Studio improvement

  Prioritas tertinggi

  1. AI control bridge

  Sediakan API lokal atau CLI agar AI dapat mengontrol Studio tanpa klik manual:

  studio select-screen login
  studio select-state error
  studio set-device pixel-9
  studio set-theme dark
  studio tap "Daftar"
  studio back --progress 0.5
  studio screenshot output.png

  Idealnya menggunakan HTTP/WebSocket lokal atau MCP server. Dengan begitu AI dapat:

  - Membuka screen tertentu.
  - Mengganti state dan device.
  - Menjalankan interaction.
  - Mengambil screenshot.
  - Membaca event dan error.
  - Membandingkan hasil dengan ekspektasi.

  Ini peningkatan dengan dampak terbesar.

  2. Semantic UI snapshot

  Screenshot saja tidak cukup. Studio sebaiknya bisa mengekspor struktur UI:

  {
    "screen": "login",
    "device": "Pixel 9",
    "nodes": [
      {
        "role": "TextField",
        "label": "Email",
        "bounds": [24, 280, 388, 336],
        "enabled": true
      },
      {
        "role": "Button",
        "label": "Masuk",
        "enabled": false
      }
    ]
  }

  AI kemudian dapat memahami:

  - Elemen mana yang tampil.
  - Posisi dan ukurannya.
  - Apakah tombol aktif.
  - Apakah teks terpotong.
  - Apakah target sentuh terlalu kecil.
  - Apakah semantics/accessibility sudah benar.

  3. Stable element identifiers

  Setiap elemen interaktif sebaiknya memiliki ID stabil:

  Modifier.studioTag("login.email")
  Modifier.studioTag("login.submit")
  Modifier.studioTag("login.sign-up")

  AI sebaiknya berinteraksi melalui ID, bukan koordinat mouse. Koordinat mudah rusak ketika ukuran device berubah.

  Contohnya:

  studio enter-text login.email "darlin@example.com"
  studio tap login.sign-up

  4. Screenshot regression dan visual diff

  Studio dapat menyimpan golden screenshot untuk kombinasi tertentu:

  login/
  ├── compact-light-empty.png
  ├── compact-dark-error.png
  ├── tablet-light-filled.png
  └── desktop-material-you.png

  Setelah AI mengubah UI, Studio otomatis menghasilkan diff:

  - Pixel yang berubah.
  - Persentase perubahan.
  - Area layout yang bergeser.
  - Screenshot sebelum dan sesudah.

  AI lalu bisa menilai hasil editnya sendiri, bukan hanya memastikan kode berhasil dikompilasi.

  5. Interaction scenario sebagai kode

  Scenario saat ini dapat dikembangkan menjadi DSL yang lebih lengkap:

  studioScenario("sign-up-flow") {
      startAt("login", state = "empty")
      enterText("login.email", "darlin@example.com")
      tap("login.sign-up")
      expectScreen("sign-up")
      dragBack(progress = 0.5f)
      capture("predictive-back-halfway")
      completeBack()
      expectScreen("login")
  }

  Scenario ini bisa digunakan untuk:

  - Demo interaktif.
  - Automated testing.
  - Screenshot capture.
  - Reproduksi bug.
  - AI verification.

  6. Runtime error channel

  Jika preview crash, AI perlu menerima laporan terstruktur:

  {
    "type": "PreviewCrash",
    "screen": "login",
    "state": "error",
    "exception": "IndexOutOfBoundsException",
    "message": "index 36 out of bounds for length 20",
    "source": "DeviceFrame.kt:95"
  }

  Lebih baik jika Studio tidak ikut tertutup. Gunakan error boundary pada setiap preview dan tampilkan:

  - Stack trace.
  - Tombol retry.
  - Copy diagnostic.
  - State dan konfigurasi saat crash.

  Kasus Material You tadi seharusnya hanya merusak preview frame, bukan menutup seluruh Studio.

  Fitur yang sangat membantu AI

  AI inspection mode

  Saat diaktifkan, klik elemen menampilkan:

  - Nama composable atau studio tag.
  - Bounds dan padding.
  - Warna beserta contrast ratio.
  - Typography.
  - Semantics.
  - Sumber file dan baris.
  - State yang menghasilkan elemen tersebut.

  AI bisa menerima data yang sama melalui API.

  Design rule checker

  Studio bisa otomatis mendeteksi:

  - Touch target di bawah 48 dp.
  - Teks terpotong.
  - Content keluar dari bounds.
  - Contrast buruk.
  - Duplikasi semantics.
  - Tombol tanpa accessible label.
  - Layout gagal pada font scale besar.
  - Konten tertutup keyboard atau safe area.

  AI kemudian mendapat masalah konkret untuk diperbaiki.

  State matrix

  Alih-alih memeriksa satu preview, Studio dapat membuat matriks:

   State      Compact    Tablet    Desktop    Dark    Font 1.5×
  ━━━━━━━━━  ━━━━━━━━━  ━━━━━━━━  ━━━━━━━━━  ━━━━━━  ━━━━━━━━━━━
   Empty            ✓         ✓          ✓       ✓            ⚠
  ─────────  ─────────  ────────  ─────────  ──────  ───────────
   Loading          ✓         ✓          ✓       ✓            ✓
  ─────────  ─────────  ────────  ─────────  ──────  ───────────
   Error            ⚠         ✓          ✓       ✓            ✕

  Klik sel membuka kombinasi tersebut. AI juga dapat meminta seluruh matriks diperiksa otomatis.

  Prompt context exporter

  Tambahkan tombol “Copy AI context” yang menghasilkan ringkasan:

  Screen: Login
  State: Invalid credentials
  Viewport: 393 × 852 dp
  Platform: Android
  Theme: Material You / Dark
  Font scale: 1.3
  Selected element: login.password
  Issue: supporting text overlaps submit button
  Relevant source: LoginScreen.kt:142
  Recent events:
  - EmailChanged
  - PasswordChanged
  - LoginClicked

  Ini membuat percakapan dengan AI jauh lebih presisi daripada mengirim “layout-nya rusak”.

  Menurut saya urutan implementasi terbaik:

  1. Preview error boundary agar Studio tidak crash.
  2. Stable element IDs dan semantic snapshot.
  3. CLI/control API.
  4. Screenshot capture dan visual diff.
  5. Interaction scenario DSL.
  6. MCP server agar AI bisa mengontrol semuanya langsung.
  7. Design-rule checker dan state matrix.

  Target akhirnya adalah loop seperti ini:

  Kamu memberi instruksi
          ↓
  AI mengubah commonMain
          ↓
  Hot Reload
          ↓
  AI memilih screen/state/device
          ↓
  AI menjalankan interaction
          ↓
  Screenshot + semantic snapshot + diagnostics
          ↓
  AI mengevaluasi dan memperbaiki lagi

  Kalau hanya memilih satu investasi besar, saya akan memilih MCP/control bridge ditambah semantic snapshot. Kombinasi itu
  mengubah Studio dari preview tool menjadi lingkungan kerja visual yang benar-benar dapat dioperasikan AI.conti