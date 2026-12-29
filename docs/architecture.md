# Dokumentasi Arsitektur GasCuciMotor Android App

Aplikasi **GasCuciMotor** dikembangkan menggunakan arsitektur **MVVM (Model-View-ViewModel)** dengan **Jetpack Compose** untuk antarmuka pengguna deklaratif dan **Retrofit** + **OkHttp** untuk komunikasi jaringan REST API.

## Struktur Lapisan (Layers)
1. **Data Layer**:
   - `data/local`: Penyimpanan lokal menggunakan `TokenStore` (SharedPreferences) dan `ReportFileStore`.
   - `data/remote`: Klien jaringan (`ApiClient`, `ApiService`, `AuthInterceptor`, `TokenAuthenticator`, `SafeApi`).
   - `data/repository`: Repository pattern yang menjembatani sumber data remote dan lokal (`AuthRepository`, `CustomerRepository`, `PesananRepository`, dll.).
2. **UI Layer**:
   - `ui/auth`, `ui/home`, `ui/customer`, `ui/layanan`, `ui/motor`, `ui/karyawan`, `ui/pesanan`, `ui/laporan`: Fitur layar berbasis Jetpack Compose.
   - `ui/components`: Komponen UI reusable (`AppScaffold`, `ListContent`, `FormTextField`, dll.).
   - `ui/navigation`: `AppNavGraph` dan `Routes` untuk navigasi antar layar.
   - `ui/common`: `FormViewModel` dan `ListViewModel` sebagai base view model reusable.
3. **Utility Layer**:
   - `util/Format.kt`: Fungsi bantu format mata uang Rupiah, validasi email/digit, dan label status.

## Keamanan & Sesi
- Menggunakan `AuthInterceptor` untuk menyisipkan Bearer token otomatis pada setiap HTTP request.
- Menggunakan `TokenAuthenticator` untuk melakukan refresh token secara transparan saat token akses kedaluwarsa (401).
- Event bus `SessionEvents` untuk menangani sesi kedaluwarsa total dan mengarahkan pengguna kembali ke halaman Login.
