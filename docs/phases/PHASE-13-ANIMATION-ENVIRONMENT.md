# Phase 13 — Animation Environment

Status: ⬜ Belum dimulai

## Tujuan

Menyediakan metadata dan kontrol animasi global yang dapat digunakan shared UI pada seluruh device preview tanpa menambahkan dependency ke UI Studio.

## Scope

- Animation environment melalui Composition Local shared
- Play, pause, restart, dan replay request
- Duration multiplier 0.25×, 0.5×, 1×, dan 2×
- Reduce-motion policy terpusat
- Refresh-rate metadata 60, 90, dan 120 Hz
- State berlaku pada single dan multi-device preview
- Persistence pengaturan Animation Lab

## Acceptance criteria

- Shared component dapat membaca environment tanpa bergantung pada module `ui-studio`
- Restart menghasilkan request key deterministic
- Reduce motion dapat menonaktifkan transition non-esensial melalui helper bersama
- Semua device preview menerima state animation yang sama
- Existing production screen tetap dapat berjalan tanpa Animation Lab
- Unit test, compile, dan runtime smoke test berhasil

## Batasan

- Refresh-rate merupakan metadata simulasi, bukan penggantian refresh rate monitor fisik
- Pause hanya dapat mengontrol animasi yang menggunakan policy/helper Animation Lab

