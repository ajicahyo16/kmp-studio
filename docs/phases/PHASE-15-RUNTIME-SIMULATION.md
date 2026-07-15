# Phase 15 — Runtime Simulation

Status: ⬜ Belum dimulai

## Tujuan

Memberikan fake runtime environment agar screen dapat dikembangkan pada berbagai kondisi platform tanpa hardware atau permission asli.

## Scope

- Lifecycle: resumed, started, paused, stopped
- Permission: unknown, granted, denied, permanently denied
- Camera availability dan mock capture result
- Location availability dan mock coordinates
- Sensor presets: orientation, accelerometer, dan proximity
- Network: online, offline, slow, dan error
- Keyboard state terintegrasi dengan environment
- Shared runtime contract dan Composition Local

## Acceptance criteria

- Production component hanya bergantung pada shared contract
- Fake state berlaku konsisten pada multi-device preview
- Perubahan state tercatat pada event log
- Default environment aman saat dijalankan di production launcher
- Tidak ada klaim bahwa fake sensor merepresentasikan hardware timing asli
- Unit test, compile, dan runtime smoke test berhasil

