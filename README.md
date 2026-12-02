# RelyGo

RelyGo adalah aplikasi Android berbahasa Indonesia dan Inggris yang membantu pengguna menangani pekerjaan harian sederhana secara mandiri. Aplikasi ini menggabungkan panduan langkah demi langkah yang berjalan offline, perkakas saku berbasis sensor bawaan HP, peta serta navigasi rute GPS langsung di dalam aplikasi, dan asisten tanya jawab AI Mentor.

Proyek ini dibuat menggunakan Kotlin dan Android XML Views untuk kebutuhan proyek akhir mata kuliah Pemrograman Mobile.

## Latar Belakang

Banyak hal kecil sehari-hari yang sering membuat bingung atau menunda pekerjaan karena belum tahu urutannya atau takut salah langkah, misalnya cara menjahit kancing lepas, mengatasi keran yang menetes, mengecek kemiringan jalan sebelum mendongkrak mobil, atau mencari bengkel saat ban bocor di jalan.

RelyGo menyusun panduan praktis tersebut dalam bahasa yang singkat dan jelas beserta gambar ilustrasi di tiap langkahnya, lalu melengkapinya dengan alat ukur sensor HP dan petunjuk arah ke tempat bantuan terdekat.

## Fitur Utama

### 1. Panduan Praktis Offline (12 Panduan, 47 Langkah)

Seluruh panduan tersimpan di dalam aplikasi dan tetap bisa dibuka tanpa koneksi internet. Setiap langkah dilengkapi ilustrasi vektor animasi, catatan tips tambahan, peringatan keamanan, serta fitur **Bacakan** (Text-to-Speech) agar tetap bisa diikuti meski tangan sedang sibuk.

Daftar panduan terbagi menjadi 4 kategori:

- **Penampilan**
  - Pakai Dasi yang Rapi
  - Jahit Kancing yang Lepas
  - Setrika Kemeja Biar Nggak Kusut
  - Cuci Baju Tanpa Bikin Luntur
- **Rumah**
  - Pasang Rak atau Bingkai Lurus
  - Atasi Keran Netes dan Wastafel Mampet
  - Listrik Jeglek dan Ganti Lampu Aman
  - Tiga Simpul Tali Sehari-hari
- **Di Jalan**
  - Ganti Ban Bocor di Jalan
  - Jumper Aki Mobil yang Soak
  - Cek Oli Mesin dan Tekanan Angin Ban
- **Bantu Sekitar**
  - Pertolongan Awal Luka Kecil dan Luka Bakar Ringan

### 2. Perkakas Saku Berbasis Sensor HP (5 Alat)

RelyGo memanfaatkan sensor fisik perangkat keras yang ada di ponsel Android untuk kebutuhan pengukuran cepat di lapangan:

| Alat | Sensor yang Dipakai | Kegunaan Praktis |
| :--- | :--- | :--- |
| **Cek Miring & Waterpas** | Akselerometer | Mengecek apakah permukaan jalan cukup datar dan aman sebelum mendongkrak mobil (di bawah 3,5 derajat) serta meluruskan rak atau bingkai dinding. |
| **Pindai Dinding** | Magnetometer | Mengukur perubahan medan magnet (mikrotesla) di permukaan dinding sebagai pengecekan awal keberadaan logam atau pipa sebelum mengebor. Bukan alat uji listrik bersertifikat. |
| **Lampu Kerja** | Sensor Cahaya + Lampu Kilat Kamera | Membaca tingkat pencahayaan sekitar (lux) secara langsung dan menyalakan senter kamera sebagai lampu kerja. |
| **Cek Suara** | Mikrofon | Mengukur tingkat kebisingan (desibel) dan frekuensi puncak (Hz) secara langsung di layar untuk mendengar suara mesin atau dengung komponen. Audio tidak direkam maupun diunggah. |
| **Kontrol Lambaian** | Sensor Jarak Dekat + Sensor Cahaya | Membaca lambaian tangan maupun bayangan 2 sampai 5 cm di atas layar untuk berpindah ke langkah panduan berikutnya tanpa menyentuh layar saat tangan kotor. |

### 3. Sekitar & Navigasi Rute GPS di Dalam Aplikasi

- Mengambil titik GPS perangkat secara langsung untuk mencari lokasi **Bengkel**, **Toko Material**, atau **SPBU** terdekat melalui data OpenStreetMap (Overpass API dan Photon).
- Menampilkan peta interaktif tertanam menggunakan tile Esri World Street Map dengan cadangan Esri World Topo Map dan OpenStreetMap.
- Saat tombol **Rute** ditekan pada salah satu tempat, peta di halaman yang sama langsung melebar mulus menjadi layar penuh tanpa melempar pengguna ke aplikasi luar.
- Rute jalan dihitung melalui layanan publik OSRM lengkap dengan garis jalur rute, estimasi waktu tempuh (ETA), sisa jarak yang diperbarui mengikuti GPS, daftar instruksi belokan, tombol recenter, zoom, dan panduan suara opsional. Jika koneksi internet terputus, aplikasi tetap menyediakan rute garis lurus sebagai pegangan arah GPS.

### 4. AI Mentor

- Pengguna dapat bertanya lewat ketikan teks, input suara, atau lampiran foto dari kamera dan galeri.
- Jawaban diproses melalui Google Gemini API dan selalu disertai label tingkat keamanan langkah: **Aman Dikerjakan**, **Perlu Hati-Hati**, atau **Serahkan ke Ahli** (dengan tombol pintas menuju tab Sekitar).

### 5. Poin RelyGo, Pride Log, Pengingat & Pengaturan

- **Poin RelyGo**: Pengguna memperoleh poin lokal saat membuka aplikasi harian, menyelesaikan panduan, memakai perkakas saku, bertanya ke Mentor, atau menyimpan pengingat.
- **Pride Log & Pengingat Perawatan**: Mencatat panduan yang pernah diselesaikan beserta jadwal cek rutin yang bisa dijadwalkan sebagai notifikasi HP pada tanggal dan jam tertentu.
- **Profil, Foto & Pengaturan**: Pengguna bisa mengganti nama panggilan dan foto profil, memilih Bahasa Indonesia atau English, serta memakai mode Terang, Gelap, atau Ikuti Sistem. Semua data profil, riwayat chat, poin, dan pengingat disimpan secara lokal di perangkat.

## Teknologi yang Digunakan

- **Bahasa**: Kotlin
- **Antarmuka**: Android XML Views, ViewBinding, Material Components 3 (`1.14.0`), animasi vektor `Canvas`
- **Target SDK**: `minSdk 24` (Android 7.0), `compileSdk 37`, `targetSdk 37`, Java 11, AGP `9.3.3`
- **Jaringan & Peta**: `HttpURLConnection`, parser JSON ringan internal (`JsonMini`), `WebView` + SVG rute untuk peta tertanam tanpa ketergantungan SDK peta berbayar

## Struktur Proyek Singkat

```text
app/src/main/java/com/example/finalproject_pemrogramanmobile/
  MainActivity.kt               # Navigasi tab utama, chrome layar penuh, pengaturan tema & bahasa
  data/
    local/                      # GuideRepository (12 panduan), AppPreferences, LocaleHelper
    model/                      # Model panduan, langkah, diagram vektor, sensor, poin, rute GPS
  network/                      # GeminiMentorClient (AI Mentor), NearbyPlacesClient (OSM & OSRM), JsonMini
  sensors/                      # SensorMath (perhitungan kemiringan, FFT audio, haversine) & listener sensor
  ui/
    common/                     # AppleMotion, MentorOrbView, CelebrationBurstView
    guides/                     # Beranda, Semua Panduan, Ringkasan, Langkah, Diagram Vektor, Selesai
    mentor/                     # Layar chat AI Mentor & adapter pesan
    nearby/                     # Peta tertanam, pencarian lokasi, dan navigasi GPS layar penuh
    onboarding/                 # Pilih bahasa & masuk / buat akun lokal / mode tamu
    profile/                    # Profil pengguna, Pride Log, Pengingat, Aktivitas & Poin, Pengaturan
    tools/                      # 5 perkakas saku berbasis sensor

app/src/test/java/com/example/finalproject_pemrogramanmobile/
  GuideRepositoryTest.kt        # Validasi kelengkapan panduan dan pemetaan diagram langkah
  MentorTriageTest.kt           # Pengujian klasifikasi label aman AI Mentor
  NearbyPlacesParserTest.kt     # Pengujian parsing JSON tempat sekitar, rute OSRM, fallback, dan HTML peta
  PointsRulesTest.kt            # Pengujian aturan poin, batas harian, dan urutan peringkat
  SensorMathTest.kt             # Pengujian rumus kemiringan, desibel, FFT frekuensi, dan jarak haversine
  ExampleUnitTest.kt            # Pengujian dasar JVM
```

## Cara Menjalankan Proyek

1. Clone repositori ini:
   ```bash
   git clone https://github.com/s4tr10/RelyGo.git
   ```
2. Buka folder proyek menggunakan **Android Studio** (gunakan JDK 11 atau JBR bawaan Android Studio).
3. *(Opsional untuk AI Mentor)* Jika ingin mengaktifkan koneksi AI Mentor saat kompilasi, buat atau buka file `local.properties` di folder root proyek lalu tambahkan API Key Google AI Studio:
   ```properties
   GEMINI_API_KEY=masukkan_api_key_anda_di_sini
   ```
   File `local.properties` sudah dimasukkan ke `.gitignore` agar kunci API tidak ikut terunggah ke GitHub. Tanpa key tersebut, seluruh panduan offline, 5 perkakas sensor, dan fitur peta GPS tetap berjalan normal.
4. Sinkronkan Gradle lalu jalankan pada **Android Emulator** atau HP Android (minimal Android 7.0 / API 24).

## Pengujian (Unit Test)

Untuk menjalankan seluruh unit test JVM secara lokal:

- Di Windows (PowerShell / CMD):
  ```powershell
  .\gradlew.bat testDebugUnitTest
  ```
- Di macOS / Linux:
  ```bash
  ./gradlew testDebugUnitTest
  ```

Saat terakhir kali diuji (`./gradlew.bat --offline :app:testDebugUnitTest :app:assembleDebug`), seluruh 27 unit test pada 6 file uji lulus dan APK debug berhasil dibuat.

## Izin Aplikasi & Privasi

| Izin | Alasan Penggunaan |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Memuat peta sekitar, mencari tempat terdekat (OpenStreetMap), menghitung rute OSRM, cuaca ringkas, dan mengirim pertanyaan ke AI Mentor. |
| `ACCESS_FINE_LOCATION` & `ACCESS_COARSE_LOCATION` | Membaca koordinat GPS perangkat untuk fitur Sekitar dan pelacakan navigasi rute. |
| `CAMERA` | Menyalakan senter pada Lampu Kerja, mengambil foto kerusakan untuk AI Mentor, dan mengambil foto profil lokal. |
| `RECORD_AUDIO` | Membaca tingkat kebisingan (dB) dan frekuensi suara secara langsung pada alat Cek Suara tanpa menyimpan atau mengunggah rekaman suara. |
| `VIBRATE` | Memberikan umpan balik getar ringan saat kontrol lambaian tangan mendeteksi gestur. |
| `POST_NOTIFICATIONS` & `RECEIVE_BOOT_COMPLETED` | Menampilkan notifikasi pengingat perawatan tepat waktu di HP dan menjadwalkan ulang pengingat setelah perangkat dinyalakan ulang. |
