# MINEFY (Fabric 1.21.11, Java 21)
Music player Liquid Glass: top bar kapsul, menu panel, lirik melayang di langit.

- Format musik: **MP3, MP4/M4A (AAC), WAV**. Taruh di `config/minefy/music/` dengan nama `Artist - Judul.mp3`.
- Lirik: otomatis dicari dari lrclib.net (butuh internet) lalu disimpan sebagai `.lrc`. Bisa juga taruh `.lrc` sendiri.
- Musik berhenti otomatis saat keluar dari world/server.
- Tekan M untuk membuka menu. Klik bar MENU atau Esc untuk menutup.
- Build: upload ke GitHub, jalankan workflow `build` (Gradle 9.2.0).
