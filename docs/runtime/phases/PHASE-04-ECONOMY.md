# Phase 04 — Coin, Gift, Shop, dan Inventory

## Dependency

Phase 01 selesai. Phase 02 diperlukan untuk pengiriman gift pada content.

## Tujuan

Membuat coin dan item kompetitif memiliki ledger yang aman, dapat diaudit, dan
tidak dapat dimanipulasi oleh client.

## Actor

`Economy`, dipartisi berdasarkan `userId`. Catalog publik dapat dibaca sebagai
projection terpisah, sedangkan wallet dan inventory tetap milik pengguna.

## Model minimum

- `wallets`
- `coin_ledger`
- `catalog_items`
- `inventory`
- `gift_transfers`
- `purchase_receipts`

## Operations

### Commands

- `CreditOnboardingReward`
- `PurchaseItem`
- `EquipItem`
- `SendGift`
- `VerifyStorePurchase`

### Queries

- `GetWallet`
- `ListLedgerEntries`
- `GetCatalog`
- `GetInventory`

## Aturan domain

- Saldo adalah hasil ledger; tidak pernah menerima saldo baru dari client.
- Semua debit dan credit atomik serta memiliki idempotency key.
- Coin tidak boleh negatif.
- Harga dan point value dibaca dari catalog runtime.
- Item hanya dapat dipasang bila dimiliki dan kompatibel.

## Selesai ketika

- Coin spin Phase 01 menghasilkan entry ledger.
- Shop, purchase, inventory, equip, dan gift bekerja end-to-end.
- Retry tidak menghasilkan debit atau reward ganda.
- Rekonsiliasi saldo dan test concurrent spending lulus.
