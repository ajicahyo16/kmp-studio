# Phase 16 — Performance Monitor

Status: ⬜ Belum dimulai

## Tujuan

Menampilkan kualitas frame animation pada runtime Desktop sebagai sinyal awal sebelum profiling pada perangkat fisik.

## Scope

- Desktop frame-time sampling
- FPS rolling average
- P50, P95, dan worst frame time
- Dropped/slow-frame indication berdasarkan target refresh rate
- Collapsible performance panel
- Start, stop, reset, dan sample window
- Export ringkasan diagnostic

## Acceptance criteria

- Monitor tidak menyebabkan recomposition production content pada setiap frame
- Target frame budget mengikuti preset 60/90/120 Hz
- Sampling memiliki bounded memory
- UI menjelaskan bahwa angka berasal dari Desktop compositor
- Unit test metric calculation, compile, dan runtime smoke test berhasil

## Batasan

- Hasil tidak menggantikan Android Macrobenchmark, Perfetto, Instruments, atau physical-device profiling

