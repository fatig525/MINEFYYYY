# MINEFY (Fabric 1.21.11, Java 21)
Music player Liquid Glass: top bar kapsul, menu panel, lirik melayang di langit.
1. Cek versi di https://fabricmc.net/develop lalu sesuaikan gradle.properties.
2. `gradle wrapper` lalu `./gradlew build` (jar di build/libs).
3. Taruh musik di `.minecraft/config/minefy/music/`: `Artist - Judul.wav` dan lirik `Artist - Judul.lrc` ([mm:ss.xx]teks).
4. Tekan M untuk membuka menu; klik bar MENU atau Esc untuk menutup.
Catatan: pemutar bawaan hanya WAV (javax.sound). MP3/OGG butuh library decoder tambahan.
