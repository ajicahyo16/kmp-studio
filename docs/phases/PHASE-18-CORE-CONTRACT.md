# Phase 18 — Core Public Contract

Status: ✅ Selesai

- Stable facade tersedia di `studio.core.api`.
- Registry wajib diinjeksi; tidak ada global project registry di core.
- `StudioPreviewEnvironment` dan `StudioPreviewHost` menjadi boundary project.

Verifikasi: duplicate IDs dan empty registry ditolak oleh core tests.
