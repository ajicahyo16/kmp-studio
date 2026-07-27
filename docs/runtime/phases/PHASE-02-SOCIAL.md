# Phase 02 — Social Graph dan Timeline

## Status

`Complete`

- Review: `review_542e43efb4b4d187bb25d436ff4fa8ab256fcebd`
- Development revision: `revision_ee06005d-f512-4003-85ab-8ccc8f9a2378`
- Proxy deployment: `ebbf564e-bf61-40ac-bbaa-0385b58bb2e2`
- Verification: 4 deterministic operation tests, `lacify doctor` tanpa
  blocker, proxy health `200`, dan protected Social endpoints `401` tanpa
  session.

## Dependency

Phase 01 selesai dan public identity dapat di-resolve dengan aman.

## Tujuan

Menghidupkan timeline, post detail, comment, like, repost, profile history,
followers, dan following.

## Actor

`Social`, dipartisi berdasarkan `communityId` untuk content stream. Relasi
pengguna menyimpan referensi public user ID, bukan menyalin data privat Identity.

## Model minimum

- `posts` dan `post_threads`
- `comments` dengan optional parent comment
- `post_likes` dan `comment_likes`
- `reposts`
- `follows`
- `post_reports`
- counter projection untuk like, comment, repost, follower, dan following

## Operations

### Commands

- `CreatePost`
- `CreateComment`
- `SetPostLike`
- `SetCommentLike`
- `Repost`
- `FollowUser`
- `UnfollowUser`
- `RemoveFollower`
- `DeletePost`
- `ReportPost`

### Queries

- `GetTimeline`
- `GetPostDetail`
- `GetProfilePosts`
- `GetFollowers`
- `GetFollowing`
- `GetTopRanks`
- `GetPostReposters`
- `GetPostCounters`
- `ListComments`
- `ListNewComments`

## Aturan domain

- Pagination memakai cursor stabil.
- Like dan follow bersifat idempotent.
- Counter diperbarui secara atomik dengan mutation.
- Remove follower hanya dapat dilakukan oleh pemilik follower list.
- Deleted content menggunakan tombstone agar cursor dan reference tetap aman.
- Hanya pemilik post yang dapat menghapus post dan melihat daftar reposter.
- Pemilik tidak dapat melaporkan post sendiri.
- Profile history, followers, dan following memakai cursor gabungan timestamp
  dan stable ID.
- Comment detail mengambil snapshot 20 item, memuat halaman lama dengan cursor,
  dan melakukan incremental delta sync hanya selama detail post terbuka.
- Merge komentar selalu deduplicate berdasarkan `commentId`; komentar balasan
  yang parent-nya belum termuat tetap terlihat dan kembali terkelompok setelah
  parent masuk dari halaman berikutnya.

## Selesai ketika

- Timeline dan detail tidak lagi memakai sample data pada APK.
- Posisi timeline tetap tersimpan setelah membuka comment lalu kembali.
- Profile history, followers, following, remove, dan unfollow bekerja.
- Test authorization, pagination, counter consistency, dan retry lulus.

## Implementasi APK

- Timeline, profile post history, followers, dan following memakai
  `SocialRepository`.
- Remove follower dan unfollow menggunakan optimistic UI, lalu melakukan
  recovery dari runtime jika mutation gagal.
- Public identity pada daftar followers/following di-resolve oleh proxy; APK
  tidak membentuk username atau avatar dari ID mentah.

## Verification

- `lacify validate`
- `lacify test` — authorization, pagination boundary, counter consistency, dan
  idempotent retry.
- `lacify integrate`
- Android debug compile dan Studio desktop compile.
- TypeScript proxy typecheck.
