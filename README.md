# Cashflow - PBO 2026 Praktikum 6 (Studi Kasus)

Aplikasi pencatat keuangan: **Spring Boot 4.1.2 + Vaadin 25 + JDBC PostgreSQL + AI (OpenAI-compatible)**,
Clean Architecture (domain -> usecase -> adapter -> framework). Java 25.

Username proyek ini: **ifs25008** (folder `ifs25008-p6-pbo2026-springboot-cashflow`,
package `org.delcom.ifs25008springbootcashflow`).

## Kebutuhan
- **JDK 25** (`java -version`), **PostgreSQL** (default `localhost:5432`, user `postgres`).
- Maven **tidak perlu dipasang**: gunakan Maven Wrapper (`mvnw` / `mvnw.cmd`) yang sudah disertakan.
- Internet pada run pertama (wrapper mengunduh Maven 3.9.11 ke `~/.m2/wrapper`, Vaadin mengunduh paket frontend).

## Menjalankan (PowerShell, dari folder proyek)
```powershell
# 1. Buat database (sekali; aman diulang). Membaca DB_* dari .env
.\setup-database.ps1
#    atau manual: jalankan isi database.sql lewat psql / pgAdmin / DBeaver

# 2. Periksa .env (lihat tabel di bawah), terutama DB_PASSWORD dan OPENAI_*

# 3. Jalankan
.\mvnw.cmd spring-boot:run
```
Buka http://localhost:8080 (sesuai `APP_PORT`), login `admin` / `admin` (dari `ROOT_USERNAME` / `ROOT_PASSWORD`).
Tabel `users` dan `transactions` dibuat otomatis saat aplikasi start (`SchemaInitializer`).

Linux/macOS: `./mvnw spring-boot:run`.

## Konfigurasi `.env`
| Kunci | Keterangan |
|---|---|
| `DB_*` | koneksi PostgreSQL. **`DB_PASSWORD` harus sama dengan password PostgreSQL Anda** |
| `ROOT_USERNAME` / `ROOT_PASSWORD` | akun ADMIN yang di-seed otomatis (default `admin` / `admin`) |
| `SESSION_SECRET` | kunci penanda tangan cookie login. Bila kosong, kunci acak dibuat tiap start (semua user ter-logout saat restart) |
| `OPENAI_ENDPOINT` / `OPENAI_KEY` / `OPENAI_MODEL` | **isi dengan kunci & model yang Anda terima**. Selama `OPENAI_KEY=key` (placeholder) atau kosong, tombol Generate AI menampilkan "Konfigurasi AI belum lengkap"; fitur lain tetap jalan |
| `APP_PORT`, `UPLOAD_DIR` | port (8080) dan folder upload (`uploads`) |

`.env` tidak ikut git; `.env.example` ikut. Setelah mengubah `.env`, restart aplikasi.

## Build JAR (wajib profil production)
```powershell
.\mvnw.cmd clean package -Pproduction
java -jar target\ifs25008-p6-pbo2026-springboot-cashflow-0.0.1-SNAPSHOT.jar
```
Jalankan dari folder yang berisi `.env`. Tanpa `-Pproduction`, `java -jar` gagal dengan `vaadin-dev-server not found`.

## Uji & coverage
```powershell
.\mvnw.cmd clean verify       # laporan: target\site\jacoco\index.html
```
Tes JDBC memakai H2 in-memory (tanpa PostgreSQL). Rule Jacoco 100% (view & auth dikecualikan) saat ini
**hanya melaporkan**; ubah `<haltOnFailure>` di `pom.xml` menjadi `true` agar build gagal bila < 100%.

## Mengganti username
Hanya perlu bila username berbeda dari `ifs25008`:
```powershell
.\ganti-username.ps1 -Username <username-baru>
```
Lalu ganti nama folder proyek menjadi `<username-baru>-p6-pbo2026-springboot-cashflow`.
(Skrip mengganti isi file dan folder package; bila username lama bukan `ifs25008`, tambahkan `-OldUsername <lama>`.)

## Peta fitur
| Fitur | Lokasi |
|---|---|
| Register / login / logout, sesi bertahan saat refresh | `LoginView`, `RegisterView`, `AuthSession` (cookie `cashflow_uid`, bertanda tangan HMAC) |
| Proteksi rute + role | `MainLayout` (login), `UsersView` & `UserTransactionsView` (ADMIN) |
| Kartu ringkasan, cari/filter/urut, grid, tambah/hapus | `FinanceView`, `SummaryCards`, `TransactionGrid` |
| Generate AI (async + ProgressBar + preview) | `FinanceView.openAiDialog`, `FinanceAiUseCase`, `OpenAiFinanceService` |
| Bukti gambar + zoom | `FileStorage`, `ImagePreviewDialog`, `/uploads/**` di `AppConfig` |
| Profil + foto | `ProfileView` |
| Format `Rp 1,000,000.00` | `FinancePresenter` |

## Checklist cepat sebelum kumpul
- [ ] `.env` terisi (`DB_PASSWORD`, `OPENAI_*`); database dibuat; aplikasi jalan di `APP_PORT`
- [ ] uji manual: register/login/logout, USER vs ADMIN, tambah/hapus, saldo, filter/urut, Generate AI, bukti + zoom, profil
- [ ] `.\mvnw.cmd clean verify` hijau
- [ ] `git add -A; git commit` agar working tree clean (`git status`), branch `main`
