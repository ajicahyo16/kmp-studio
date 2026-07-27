# Phase 05 — Notification

## Dependency

Phase 02, 03, dan 04 menyediakan event sumber.

## Tujuan

Menggabungkan event like, comment, repost, follow, gift, dan pesan menjadi inbox
notifikasi pengguna.

## Actor

`Notification`, dipartisi berdasarkan `recipientUserId`.

## Model minimum

- `notifications`
- `notification_groups`
- `read_state`
- `event_deduplication`
- `delivery_preferences`

## Operations

### Commands

- `IngestNotificationEvent`
- `MarkNotificationRead`
- `MarkAllNotificationsRead`
- `UpdateNotificationPreferences`

### Queries

- `ListNotifications`
- `GetUnreadNotificationCount`
- `GetNotificationPreferences`

## Aturan domain

- Event lintas Actor membawa reference ID dan public snapshot minimum.
- Event ID unik mencegah notifikasi ganda.
- Event serupa dapat digabung dalam jendela waktu tertentu.
- Membaca notifikasi tidak mengubah sumber event.
- Payload push tidak berisi data privat atau isi pesan sensitif.

## Selesai ketika

- Halaman notification memakai runtime dan mendukung cursor pagination.
- Badge navbar mengikuti unread count.
- Mark read dan mark all read konsisten antarperangkat.
- Like/comment/follow/gift menghasilkan notifikasi tepat satu kali.
- Deep link menuju resource tetap aman saat resource sudah dihapus.
