# Implementation Plan: Anonymous Social & Chat Platform (KMP + Compose Multiplatform)

Dokumen ini berisi rencana implementasi komprehensif per fase untuk membuat aplikasi **Anonymous Chat & Social Platform** berdasarkan spesifikasi bisnis di [`business-logic.md`](file:///Users/darlin/sebelah-new-architect/kmp-studio/business-logic.md) dan arsitektur `kmp-studio`.

---

## 📌 Phase Overview & Roadmap

```
Phase 1: Architecture, Core Domain & Data Layer
 └── Phase 2: Auth, Anonymization & Onboarding Flow
      └── Phase 3: Material 3 Expressive UI System & Component Library
           └── Phase 4: Social Core (Timeline, Profiles & User Card Spec)
                └── Phase 5: Gamification, Shop, Gift & Economy System
                     └── Phase 6: Lacify Realtime Anonymous Chat Substrate
                          └── Phase 7: UI Studio Desktop Registry & Platform Verification
```

---

## 🚀 Phase 1: Architecture, Core Domain & Data Layer [COMPLETED]

### Objectives:
- Menyusun arsitektur MVI/Clean Architecture di `composeApp/src/commonMain/kotlin`.
- Mendefinisikan data model domain untuk User, Post, Gift, Item Shop, Rank Badge, dan Chat Message.
- Menyiapkan Dicebear SVG Loader Client untuk Avatar Generator.

### Tasks:
1. **Data Models (`composeApp/.../domain/model`)**: [DONE]
   - `User.kt`: `id`, `anonId`, `googleId`, `username`, `dicebearSeed`, `avatarBgHex`, `points`, `charm`, `coins`, `badge` (`VILLAGER`, `TRAVELER`, `SEER`, `ORACLE`, `PROPHET`).
   - `AvatarSpec.kt`: `character`, `frame`, `border`, `background`.
   - `Post.kt`: `id`, `authorId`, `content`, `likesCount`, `commentsCount`, `repostsCount`, `createdAt`, `isLikedByMe`.
   - `Gift.kt`: `id`, `name`, `coinPrice`, `pointValue`, `lottieAssetPath`.
   - `ShopItem.kt`: `id`, `category` (`AVATAR`, `FRAME`, `BORDER`, `CARD`, `BACKGROUND`), `name`, `price`, `previewUrl`.
   - `ChatMessage.kt`: `id`, `roomId`, `senderAnonId`, `senderAvatarSeed`, `text`, `timestamp`.
2. **Rank Calculator Utility**:
   - `RankSystem.kt`: Logika kalkulasi badge user otomatis berdasarkan kriteria Point & Charm:
     - `Villager` (Default)
     - `Traveler` (Points > 100)
     - `Seer` (Points > 500)
     - `Oracle` (Points > 2000)
     - `Prophet` (Points > 10000)
3. **Dicebear Avatar Generator Service**:
   - URL Builder: `https://api.dicebear.com/10.x/notionists/svg?seed={seed}` dengan kustomisasi background color.

---

## 🔐 Phase 2: Auth, Anonymization & Onboarding Flow [COMPLETED]

### Objectives:
- Implementasi flow pendaftaran anonim 4 langkah.
- Integrasi contract Google Auth One Tap (`expect`/`actual`).
- Layer anonimisasi Lacify (`User ID Google` -> `User Anon ID`).

### Tasks:
1. **Register Flow Screens (`composeApp/.../ui/auth`)**: [DONE]
   - **Step 1**: Grid pemilih 1 dari 6 Notionists Avatar Seed dasar.
   - **Step 2**: Color Picker background avatar.
   - **Step 3**: Input field Nickname (Username unik aplikasi).
   - **Step 4**: Tombol Next & Trigger Google One Tap Binding.
2. **Google Auth Abstraction**:
   - `GoogleAuthManager` (`commonMain` expect class / interface).
   - `AndroidGoogleAuthManager` (`androidMain` actual menggunakan Credential Manager API).
   - `IosGoogleAuthManager` (`iosMain` actual menggunakan GoogleSignIn SDK).
3. **Lacify Anonymizer**:
   - Pemetaan token Google ke internal ID anonim (contoh: `user_anon_8f9a2b`).
   - Mencegah kebocoran ID Google/Email di UI maupun payload socket.

---

## 🎨 Phase 3: Material 3 Expressive UI & Shared Component Library [COMPLETED]

### Objectives:
- Membangun Material 3 Expressive Design System (Gradients, Glassmorphism, Micro-animations).
- Menyediakan komponen reusable sesuai spesifikasi `user profile card spec`.

### Tasks:
1. **Design Tokens & Theme (`composeApp/.../ui/theme`)**: [DONE]
   - Palette warna Material 3 Expressive (Dark/Light vibrant tone).
   - Typography khusus dengan Google Fonts (Inter / Outfit).
   - Expressive Card Shapes & Glassmorphism modifiers.
2. **Reusable UI Components (`composeApp/.../ui/components`)**: [DONE]
   - `DicebearAvatarView`: Render avatar SVG/Vector dengan layer: Frame + Character + Background + Border.
   - `ExpressiveBadge`: Chip visual untuk Rank Badge (*Villager*, *Traveler*, *Seer*, *Oracle*, *Prophet*).
   - `UserProfileCardSpec`: Card komponen post/profile yang memiliki:
     - Avatar bertingkat (Frame, Character, Background, Border).
     - Action buttons: Like, Comment, Repost (Plan/Quote).
     - Username & Rank Badge.
   - `SharedTransitionContainer`: Container animasi transisi antar-layar (Material 3 Shared Element).

---

## 📱 Phase 4: Social Core (Timeline, Profiles & Chat Rooms) [COMPLETED]

### Objectives:
- Menyusun layar sosial utama: Timeline, Messages, Profiles, dan Settings.
- Penerapan **Optimistic UI** pada interaksi Like, Repost, dan Kirim Pesan.

### Tasks:
1. **Timeline Screen (`ui/timeline`)**: [DONE]
   - Top Tab Row: **Following**, **Trending**, **Public**.
   - LazyColumn Feed dengan `UserProfileCardSpec` & Optimistic UI toggle like.
   - Post Creator Floating Action Button & Modal.
2. **Author & User Profile Screens (`ui/profile`)**: [DONE]
   - Header Media Background & Glassmorphic Card.
   - Statistik User: Avatar, Badge, Username, Followers, Following, Charm, Points, Coins.
   - Tab Content: Posts, Reposts, Activity.
3. **Messages & Room Screen (`ui/chat`)**: [DONE]
   - Messages List Screen (Daftar percakapan aktif).
   - Chat Room Screen (Header Anonim, Message Bubbles, Input Bar, Expressive Emoji Selector).
4. **Settings Screen (`ui/settings`)**:
   - Opsi preferensi UI, privasi anonim, keluarkan akun (logout), dan dokumentasi privasi.

---

## 🪙 Phase 5: Gamification, Shop, Gift & Economy System

### Objectives:
- Implementasi ekonomi berbasis Coin.
- Fitur Lucky Spin gratis untuk pengguna baru.
- Shop kosmetik avatar & Bottom Sheet Gift antar-pengguna.

### Tasks:
1. **Lucky Spin Screen (`ui/luckyspin`)**:
   - Wheel Canvas / Animated Rotation Component.
   - Klaim coin gratis 1x untuk *New User*.
   - Modal reward dengan animasi koin.
2. **Shop Screen (`ui/shop`)**:
   - Tab Kategori: Avatar, Frame, Border, Card, Background.
   - Grid Item Shop dengan Coin Price Tag.
   - Preview Live Avatar ketika item diklik.
   - Flow Pembelian (Deduct Coin, Unlock Item).
3. **Gift System (`ui/gift`)**:
   - Gift Modal / BottomSheet di Chat Room & Post.
   - Pilihan Item Gift (dengan penanda Coin).
   - Efek setelah kirim gift:
     - Meningkatkan **Charm** pengirim.
     - Meningkatkan **Points** penerima.
     - (Placeholder slot untuk `.lottie` animation).

---

## ⚡ Phase 6: Lacify Realtime Anonymous Chat Substrate

### Objectives:
- Hubungkan aplikasi ke **Lacify Realtime Substrate** untuk koneksi WebSocket anonim aman.

### Tasks:
1. **Lacify Realtime Client (`composeApp/.../data/lacify`)**:
   - Request `mintRealtimeToken({ userId, audience, scope })`.
   - WebSocket Client (`Ktor WebSockets` / `Lacify Substrate SDK`).
2. **Room Actor Integration**:
   - Join Room via Bearer Token.
   - Kirim & Terima pesan anonim (Payload hanya membawa `anonId` & `avatarSeed`).
   - Handling disconnect, reconnect & heartbeat.

---

## 🖥️ Phase 7: UI Studio Desktop Registry & Platform Verification

### Objectives:
- Mendaftarkan seluruh screen ke UI Studio Desktop Launcher.
- Verifikasi kompilasi dan build Android APK serta iOS Simulator Framework.

### Tasks:
1. **UI Studio App Registration (`ui-studio-app`)**:
   - Daftarkan screen states ke `studioScreen(...)`:
     - Auth & Register Preview
     - Lucky Spin Preview
     - Timeline (Following, Trending, Public) Preview
     - User & Author Profile Preview
     - Shop & Gift Preview
     - Room Chat Preview
2. **Verification Commands**:
   - Automated JVM/Desktop Test:
     ```bash
     ./run_gradle.sh :composeApp:jvmTest :ui-studio-core:desktopTest :ui-studio-app:desktopTest
     ```
   - Android Build:
     ```bash
     ./run_gradle.sh :androidApp:assembleDebug
     ```
   - iOS Framework Link:
     ```bash
     ./run_gradle.sh :composeApp:linkDebugFrameworkIosSimulatorArm64
     ```

---

*Dokumen ini dibuat secara otomatis sebagai panduan eksekusi proyek KMP Studio.*
