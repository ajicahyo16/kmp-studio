# Koni Runtime Roadmap

Dokumen ini membagi implementasi runtime Lacify menjadi lima fase. Setiap fase
memiliki Actor dan ownership boundary sendiri agar data tidak saling bocor dan
perubahan schema dapat dirilis secara bertahap.

## Urutan implementasi

1. [Phase 01 — Identity](./phases/PHASE-01-IDENTITY.md)
2. [Phase 02 — Social](./phases/PHASE-02-SOCIAL.md)
3. [Phase 03 — Messaging](./phases/PHASE-03-MESSAGING.md)
4. [Phase 04 — Economy](./phases/PHASE-04-ECONOMY.md)
5. [Phase 05 — Notification](./phases/PHASE-05-NOTIFICATION.md)

## Aturan bersama

- Setiap Actor adalah ownership boundary yang terpartisi.
- Semua perubahan database memakai migration baru yang forward-only.
- Aplikasi hanya mengakses data melalui operation terdeklarasi dan
  terparameterisasi.
- Timestamp dan nilai ekonomi ditetapkan runtime, bukan dipercaya dari client.
- Mutation penting harus idempotent.
- Media disimpan sebagai metadata dan object key; binary tidak disimpan di
  SQLite.
- Setiap fase harus lulus `lacify validate`, integration generation, test, dan
  review sebelum diterapkan.

## Release gate setiap fase

1. Tambahkan Actor, migration, dan operation.
2. Jalankan `lacify validate` dan test.
3. Jalankan `lacify integrate` untuk memperbarui adapter bertipe.
4. Jalankan `lacify review`.
5. Catat receipt ID dan daftar file yang berubah.
6. Tunggu persetujuan eksplisit sebelum `lacify apply-review`.
7. Setelah apply, jalankan `lacify doctor`.

Scaffold `Workspace/Note` yang ada sekarang hanya contoh awal. Penghapusan atau
penggantiannya dilakukan saat Phase 01 melalui migration/konfigurasi yang aman,
bukan dengan mengedit migration yang sudah pernah diterapkan.
