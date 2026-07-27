1. ini adalah anonymous app chat
2. yang membuat anonymous, user tidak bisa pake foto profile, foto profile nantinya akan menggunakan api dari dicebear avatar https://api.dicebear.com/10.x/notionists/svg?seed=vntenzjo


3. auth with google one tap:
        Google Auth (Hanya untuk Autentikasi Identity):
        Pengguna login menggunakan Google Sign-In di Frontend.
        Google mengembalikan ID Token yang memvalidasi bahwa mereka adalah pengguna sah (bukan bot).
        Anonimisasi di Layer Runtime Lacify:
        Di dalam Lacify Runtime, Anda membuat User Actor / Session Actor yang memetakan ID Google ke ID Anonim internal (misal: user_anon_8f9a2b).
        Foto profil tidak diambil dari Google, melainkan di-generate menggunakan Dicebear API (misal: https://api.dicebear.com/7.x/bottts/svg?seed=user_anon_8f9a2b).
        Autentikasi Realtime WebSocket (Lacify Realtime Substrate):

        Lacify menyediakan mekanisme mintRealtimeToken({ userId, audience, scope }) (seperti di 

        runtime-spec/src/realtime-auth.mjs
        ).
        Frontend membuka koneksi WebSocket ke Lacify Room Actor menggunakan token pendek tersebut via Bearer Header / Subprotocol.
        Room Actor akan mengenali pengirim pesan sebagai ID Anonim & Avatar Dicebear tanpa pernah membocorkan identitas Google pengirim ke pengguna lain di dalam room

4. register flow:
    - user pilih 1 dari 6 avatar
    - user pilih background warna avatar
    - user masukan nickname yang nantinya menjadi username di app
    - setelah itu next button > binding with google account

5. lucky spin page:
    - new user bisa spin 1x untuk mendapatkan coin



ekonomi: memakai coin sebagai mata uang
    - fungsi untuk gift ke antar user
    - gift akan saya buat menyusul menggunakan .lottie animation


screen:
    - splash
    - auth
    - lucky spin
    - timeline
        - following tab
        - trending tab
        - public tab
    - messages
    - author profile
        - avatar
        - badge
        - username
        - following
        - followers
        - charm
        - poin
        - background media
    - user profile
        - avatar
        - background media
        - charm
        - poin
        - badge
    - room screen
    - settings
    - shop
        - akan jual avatar,frame,border,card,background
    - gift
        - akan increase poin user

ui:
    - user material 3 expressive
    - material 3 shared transition
    - optimistic ui

user profile card spec:
    - like
    - comments
    - repost: plan/quote
    - avatar:
        - frame
        - character
        - background
        - border
    - username
    - badge

rank system:
    - poin dari gift yang di dapat dari orang lain
    - charm dari hasil gift ke orang lain
    - badge
        - villager
        - traveler
        - seer
        - oracle
        - prophet
        
