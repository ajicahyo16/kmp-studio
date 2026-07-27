# Phase 01 — Identity dan Onboarding

## Tujuan

Mengganti data autentikasi dan profil palsu dengan sumber data runtime untuk
Google Sign-In, anonymous setup, profile, logout, dan hadiah coin pengguna baru.

## Actor

`Identity`, dipartisi dengan `userId`.

Actor ini memiliki profil, public handle, avatar, status onboarding, dan saldo
ringkas milik satu pengguna. Token Google mentah tidak disimpan. Identitas Google
yang sudah diverifikasi disimpan sebagai provider subject yang unik.

## Model minimum

- `users`: id, provider subject, anonymous id, username, status, created time.
- `profiles`: avatar character/frame/border/background dan profile media.
- `progression`: points, charm, tier-derived data.
- `onboarding_rewards`: hasil spin, status claimed, idempotency key.
- `sessions`: session metadata yang dapat dicabut; secret disimpan secara aman.

## Operations

### Commands

- `SignInWithGoogle`
- `CreateAnonymousProfile`
- `UpdateProfile`
- `ClaimNewUserSpin`
- `RevokeSession`

### Queries

- `GetCurrentUser`
- `GetPublicProfile`
- `CheckUsernameAvailability`

## Aturan domain

- Username dinormalisasi dan unik.
- Tier dihitung dari points; client tidak boleh mengirim tier.
- Spin hanya dapat diklaim sekali dan mencakup hasil zonk.
- Jumlah coin berasal dari tabel reward server.
- Logout mencabut session aktif tanpa menghapus profil.

## Integrasi aplikasi

- Tambahkan repository interface untuk auth/profile.
- Pertahankan fake repository sebagai preview Studio.
- Android memakai adapter hasil `lacify integrate`.
- UI menangani loading, retry, session expired, dan username conflict.

## Selesai ketika

- Login hingga profile memakai runtime pada APK debug.
- Restart aplikasi mempertahankan session yang valid.
- Logout kembali ke halaman auth dan session lama tidak dapat dipakai.
- Spin tidak dapat diklaim dua kali, termasuk setelah retry atau restart.
- Test partition isolation, uniqueness, dan idempotency lulus.
