# 0114_HadirKu — Aplikasi Mobile Android

## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek 0114_HadirKu yang direkonstruksi secara riil berdasarkan riwayat git commit:

🗓️ **Minggu 1 (2 Desember 2026 - 6 Desember 2026)**

* **Inisialisasi & Setup Lingkungan** ( `ab820ba`, `d69fea0`, `7350b6c`, `8cc680a`, `2a18443`, `b3c6b7e`, `23338d9`, `9cf1290`, `a53e26a`, `c659115` ): Initial commit, konfigurasi `minSdk 24`, skema awal SQL, konfigurasi root Gradle, izin jaringan pada `AndroidManifest.xml`, perapian struktur direktori proyek, serta dependensi Navigation Compose, Retrofit, OkHttp, DataStore Preferences, dan Kotlin Coroutines.
* **Layer Penyimpanan Lokal & Model DTO** ( `3936d2d`, `5bd6b08`, `a03a774`, `74def06`, `7e96699`, `2ffae66`, `275bb33`, `cc2eb0d`, `54a86de`, `6c995ac`, `2ba03f8` ): Implementasi `TokenManager` berbasis DataStore Preferences untuk sesi JWT dan role, definisi model DTO (`AuthModel`, `CourseModel`, `SessionModel`, `AttendanceModel`, `AssignmentModel`, `LocalReportFile`) sesuai spesifikasi SRS, serta dokumentasi progres Minggu 1.

🗓️ **Minggu 2 (7 Desember 2026 - 12 Desember 2026)**

* **Layer Jaringan, Repository & Dependency Injection** ( `3da88eb`, `89cbc34`, `0425f32`, `95f6943`, `c549046`, `69a6cfa`, `4908b5f`, `b4937f7`, `941fe8c`, `92bef8a`, `fa697ac`, `49d61b1` ): Implementasi `AuthInterceptor`, `TokenAuthenticator`, interface Retrofit `HadirKuApiService`, `HadirKuRepository`, konfigurasi `AppContainer` (`BASE_URL`), `HadirKuApplication`, serta sinkronisasi endpoint profil (`api/users/me`), kelas, sesi, presensi, dan tugas dengan backend.
* **State Management ViewModel & Ekspor Laporan** ( `161a427`, `e6a352d`, `0dcc3c3`, `5a4ddfa`, `6670804`, `31e14cd`, `3c2a381`, `72fcdda`, `4c97b74`, `7081778`, `2942d33`, `9d0dc1f`, `19b347e` ): Pembangunan `AuthViewModel`, `CourseViewModel`, `SessionViewModel`, `AssignmentViewModel`, `StudentViewModel`, `PenyediaViewModel`, serta `LocalReportHelper` dan `ReportViewModel` untuk ekspor rekap kehadiran ke format `.csv` dan `.txt` (`REQ-10`).
* **Antarmuka Jetpack Compose, Navigasi & Aset** ( `60862c0`, `3fa123e`, `592f726`, `17619e5`, `c2416a`, `df093ee`, `735a86c`, `318a654`, `7ee6f0d`, `25eb0ee`, `752d5a2`, `912698b`, `3b3a75c`, `b16f133`, `1249f97`, `2e4bfdf`, `2f2a970`, `6d94c0a`, `b1a4471`, `28148f8` ): Implementasi komponen UI global, layar autentikasi (`LoginScreen`, `RegisterScreen`, `ProfileScreen`), manajemen mahasiswa (`StudentScreen`), beranda & detail (`HomeScreen`, `CoursesScreen`, `CourseFormScreen`, `CourseDetailScreen`, `SessionDetailScreen`, `AssignmentDetailScreen`), kontrak navigasi (`DestinasiNavigasi`, `PengelolaHalaman`, `MainActivity`), dan ikon launcher aplikasi.
* **Validasi Formulir SRS, Sinkronisasi Profil & Unit Test** ( `8392863`, `9c9fd50`, `ede10cc`, `582590d`, `49049ab`, `2d88b5f`, `b8b05df`, `3ad7087`, `4a307c0`, `1b1a1b9`, `87b54f0`, `81871fe`, `375eab0`, `a01ba55` ): Penambahan utilitas validasi terpusat pada `FormValidation.kt`, komponen global (`HadirKuEmptyState`, badge status) pada `KomponenUmum.kt`, sinkronisasi profil otomatis pasca-registrasi, serta pengujian unit pada `FormValidationTest.kt`.

🗓️ **Minggu 3 (13 Desember 2026 - 19 Desember 2026)**

* **Dokumentasi Repositori & Sinkronisasi Backend:** Finalisasi dokumentasi `README.md` aplikasi mobile dan penyelarasan riwayat progres dengan repositori backend `0114_API_HadirKu`.

🗓️ **Minggu 4 (28 Desember 2026)**

- **Konfigurasi FileProvider & Jaringan** ( `d5e8ac4`, `58361cc`, `595c22a` ): Menambahkan konfigurasi `FileProvider` pada `AndroidManifest.xml` dan `file_paths.xml` untuk mendukung pembukaan berkas laporan lokal di Android 7–9, serta menambahkan komentar petunjuk konfigurasi `BASE_URL` pada `AppContainer`.
- **Keamanan Registrasi & CRUDS Laporan Lokal (`REQ-1`, `REQ-3`, `REQ-10`)** ( `9cb5bdc`, `afa8810`, `0ef3805` ): Membatasi pendaftaran mandiri di `RegisterScreen` khusus peran `MAHASISWA`, serta menambahkan fungsi `readReportContent` dan `renameReport` pada `LocalReportHelper` beserta fitur pencarian, pratinjau, dan ubah nama laporan di `ReportViewModel`.
- **CRUDS Presensi & Pencarian Data (`REQ-5`, `REQ-7`, `REQ-8`)** ( `f3b648a`, `b8425ef`, `9b6de1c`, `0a00aa7`, `45bc1e8` ): Menambahkan endpoint dan fungsi `deleteAttendance` pada `HadirKuApiService`, `HadirKuRepository`, dan `SessionViewModel`, menambahkan kolom pencarian sesi, tugas, dan laporan lokal beserta dialog pratinjau dan ubah nama laporan, serta menambahkan fitur hapus presensi dan perbaikan *scroll* horizontal filter status di `SessionDetailScreen`.
