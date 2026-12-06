# 0114_HadirKu — Aplikasi Mobile Android

Aplikasi manajemen presensi dan kelas perkuliahan berbasis **Kotlin**, **Jetpack Compose**, dan arsitektur **MVVM**.

## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan aplikasi mobile **HadirKu** yang direkonstruksi secara riil berdasarkan riwayat *git commit*:

### 📅 Minggu 1 (2 Desember 2026 – 6 Desember 2026)
- **Inisialisasi & Setup Lingkungan** (`ab820ba`, `d69fea0`, `7350b6c`): *Initial commit*, konfigurasi `minSdk 24`, serta penambahan dependensi Navigation Compose, Retrofit, OkHttp, DataStore Preferences, dan Kotlin Coroutines pada `libs.versions.toml` dan `build.gradle.kts`.
- **Konfigurasi Build & Izin Jaringan** (`2a18443`, `23338d9`, `9cf1290`): Penyiapan konfigurasi root Gradle, izin jaringan (`INTERNET` & `usesCleartextTraffic`) pada `AndroidManifest.xml`, serta perapian struktur dasar proyek Jetpack Compose.
- **Layer Penyimpanan Lokal & Model DTO** (`3936d2d`, `5bd6b08`, `a03a774`, `74def06`, `7e96699`, `2ffae66`): Implementasi `TokenManager` berbasis DataStore Preferences untuk sesi JWT & role serta definisi awal DTO (`AuthModel`, `CourseModel`, `SessionModel`, `AttendanceModel`, `AssignmentModel`).
- **Sinkronisasi Model DTO dengan Spesifikasi SRS** (`275bb33`, `cc2eb0d`, `54a86de`, `6c995ac`): Penyesuaian atribut `ruang` dan `jadwal_hari_jam` pada `CourseModel`, penambahan `mode_presensi` (`MANDIRI`/`ABSEN_PANGGIL`) serta status `OPEN`/`CLOSED` pada `SessionModel`, penyesuaian `waktu_buka` dan `deadline_at` pada `AssignmentModel`, serta penambahan `LocalReportFile` untuk fitur penyimpanan berkas rekap lokal (`REQ-10`).