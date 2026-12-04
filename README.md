# Falak & Hisab Al Anwar Sarang (Android APK + Widget Layar Utama)

Proyek Android siap kompilasi otomatis menjadi **APK** melalui **GitHub Actions** (tanpa perlu Android Studio).

## Fitur Utama
- **Kalender Hijriyah (RTL) & Masehi** dengan acuan Hisab Qath'i Al Anwar, Pasaran Jawa, Gerhana, Hari Besar Islam, Agenda, Alarm, & Sinkronisasi Google Calendar / `.ics`.
- **Ijtima'** (*Hisab Qath'i Al Anwar* & *Hisab Jean Meeus* Kemenag/BMKG) lengkap dengan Mathla' Indonesia / Markaz & Koreksi Sidang Isbat.
- **Waktu Sholat & Tafshilul Hisab** dengan sinkronisasi penuh mode **WIB/WITA/WIT** dan **WIS**.
- **Hisab Falak** (Kompas Arah Qiblat, Roshdul Qiblat, Selisih WIB & WIS, Selisih Waktu Antar Daerah, & Deklinasi Mail A'zham 23° 26' 40") dengan opsi ganti tempat di setiap menu.
- **Widget Layar Utama HP (4×2 / bisa diperkecil 3×2)** yang otomatis sinkron lokasi, mode WIB/WIS, tanggal Hijriyah, Masehi & Pasaran, hitung mundur sholat berikutnya, dan 5 waktu sholat utama.

## Cara Build APK di GitHub
1. Ekstrak file ZIP ini.
2. Unggah **seluruh isi folder** (`app/`, `.github/`, `build.gradle`, `settings.gradle`, `gradle.properties`, `README.md`) langsung ke **halaman utama (root)** repositori GitHub Anda.
3. Jika folder tersembunyi `.github` tidak ikut terunggah lewat browser, klik **Add file → Create new file**, ketik persis `.github/workflows/build-apk.yml`, lalu tempel isi file workflow-nya.
4. Buka tab **Actions** → pilih **Build Android APK** → klik **Run workflow** (atau otomatis berjalan saat commit).
5. Setelah centang hijau, buka hasil build tersebut lalu unduh **Falak-Al-Anwar-Sarang-APK** di bagian **Artifacts**, ekstrak, dan instal `.apk` di HP.
