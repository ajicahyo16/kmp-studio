# Phase 17 — Animation Preview DSL

Status: ⬜ Belum dimulai

## Tujuan

Membuat scenario animasi dapat didaftarkan, diputar ulang, dan dibandingkan secara deterministic melalui registry Studio.

## Scope

- Animation preview definition dan registry
- Initial state, action sequence, dan expected final state
- Delay/timeline step terkontrol
- Deterministic restart dan replay
- Scenario selector pada Inspector
- Capture checkpoint untuk screenshot comparison
- Contoh loading, expand/collapse, content transition, dan navigation scenario

## Acceptance criteria

- User-defined component tetap dapat mendaftarkan scenario sendiri
- Scenario tidak menyimpan ViewModel production di module Studio
- Replay dimulai dari initial state yang sama
- Invalid sequence menghasilkan diagnostic yang jelas
- Screenshot checkpoint memiliki naming deterministic
- Unit test, compile, dan runtime smoke test berhasil

## Batasan

- Pixel-identical animation frame lintas OS tidak dijamin karena rasterization dan frame scheduling berbeda

