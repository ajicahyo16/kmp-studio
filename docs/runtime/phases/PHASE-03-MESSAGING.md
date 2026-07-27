# Phase 03 — Messaging dan Realtime

## Dependency

Phase 01 selesai. Public identity tersedia untuk header room dan avatar.

## Tujuan

Menghidupkan daftar pesan, room, unread state, media picker, voice note, serta
sinkronisasi realtime.

## Actor

`Messaging`, dipartisi berdasarkan `roomId`. Membership room menentukan siapa
yang boleh membaca dan mengirim pesan.

## Model minimum

- `rooms`
- `room_members`
- `messages`
- `message_media`
- `read_cursors`
- `client_mutations` untuk deduplikasi pengiriman

## Operations

### Commands

- `CreateDirectRoom`
- `SendTextMessage`
- `AttachMediaMessage`
- `AttachVoiceMessage`
- `MarkRoomRead`
- `ArchiveRoom`

### Queries

- `ListRooms`
- `GetRoom`
- `ListMessages`
- `GetMediaUploadIntent`

### Realtime

- Message appended
- Room summary changed
- Read cursor changed

## Aturan domain

- Hanya member room yang dapat membaca atau menulis.
- Direct room untuk pasangan pengguna yang sama tidak boleh duplikat.
- `clientMessageId` membuat retry send idempotent.
- Runtime memvalidasi tipe, ukuran, durasi, dan ownership media.
- Audio wave disimpan sebagai metadata ringkas, bukan raw sample.

## Selesai ketika

- List room dan isi chat berasal dari runtime.
- Pesan optimistik tidak terduplikasi setelah retry/reconnect.
- Unread count dan mark-as-read konsisten.
- Media dan voice note memiliki upload lifecycle yang dapat dipulihkan.
- Shared transition Pesan → Room tetap bekerja dengan data runtime.
