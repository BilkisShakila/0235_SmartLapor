# 🌿 Smart Lapor
**Aplikasi Mobile Pelaporan Masalah Lingkungan & Ekosistem Lokal**

**Smart Lapor** adalah aplikasi Android yang dirancang untuk memfasilitasi masyarakat dalam melaporkan kerusakan lingkungan maupun masalah fasilitas publik di sekitar mereka secara cepat dan terstruktur, serta menyediakan alur pemantauan status dan tindak lanjut yang transparan bagi admin/petugas.

### 🔗 Tautan Repositori
* **Mobile App (Android):** [0235_SmartLapor](https://github.com/BilkisShakila/0235_SmartLapor)
* **REST API (Backend):** [0235_API_SmartLapor](https://github.com/BilkisShakila/0235_API_SmartLapor)

### 🛠️ Teknologi Utama
* **Mobile:** Kotlin, Jetpack Compose (Material 3), Navigation Compose, MVVM, Retrofit2, OkHttp, DataStore Preferences, Coil
* **Backend & Database:** Node.js, Express.js, Sequelize ORM, PostgreSQL
* **Keamanan & Penyimpanan:** Autentikasi JWT (*Access & Refresh Token*), *Role-Based UI* (Masyarakat & Admin), dan *Local File Storage*
### 👤 Pengembang
* **Nama:** Bilkis Aqilatusshakila
* **NIM:** 20240140235

**Navigasi:** [SRS Revision History](#-srs-revision-history) | [Week 1](#-week-1) | [Week 2](#-week-2) | [Week 3](#-week-3) | [Week 4](#-week-4)


## 📄 SRS Revision History

Riwayat revisi dokumen *Software Requirement Specification* (SRS) proyek **Smart Lapor**:

| Date | Version | Description | Author(s) |
| :--- | :--- | :--- | :--- |
| 13/11/2026 | 0.1 | Draft Version inisialisasi dokumen SRS, penentuan konsep, serta penyusunan Bab 1.1 (*Purpose*) | Bilkis Aqilatusshakila |
| 20/11/2026 | 0.2 | Penyelesaian Bab 1 (*Introduction*): penambahan 1.2 *Document Conventions*, 1.3 *Intended Audience and Reading Suggestions*, 1.4 *Project Scope*, 1.5 *References*, dan 1.6 *Acronyms and Abbreviations* | Bilkis Aqilatusshakila |
| 24/11/2026 | 0.3 | Penyelesaian SRS Bab 3 (*Functional Requirements*), Bab 4 (*External Interfaces*), dan Bab 5 (*Nonfunctional Requirements*); perancangan ERD Notasi Chen; serta revisi *Activity Diagram* | Bilkis Aqilatusshakila |
| 25/11/2026 | 0.4 | Penyelesaian SRS Bab 6 (*Other Requirements* / Lampiran) | Bilkis Aqilatusshakila |
| 01/12/2026 | 1.0 | Finalisasi dokumen SRS: pemecahan *Activity Diagram* & *Flowchart* per operasi CRUD, penyesuaian struktur ERD & RAT menjadi 4 tabel (entitas `announcement` independen & `category` sebagai atribut `report`), serta kelengkapan Appendix A–C | Bilkis Aqilatusshakila |

---

## 📌 Week 1

### Ringkasan Eksekutif Week 1
Pada Week 1, pengerjaan proyek **Smart Lapor** berfokus pada perancangan konsep awal dan inisialisasi dokumentasi SRS:
1. **Perancangan Konsep Aplikasi:** Penentuan tema Lingkungan & Sosial, pemetaan entitas data utama, dan perancangan modul CRUDS wajib.
2. **Penyusunan SRS Bab 1.1 (*Purpose*):** Penulisan latar belakang, gambaran ruang lingkup sistem, dan tujuan penyusunan dokumen SRS.
3. **Konvensi Dokumen (*1.2 Document Conventions*):** Penetapan aturan penomoran hierarkis, kode identifikasi kebutuhan (`REQ-FUN` dan `REQ-NF`), serta standar format penulisan istilah teknis.
4. **Target Pembaca (*1.3 Intended Audience and Reading Suggestions*):** Pemetaan sasaran pembaca dokumen (Dosen Pengampu, Asisten Praktikum, dan Pengembang Aplikasi) beserta panduan urutan pembacaan.

---

## 📌 Week 2

### Ringkasan Eksekutif Week 2
Pada Week 2, pengerjaan proyek **Smart Lapor** berfokus pada penyelesaian dokumen SRS Bab 1 (*Introduction*) serta penyelarasan ruang lingkup fitur dengan persyaratan proyek akhir:
1. **Ruang Lingkup Proyek (*1.4 Project Scope*):** Penjabaran spesifikasi teknis (Kotlin, Jetpack Compose, MVVM, REST API, PostgreSQL), sistem autentikasi JWT & *Role-Based UI*, pemetaan entitas utama, modul CRUDS, dan fitur *Local File Storage*.
2. **Referensi & Akronim (*1.5 References* & *1.6 Acronyms and Abbreviations*):** Pencantuman daftar acuan standar (IEEE 830, dokumentasi Android/Compose, RFC JWT) serta tabel daftar singkatan teknis.
3. **Dokumentasi Repositori:** Pembaruan `README.md` untuk pencatatan riwayat revisi SRS dan progres mingguan.
4. **Inisialisasi Proyek & Repositori:** Pembuatan repositori GitHub proyek **Smart Lapor** (`Initial commit`).

### 📜 Daftar Riwayat Commit (Week 2)

| No | Hash Commit | Pesan Commit |
| :--- | :--- | :--- |
| 1 | `d76d821` | `Initial commit` |

---

## 📌 Week 3

### Ringkasan Eksekutif Week 3
Pada Week 3, pengerjaan proyek **Smart Lapor** berfokus pada penyelesaian dokumen SRS Bab 3, Bab 4, dan Bab 5 serta penyempurnaan perancangan diagram sistem sesuai arahan asisten praktikum:
1. **Penyusunan SRS Bab 3 (*Functional Requirements*):** Penjabaran lengkap kebutuhan fungsional seluruh fitur peran Masyarakat dan Admin (`3.1` – `3.6`) beserta alur logika sistem.
2. **Penyusunan SRS Bab 4 (*External Interfaces*):** Pendefinisian antarmuka perangkat keras, perangkat lunak, dan antarmuka komunikasi (REST API, JSON, JWT, HTTPS/TLS).
3. **Penyusunan SRS Bab 5 (*Nonfunctional Requirements*):** Penyelesaian kebutuhan *Performance*, *Safety*, *Security* (kebijakan password `bcrypt`, proteksi SQL Injection, kerahasiaan `.env`, RBAC 403), serta *Software Quality Attributes*.
4. **Perancangan ERD (Notasi Chen) & RAT:** Pembuatan *Entity Relationship Diagram* dan *Relationships Between Tables* untuk basis data relasional PostgreSQL.
5. **Revisi *Activity Diagram*:** Penyesuaian *Activity Diagram* (Registrasi, Login & *Role-Based UI*, Verifikasi & Ubah Status Laporan) dengan pola interaksi timbal balik antar *swimlane* (3 kolom, 3 warna).
6. **Penyusunan SRS Bab 6 (*Other Requirements*):** Penyelesaian bagian akhir dokumen SRS beserta kelengkapan lampiran dokumentasi.

### 📜 Daftar Riwayat Commit (Week 3)

| No | Hash Commit | Pesan Commit |
| :--- | :--- | :--- |
| 1 | `<isi-hash-1>` | `docs: update SRS Bab 3-5, ERD, dan revisi Activity Diagram` |
| 2 | `<isi-hash-2>` | `docs: tambah SRS Bab 6` |

---

## 📌 Week 4

### Ringkasan Eksekutif Week 4
Pada Week 4, pengerjaan proyek **Smart Lapor** terbagi menjadi finalisasi dokumen SRS (v1.0) dan implementasi fondasi awal aplikasi Android (`0235_SmartLapor`):

**A. Finalisasi Dokumen SRS (v1.0)**
1. **Pemecahan Diagram CRUD Secara Terpisah:** Memisahkan seluruh *Activity Diagram* (3 *swimlane* pola tek-tok) dan *Flowchart* pada modul kelola data (Tanggapan, Pengguna, dan Pengumuman) menjadi diagram terpisah per operasi (*Create*, *Read & Search*, *Update*, dan *Delete*).
2. **Revisi Struktur Basis Data (ERD & RAT 4 Entitas):** Menyesuaikan skema ERD Notasi Chen dan RAT menjadi 4 entitas utama (`user`, `report`, `response`, dan `announcement`) sesuai arahan dosen, di mana atribut `category` dimasukkan langsung ke dalam entitas `report` dan entitas `announcement` berdiri secara independen tanpa relasi *Foreign Key*.
3. **Penyempurnaan Alur Interaksi Pengguna:** Memperbaiki alur *Lihat Tanggapan Petugas* (Masyarakat) agar setiap aksi pengguna direspons terlebih dahulu oleh antarmuka aplikasi sebelum melanjutkan ke pemilihan laporan.
4. **Finalisasi Bab 6 & Lampiran (*Appendix A–C*):** Melengkapi aturan bisnis (*Business Rules*), menambahkan istilah teknis pada *Appendix A: Glossary*, menyusun daftar pemetaan model pada *Appendix B: Analysis Models*, serta mendokumentasikan daftar kendala dan rencana pengembangan pada *Appendix C: Issues List*.

**B. Implementasi Dasar Aplikasi Android (`0235_SmartLapor`)**
1. **Konfigurasi Proyek & Dependensi (`build.gradle.kts` & `AndroidManifest.xml`):**
   * Menetapkan target minimum Android 8.0 (API Level 26) sesuai spesifikasi SRS Bab 4.3 dan Bab 5.4.
   * Menambahkan pustaka Navigation Compose, Lifecycle ViewModel Compose, Retrofit2 & OkHttp Logging Interceptor, DataStore Preferences, serta Coil.
   * Mengonfigurasi izin akses `INTERNET`, `CAMERA`, dan `usesCleartextTraffic` untuk komunikasi ke server lokal (`10.0.2.2:3000`).
2. **Penyusunan Struktur Paket MVVM & Data Model (`data/model/Models.kt`):**
   * Membangun struktur direktori modular (`data/model`, `data/local`, `data/remote`, `data/repository`, `ui/navigation`, `ui/screens`).
   * Mendefinisikan *data class* (`User`, `Report`, `ReportResponse`, `Announcement`, dan `AuthResponse`) yang selaras dengan skema 4 entitas pada ERD dan RAT.
3. **Manajemen Sesi JWT & Penyimpanan Berkas Lokal (`data/local`):**
   * Membuat `TokenManager.kt` berbasis DataStore Preferences untuk menyimpan *Access Token*, *Refresh Token*, dan *Role* pengguna secara aman.
   * Membuat `LocalEvidenceStorage.kt` untuk memenuhi kebutuhan penyimpanan dan pembacaan ulang berkas foto maupun ringkasan bukti laporan secara lokal (`REQ-REP-07`).
4. **Lapisan Jaringan REST API & Repository (`data/remote` & `data/repository`):**
   * Menyiapkan `ApiService.kt` dan `RetrofitClient.kt` lengkap dengan `AuthInterceptor` untuk menyisipkan *header* `Authorization: Bearer <token>` secara otomatis.
   * Membuat `SmartLaporRepository.kt` sebagai satu pintu akses data bagi ViewModel.
5. **Kerangka Navigasi & *Role-Based UI* (`ui/navigation` & `MainActivity.kt`):**
   * Menyusun `Screen.kt` dan `AppNavGraph.kt` untuk memisahkan alur halaman autentikasi, Beranda Masyarakat, dan Dashboard Admin (Petugas) sesuai kebutuhan `REQ-AUTH-05`.

### 📜 Daftar Riwayat Commit (Week 4)

| No | Hash Commit | Pesan Commit |
| :--- | :--- | :--- |
| 1 | `<isi-hash-1>` | `docs: finalisasi SRS v1.0, pemisahan diagram CRUD, dan revisi ERD/RAT 4 entitas` |
| 2 | `<isi-hash-2>` | `chore: konfigurasi dependencies dan permissions pada build.gradle.kts dan AndroidManifest` |
| 3 | `<isi-hash-3>` | `feat: tambah struktur paket MVVM dan data model 4 entitas` |
| 4 | `<isi-hash-4>` | `feat: implementasi TokenManager DataStore dan LocalEvidenceStorage` |
| 5 | `<isi-hash-5>` | `feat: setup lapisan jaringan Retrofit, AuthInterceptor, dan SmartLaporRepository` |
| 6 | `<isi-hash-6>` | `feat: bangun kerangka navigasi dan Role-Based UI pada AppNavGraph` |
