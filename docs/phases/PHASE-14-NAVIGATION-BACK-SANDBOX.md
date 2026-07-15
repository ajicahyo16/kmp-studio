# Phase 14 — Navigation & Back Sandbox

Status: ⬜ Belum dimulai

## Tujuan

Menjalankan dan memeriksa transisi navigation Compose tanpa memerlukan Android atau iOS runtime untuk setiap iterasi visual.

## Scope

- Preview navigation stack
- Push dan pop transition
- Dialog dan modal bottom-sheet scenarios
- Fake predictive-back progress 0–100%
- Slider, drag gesture, dan keyboard controls
- Commit dan cancel back gesture
- Navigation event log

## Acceptance criteria

- Stack dapat di-reset secara deterministic
- Push/pop tidak memerlukan navigation platform native
- Back progress dapat dipreview tanpa mengubah production navigation state secara diam-diam
- Commit dan cancel menghasilkan state akhir yang benar
- Sandbox dapat didaftarkan melalui preview registry
- Unit test, compile, dan runtime smoke test berhasil

## Batasan

- Predictive-back yang tersedia adalah simulasi progress, bukan Android system compositor
- UIKit/SwiftUI navigation transition tetap memerlukan iOS runtime

