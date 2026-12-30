# 🌿 Smart Lapor
**Aplikasi Mobile Pelaporan Masalah Lingkungan & Ekosistem Lokal**

**Smart Lapor** adalah aplikasi Android yang dirancang untuk memfasilitasi masyarakat dalam melaporkan kerusakan lingkungan maupun masalah fasilitas publik di sekitar mereka secara cepat dan terstruktur, serta menyediakan alur pemantauan status dan tindak lanjut yang transparan bagi admin/petugas.

### 🔗 Tautan Repositori
- **Mobile App (Android):** [0235_SmartLapor](https://github.com/BilkisShakila/0235_SmartLapor)
- **REST API (Backend):** [0235_API_SmartLapor](https://github.com/BilkisShakila/0235_API_SmartLapor)

### 🛠️ Teknologi Utama
- **Mobile:** Kotlin, Jetpack Compose (Material 3), Navigation Compose, MVVM, Retrofit2, OkHttp, DataStore Preferences, Coil
- **Backend & Database:** Node.js, Express.js, Sequelize ORM, PostgreSQL
- **Keamanan & Penyimpanan:** Autentikasi JWT (*Access & Refresh Token*), *Role-Based UI* (Masyarakat & Admin), dan *Local File Storage*

### 👤 Pengembang
- **Nama:** Bilkis Aqilatusshakila
- **NIM:** 20240140235

**Navigasi:** [SRS Revision History](#-srs-revision-history) | [Week 1](#-week-1) | [Week 2](#-week-2) | [Week 3](#-week-3) | [Week 4](#-week-4) | [Week 5](#-week-5) | [Week 6](#-week-6) | [Week 7](#-week-7)

## 📄 SRS Revision History
Riwayat revisi dokumen *Software Requirement Specification* (SRS) dan penyesuaian spesifikasi proyek **Smart Lapor**:

| Versi | Periode | Ringkasan Perubahan | Penulis |
| :---: | :---: | :--- | :--- |
| `v0.1` | Week 1 | Inisialisasi konsep aplikasi dan penyusunan SRS Bab 1.1–1.3 (*Purpose, Document Conventions, Intended Audience*). | Bilkis Aqilatusshakila |
| `v0.2` | Week 2 | Penyelesaian SRS Bab 1.4–1.6 (*Project Scope, References, Acronyms*) dan inisialisasi repositori GitHub. | Bilkis Aqilatusshakila |
| `v0.3` | Week 3 | Penyusunan SRS Bab 3–6 (*Functional, External Interfaces, Nonfunctional, Other Requirements*), ERD Chen, RAT, dan revisi *Activity Diagram*. | Bilkis Aqilatusshakila |
| `v1.0` | Week 4 | Finalisasi SRS v1.0, pemisahan diagram CRUD per operasi, revisi ERD/RAT 4 entitas, serta kelengkapan *Appendix A–C*. | Bilkis Aqilatusshakila |
| `v1.1` | Week 5 | Penyelarasan spesifikasi endpoint REST API (`0235_API_SmartLapor`), autentikasi JWT, RBAC, dan skema tabel PostgreSQL. | Bilkis Aqilatusshakila |
| `v1.2` | Week 6 | Penyesuaian kontrak respons JSON (`{ success, message, data }`) serta spesifikasi antarmuka *Eco-Modern* bebas *hardcode* untuk modul Autentikasi dan Masyarakat. | Bilkis Aqilatusshakila |
| `v1.3` | Week 7 | Penambahan spesifikasi modul Kategori (`REQ-CAT`, 5 tabel), endpoint `PATCH /api/reports/:id/status` & `GET /api/responses/:id`, penguatan keamanan RBAC & anti-IDOR, serta implementasi penuh modul Edit Laporan dan Manajemen Admin di Android. | Bilkis Aqilatusshakila |


## 📌 Week 1
### Ringkasan Eksekutif Week 1
- **Perancangan Konsep Aplikasi:** Penentuan tema Lingkungan & Sosial, pemetaan entitas data utama, dan perancangan modul CRUDS wajib.
- **Penyusunan SRS Bab 1.1 (*Purpose*):** Penulisan latar belakang, gambaran ruang lingkup sistem, dan tujuan penyusunan dokumen SRS.
- **Konvensi Dokumen (*1.2 Document Conventions*):** Penetapan aturan penomoran hierarkis, kode identifikasi kebutuhan (`REQ-FUN` dan `REQ-NF`), serta standar format penulisan istilah teknis.
- **Target Pembaca (*1.3 Intended Audience and Reading Suggestions*):** Pemetaan sasaran pembaca dokumen (Dosen Pengampu, Asisten Praktikum, dan Pengembang Aplikasi) beserta panduan urutan pembacaan.


## 📌 Week 2
### Ringkasan Eksekutif Week 2
- **Inisialisasi Repositori & Dokumentasi Proyek** (`d76d821`, `89177e9`, `b7c10ce`): Pembuatan repositori GitHub proyek **Smart Lapor** (`Initial commit`) serta pembaruan `README.md` untuk pencatatan riwayat revisi SRS dan progres mingguan.
- **Ruang Lingkup Proyek (*1.4 Project Scope*):** Penjabaran spesifikasi teknis (Kotlin, Jetpack Compose, MVVM, REST API, PostgreSQL), sistem autentikasi JWT & *Role-Based UI*, pemetaan entitas utama, modul CRUDS, dan fitur *Local File Storage*.
- **Referensi & Akronim (*1.5 References* & *1.6 Acronyms and Abbreviations*):** Pencantuman daftar acuan standar (IEEE 830, dokumentasi Android/Compose, RFC JWT) serta tabel daftar singkatan teknis.


## 📌 Week 3
### Ringkasan Eksekutif Week 3
- **Diagram Sistem Modul Utama** (`dfe6922`, `f39483e`, `cd97583`, `037170f`, `a344ea1`, `8c43358`): Penyusunan dan revisi diagram alur (*Activity Diagram* 3 *swimlane* & *Flowchart*) untuk modul Autentikasi, Manajemen Laporan Pengaduan, Manajemen Tanggapan, Manajemen Kategori Masalah, Manajemen Pengguna & Profil, serta Manajemen Informasi & Pengumuman.
- **Perancangan Basis Data ERD & RAT** (`285eb91`): Pembuatan *Entity Relationship Diagram* (Notasi Chen) dan *Relationships Between Tables* (RAT) untuk struktur basis data relasional PostgreSQL.
- **Penyelesaian SRS Bab 3–6 & Sinkronisasi Repositori** (`a5528d0`, `8f05d24`): Penyusunan kebutuhan fungsional (`3.1`–`3.6`), antarmuka eksternal, kebutuhan nonfungsional (*Performance, Safety, Security* `bcrypt`/RBAC 403), serta Bab 6 (*Other Requirements*) dan lampiran.


## 📌 Week 4
### Ringkasan Eksekutif Week 4
- **Finalisasi SRS v1.0 & Pencatatan Progres** (`f959420`, `68f2202`, `be809ed`, `b87c20e`, `a1a9b70`): Pemecahan diagram CRUD per operasi, revisi ERD/RAT menjadi 4 entitas utama, kelengkapan *Appendix A–C*, dan sinkronisasi progres mingguan.
- **Konfigurasi Proyek, Dependensi & Izin Android** (`2d52cb3`, `187b87e`, `89be11e`, `2dd0d58`, `99c625b`, `c2a0729`, `89952c8`, `8765783`): Penetapan `minSdk 26` (Android 8.0), penambahan dependensi Navigation Compose, Retrofit2, DataStore, dan Coil, penambahan izin `INTERNET` & `CAMERA` di `AndroidManifest.xml`, serta konfigurasi proyek JDK/Gradle.
- **Struktur Paket MVVM & Data Model** (`ed2e244`): Penyusunan direktori modular dan pendefinisian *data class* (`User`, `Report`, `Announcement`, dan `Auth`).
- **Manajemen Sesi JWT & Penyimpanan Lokal** (`0643acc`, `22647e1`): Implementasi `TokenManager` berbasis DataStore Preferences dan `LocalEvidenceStorage` untuk pengelolaan bukti laporan secara lokal (`REQ-REP-07`).
- **Lapisan Jaringan REST API & Repository** (`c02a7f0`, `3040543`, `224c945`): Pembuatan antarmuka `ApiService`, objek `RetrofitClient` lengkap dengan `AuthInterceptor` & *logging*, serta `SmartLaporRepository`.
- **Kerangka Navigasi & *Role-Based UI*** (`83c1a37`, `c28c234`, `b73e1fe`, `702cde7`, `5085f8e`): Pembuatan *sealed class* `Screen`, pembangunan `AppNavGraph`, integrasi ke `MainActivity`, dan perbaikan sintaks kompilasi.


## 📌 Week 5
### Ringkasan Eksekutif Week 5 (24 Desember 2026)
- **Inisialisasi Proyek Backend & Koneksi PostgreSQL** (`6974293`, `9c0e71d`, `3b14890`, `91f1270`, `2b7c8d1`, `4cfee67`): Setup awal proyek Node.js & Express.js (`0235_API_SmartLapor`), penambahan dependensi Sequelize & PostgreSQL, konfigurasi koneksi basis data (`config/database.js` & `dotenv`), setup server utama (`server.js`), serta perbaikan log sinkronisasi database.
- **Pemodelan Entitas & Relasi Basis Data** (`4776b5c`, `42de562`, `c6c688a`, `5f71510`, `9b42aee`, `6b5a176`, `aa5c442`): Pembuatan model Sequelize (`Announcement`, `Category`, `Report`, `Response`, `User`), pendefinisian relasi antar tabel, serta penyelarasan skema menjadi 4 entitas sesuai SRS v1.0.
- **Sistem Autentikasi JWT & Otorisasi RBAC** (`344ab5a`, `160a5bf`, `6d6ddd9`, `97f15b6`): Implementasi *middleware* verifikasi *Bearer Token* dan kontrol akses Admin (`authMiddleware.js`), `authController.js`, serta pendaftaran *endpoint* `/api/auth` (register, login, refresh token, logout, dan profil).
- **Registrasi Handler Route Utama** (`16168db`): Pendaftaran *route handler* modul laporan, tanggapan, pengumuman, dan pengguna pada server Express.
- **Modul CRUDS Laporan** (`5d37fc2`, `a33b6a1`): Implementasi `reportController.js` dan `reportRoutes.js` (`/api/reports`) untuk pembuatan laporan, riwayat pribadi, detail laporan, pencarian/filter, ubah, dan hapus.
- **Modul CRUDS Tanggapan Petugas** (`276cad2`, `4cfd72e`): Implementasi `responseController.js` dan `responseRoutes.js` (`/api/responses`) untuk tindak lanjut laporan dan sinkronisasi status otomatis.
- **Modul CRUDS Pengumuman** (`7a5ec25`, `f507410`): Implementasi `announcementController.js` dan `announcementRoutes.js` (`/api/announcements`) untuk publikasi informasi lingkungan oleh Admin.
- **Modul CRUDS Pengguna** (`20571dd`, `9f6971a`): Implementasi `userController.js` dan `userRoutes.js` (`/api/users`) untuk manajemen akun dan peran pengguna.
- **Dokumentasi Progres Week 5** (`5ab626c`, `062e4c4`, `dfe298b`): Pencatatan ringkasan progres backend Week 5 pada repositori utama.


## 📌 Week 6
### Ringkasan Eksekutif Week 6
- **Sistem Desain *Eco-Modern*, Resource & Komponen UI** (`18c9f1b`, `7cf8e91`, `ecbcc81`, `fca924e`, `fc7ac78`, `a74c9ff`, `382c768`): Konfigurasi `colors.xml`, `themes.xml`, `strings.xml`, palet warna *Eco-Modern* (`Color.kt` & `Theme.kt`), penambahan `material-icons-extended`, serta komponen *reusable* (`CommonComponents.kt`).
- **Autentikasi, Layar Pembuka & Navigasi Awal** (`23a964a`, `96a77d2`, `62199e1`, `0b823cc`, `1a18e84`, `472ae70`, `12116fd`, `c79a494`, `71957bf`, `b837013`): Pembuatan `AuthViewModel` dengan validasi email & password min. 8 karakter kombinasi huruf dan angka, pembangunan `SplashScreen`, `WelcomeScreen`, `LoginScreen`, `RegisterScreen`, serta integrasi navigasi *Role-Based UI* pada `AppNavGraph.kt`.
- **Redesign Antarmuka Pembuka & Autentikasi** (`4267742`, `fd40c83`, `75b1a43`, `e4860e3`, `4dedd95`, `3fdca99`, `e5d5b85`): Penambahan aset `bg_welcome`, tata letak *full-screen background* pada `WelcomeScreen`, penyempurnaan padding `SplashScreen`, serta desain ulang *floating card* dan *toggle* visibilitas kata sandi pada `LoginScreen` & `RegisterScreen`.
- **Penyelarasan Model Data, API & Manifest** (`fe66ba8`, `3890ef6`, `8120bcb`, `3e4616a`, `2b1d29d`, `82faca5`): Penambahan `usesCleartextTraffic`, penyesuaian model respons `{ success, message, data }` (`LoginData`, `RefreshTokenData`, `ApiResponse`, `AdminSummary`), pembaruan `ApiService.kt`, serta metode *auto-login*, laporan, pengumuman, profil, dan penyimpanan lokal di `SmartLaporRepository.kt`.
- **Beranda Masyarakat & Buat Laporan Baru** (`e640869`, `497b0d1`, `2630596`, `556fbe4`, `559dd9b`): Pembangunan `ReportViewModel`, `UserHomeScreen` (kartu pengumuman, pencarian, filter kategori, bilah navigasi bawah 4 tab), `CreateReportScreen` (pemilih foto galeri & bukti tanda terima lokal `.txt`), dan integrasi rute pada `AppNavGraph.kt`.
- **Modul Lengkap Masyarakat** (`f7c50fc`, `7e64c6c`, `b235439`, `9594f01`, `d942e10`, `c772f0e`, `b1103b5`, `3567afb`): Pembangunan `ReportHistoryScreen`, `ReportDetailScreen` (rincian laporan, tanggapan petugas, simpan bukti ke HP, ubah/hapus saat *pending*), `AnnouncementsScreen`, dan `ProfileScreen` lengkap dengan integrasi penuh ke `AppNavGraph.kt`.
- **Refactor Bebas *Hardcode* (`strings.xml` & `MaterialTheme`)** (`1f695c5`, `c0a5e42`, `db251a3`, `bebcd88`, `3a422aa`, `1e046da`, `ab523da`, `dd4c254`, `68a4951`, `5d9465c`, `63f1c08`, `cbd51d6`): Pemindahan seluruh teks statis dan pesan error/sukses dari layar UI, `CommonComponents`, `AuthViewModel`, `ReportViewModel`, dan `SmartLaporRepository` ke `strings.xml` serta penyeragaman warna menggunakan `MaterialTheme.colorScheme`.


## 📌 Week 7
### Ringkasan Eksekutif Week 7 (27 Desember 2026)

**A. Penguatan Keamanan, Validasi & Modul Kategori Backend (`0235_API_SmartLapor`)**
- **Keamanan & Validasi Autentikasi serta Pengguna** (`4247d13`): Pengetatan validasi input (`.trim()`, format email, validasi password, ID positif) dan proteksi anti-IDOR pada `authController.js` serta `userController.js`.
- **Validasi Laporan & Ubah Status Admin** (`e0aa07b`): Penambahan validasi input laporan dan endpoint `PATCH /api/reports/:id/status` khusus Admin yang otomatis sinkron dengan tabel tanggapan (`reportController.js`, `reportRoutes.js`).
- **Validasi & Detail Tanggapan** (`39b5fe2`): Penambahan validasi input tanggapan serta endpoint `GET /api/responses/:id` dengan pembatasan hak akses untuk Admin dan pemilik laporan terkait (`responseController.js`, `responseRoutes.js`).
- **Perbaikan Modul Pengumuman** (`bd6cf77`): Perbaikan filter pengumuman aktif (`?is_active=`) dan validasi input pada `announcementController.js`.
- **Implementasi Modul Kategori (`REQ-CAT`)** (`27eab9d`, `b9736da`): Pembuatan model `Category` dan registrasi di `models/index.js`, serta implementasi penuh CRUDS kategori (`/api/categories`), pencarian `?search=`, dan validasi nama duplikat *case-insensitive* (`categoryController.js`, `categoryRoutes.js`).
- **Registrasi Route & Error Handling Server** (`c649255`): Pendaftaran route `/api/categories`, sinkronisasi 5 tabel database, handler `404` JSON, serta global error handler pada `server.js`.

**B. Modul Edit Laporan, Manajemen Admin & Penyempurnaan UX Android (`0235_SmartLapor`)**
- **Fitur Edit Laporan Masyarakat** (`4ad17c2`, `14e241d`): Pembangunan `EditReportScreen.kt` dan integrasi rute pengeditan laporan ke `AppNavGraph.kt` berbasis *string resources*.
- **Lapisan Data, API & ViewModel Admin** (`a3e5c58`, `0004dfb`, `74c60a0`, `483cd6f`): Penambahan model (`Category`, `ResponseRequest`, `UpdateReportStatusRequest`, `AdminUserRequest`, `AnnouncementRequest`), endpoint CRUDS Admin di `ApiService.kt`, metode repository di `SmartLaporRepository.kt`, serta `AdminViewModel` & `AdminViewModelFactory`.
- **Dashboard & Layar Manajemen CRUDS Admin** (`c534040`, `435a952`, `cf77c32`, `8b171bf`, `d4763a8`, `300c109`, `2fbbd62`): Penambahan *string resources* modul Edit & Admin, pembangunan `AdminDashboardScreen`, `ManageAnnouncementScreen`, `ManageCategoryScreen`, dan `ManageUserScreen`, serta pendaftaran seluruh rute Admin di `AppNavGraph.kt`.
- **Verifikasi Status Laporan Admin & Penyempurnaan Validasi/Keyboard** (`38a0493`, `814c8a9`, `9304144`, `a46797f`, `e4ba953`, `3b33e06`, `ca2bc6a`): Integrasi `AdminViewModel` dan kartu `AdminStatusVerificationCard` pada `ReportDetailScreen.kt`, penambahan validasi catatan wajib isi & pembersihan *state* input setelah sukses, penambahan `consumeWindowInsets` & `imePadding` agar input tidak tertutup keyboard, serta penambahan validasi input, *debounce* pencarian, dan `imePadding` pada `ManageCategoryScreen.kt`.
- **Penyempurnaan Validasi & Interaksi Layar Admin** (`523c066`): Pembaruan *state*, validasi input yang lebih ketat, integrasi `DatePickerDialog` untuk tanggal pelaksanaan (minimal hari ini atau tanggal mendatang), deteksi perubahan data saat mode *edit*, penghindaran *Snackbar* ganda & pemanggilan `stringResource(...)` di luar `onClick`, serta penanganan *error* yang konsisten pada `ManageUserScreen.kt`, `ManageAnnouncementScreen.kt`, `ManageResponseScreen.kt`, dan komponen admin terkait.
- **Penyempurnaan UX Layar Masyarakat & Detail Laporan** (`87ea455`): Penambahan tombol hapus cepat pencarian (`Clear`), *counter* jumlah pengumuman, serta penyelarasan *surface* kartu dengan tema `Eco-Modern` pada `AnnouncementsScreen.kt`; penambahan batas karakter (`300`) & *counter* catatan verifikasi admin (`AdminStatusVerificationCard`) serta *fallback* pesan *error* detail pada `ReportDetailScreen.kt` beserta pembaruan layar masyarakat dan penyimpanan bukti lokal terkait.
