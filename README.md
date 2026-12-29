# GasCuciMotor

Aplikasi pemesanan, antrian, dan manajemen layanan cuci motor berbasis Android (Jetpack Compose).

- Nama: Ikhsaan Hanafi
- NIM: 20240140226
- Kelas: E

## Progress Mingguan

| Minggu | Tanggal | Progress |
|---|---|---|
| 1 | 14 Nov 2026 | SRS v0.1 Tahap 1: bab 1 (Introduction) dan bab 2 (Overall Description) |
| 2 | 22 Nov 2026 | SRS v0.2 Tahap 2: bab 3 (System Features), 9 fitur dengan 57 kebutuhan fungsional |
| 3 | 26 Nov 2026 | SRS v1.0 Final: bab 4 sampai 6 dan Appendix A sampai C, termasuk diagram analisis |
| 3 (revisi) | 28 Nov 2026 | Revisi SRS: fitur foto motor dihapus (menjadi 55 kebutuhan fungsional), ERD dan activity diagram swimlane diperbarui untuk seluruh fitur |
| 4 | 5 Des 2026 | SRS v1.1 Revisi Final: diagram analisis dipindah ke bab 2 dan 3, ERD dan kamus data dilengkapi, database dipertegas MySQL |
| 5 | 12 Des 2026 | Backend REST API (Express dan MySQL): autentikasi JWT, CRUD seluruh fitur, nomor antrian otomatis, pembayaran tunai, dan laporan harian |
| 6 | 27 Des 2026 | Fondasi Android: model data, Retrofit dengan JWT dan refresh token, repository, penyimpanan token dan file laporan |
| 7 | 29 Des 2026 | UI Android (Jetpack Compose): tema, komponen reusable, navigasi, screen dan ViewModel seluruh fitur, validasi, error handling, dan unit test |

## Detail Progress

### Minggu 1: SRS v0.1 Tahap 1 (12 - 18 November 2026)
- Menyusun cover, revision history, dan sign-off dokumen SRS.
- Bab 1 Introduction: tujuan dokumen, konvensi penulisan, target pembaca, ruang lingkup, referensi, dan daftar singkatan.
- Bab 2 Overall Description: arsitektur sistem (aplikasi Android, backend Express, database), tabel 9 fitur utama, kelas pengguna (Admin dan Customer), lingkungan operasi, batasan, dan asumsi.

### Minggu 2: SRS v0.2 Tahap 2 (19 - 25 November 2026)
- Menambah bab 3 System Features, tiap fitur berisi deskripsi dan prioritas, tabel aksi pengguna dan respons sistem, serta daftar kebutuhan fungsional (REQ).
- Fitur yang dirinci: autentikasi dan otorisasi, manajemen layanan, manajemen customer, manajemen motor, manajemen pesanan dan antrian, manajemen karyawan, pembayaran tunai, riwayat dan laporan harian, penyimpanan file lokal.
- Revision History diperbarui ke versi 0.2 dan daftar isi disesuaikan.

### Minggu 3: SRS v1.0 Final (26 November - 2 Desember 2026)
- Bab 4 External Interface Requirements: antarmuka pengguna, perangkat keras, perangkat lunak (tabel endpoint REST API), dan komunikasi.
- Bab 5 Nonfunctional Requirements: performa, keselamatan, keamanan (JWT, refresh token, bcrypt), dan atribut kualitas.
- Bab 6 Other Requirements: struktur database (6 entitas dan relasinya) dan ketentuan repository.
- Appendix A (glosarium), Appendix B (analysis models), dan Appendix C (daftar isu di luar ruang lingkup).
- Revision History diperbarui ke versi 1.0 dan daftar isi disesuaikan.
- Revisi 28 November: fitur foto motor dihapus sehingga kebutuhan fungsional menjadi 55, serta ERD dan activity diagram swimlane diperbarui untuk seluruh fitur.

### Minggu 4: SRS v1.1 Revisi Final (3 - 5 Desember 2026)
- Bab 2.8 Use Case dan Alur Utama Aplikasi: tabel alur utama, use case diagram, 16 use case beserta kebutuhan fungsional terkait, dan tabel relasi include dan extend antar use case.
- Bab 3: setiap fitur mendapat sub-bab Analysis Diagrams berisi activity diagram swimlane per operasi, ditambah sequence diagram untuk login dengan refresh token dan pembuatan pesanan dengan nomor antrian.
- Bab 2: menambah class diagram arsitektur MVVM dan diagram CRUDS per fitur dan aktor.
- Database dipertegas memakai MySQL (Room tidak digunakan) di bab 2, 4, dan 6.
- Bab 6: ERD notasi Chen dengan pesanan sebagai relasi antara User, Motor, Layanan, dan Karyawan, serta kamus data 6 tabel (User, Motor, Layanan, Karyawan, Pesanan, RefreshToken).
- Appendix disederhanakan menjadi Appendix A (glosarium) dan Appendix B (daftar isu), karena analysis models sudah masuk ke bab 2 dan 3.
- Revision History diperbarui ke versi 1.1 dan daftar isi disesuaikan. Jumlah kebutuhan fungsional tetap 55.

### Minggu 5: Backend REST API (6 - 13 Desember 2026)
- Menyusun backend memakai Express.js dan MySQL dengan struktur folder per layer (routes, controllers, middleware, config, utils).
- Skema database `schema.sql` mengikuti kamus data SRS bab 6.2: 6 tabel (user, motor, layanan, karyawan, pesanan, refresh_token) beserta data awal layanan.
- Autentikasi: registrasi customer, login, access token JWT 15 menit, refresh token 7 hari yang disimpan di database dan dicabut saat logout, password di-hash dengan bcrypt.
- Otorisasi dua role (Admin dan Customer) lewat middleware, akses di luar hak ditolak dengan HTTP 403. Akun Admin dibuat lewat script `seed-admin.js`.
- 33 endpoint sesuai tabel SRS bagian 4.3: layanan, customer, motor, karyawan, pesanan, dan laporan harian, lengkap dengan pencarian dan validasi input.
- Pesanan: nomor antrian otomatis per tanggal tanpa duplikat, posisi antrian, total harga dari harga layanan, ubah atau batal oleh customer hanya saat status menunggu, ubah status, penugasan karyawan aktif, dan penandaan lunas oleh Admin.
- Laporan harian: jumlah motor selesai, total pendapatan dari pesanan lunas, dan jumlah motor per karyawan.
- Dokumentasi endpoint di `backend/API.md` dan tes integrasi `backend/tests/api.test.js` dengan 80 pengecekan.

### Minggu 6: Fondasi Android (24 - 27 Desember 2026)
- Melengkapi `.gitignore` untuk file build, konfigurasi IDE, dan file rahasia.
- Penyimpanan lokal: `TokenStore` (token dan data sesi di SharedPreferences), `ReportFileStore` (ekspor dan baca laporan CSV), dan `SessionEvents` (notifikasi sesi kedaluwarsa).
- Model data request dan response.
- Jaringan: Retrofit dan OkHttp (`ApiClient`, `ApiService`), `AuthInterceptor`, `TokenAuthenticator` untuk refresh token, dan `safeApi` untuk penanganan error.
- Repository: autentikasi, customer, karyawan, layanan, motor, pesanan, dan laporan.

### Minggu 7: UI Android (27 - 29 Desember 2026)
- Tema Material 3, komponen UI reusable, dan navigasi Compose.
- Screen dan ViewModel: login, register, home (menu sesuai role), layanan, customer, motor, karyawan, pesanan, riwayat, dan laporan harian.
- Integrasi `AppContainer`, `GasCuciApp`, dan `MainActivity`.
- Perbaikan validasi form, pesan error jaringan, dan tampilan loading.
- Unit test untuk fungsi format dan validasi, serta catatan arsitektur.

## Status Fitur

Keterangan: sudah selesai, belum dikerjakan, atau tidak ada di sisi tersebut (-).

| Fitur | Backend | Android |
|---|---|---|
| Autentikasi (login, register, JWT, refresh token) | Selesai | Selesai |
| Manajemen layanan | Selesai | Selesai |
| Manajemen customer | Selesai | Selesai |
| Manajemen motor | Selesai | Selesai |
| Manajemen pesanan dan antrian | Selesai | Selesai |
| Manajemen karyawan | Selesai | Selesai |
| Pembayaran tunai | Selesai | Selesai |
| Riwayat dan laporan harian | Selesai | Selesai |
| Penyimpanan file lokal (ekspor dan baca file laporan CSV) | - | Selesai |

## Dokumen

- [SRS v0.1 Tahap 1](docs/SRS_GasCuciMotor_v0.1_Tahap1.docx)
- [SRS v0.2 Tahap 2](docs/SRS_GasCuciMotor_v0.2_Tahap2.docx)
- [SRS v1.0 Final](docs/SRS_GasCuciMotor_v1.0_Final.docx)
- [SRS v1.1 Revisi Final](docs/SRS_GasCuciMotor_v1_1.docx)
- [Dokumentasi API backend](backend/API.md)
