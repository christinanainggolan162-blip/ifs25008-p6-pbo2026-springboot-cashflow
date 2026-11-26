# Cashflow - PBO 2026 Praktikum 6 (Studi Kasus)

Aplikasi pencatat keuangan: **Spring Boot 4.1.2 + Vaadin 25 + JDBC PostgreSQL + AI (OpenAI-compatible)**,
Clean Architecture (domain -> usecase -> adapter -> framework). Java 25.

## 1. Ganti username (WAJIB sebelum dikumpulkan)
Modul meminta nama proyek `{username}-p6-pbo2026-springboot-cashflow` dan package `org.delcom.{username}springbootcashflow`.
Proyek ini memakai placeholder `ifs18000`. Ganti dengan username Anda:

```powershell
.\ganti-username.ps1 -Username ifs18xxx
```
lalu ganti nama folder proyek. (Alternatif: IntelliJ -> Refactor -> Rename package & Replace in Files `ifs18000`.)

## 2. Siapkan database (sekali saja)
```sql
CREATE DATABASE pbo2026_cashflow;     -- ada juga di database.sql
```
Tabel `users` dan `transactions` dibuat otomatis saat aplikasi start (SchemaInitializer).

## 3. Konfigurasi `.env` (sudah ada, sesuaikan)
| Kunci | Keterangan |
|---|---|
| `DB_*` | koneksi PostgreSQL (default `localhost:5432`, user/password `postgres`) |
| `ROOT_USERNAME` / `ROOT_PASSWORD` | akun ADMIN yang di-seed otomatis (default `admin` / `admin`) |
| `OPENAI_ENDPOINT` / `OPENAI_KEY` / `OPENAI_MODEL` | **isi dengan kunci & model yang Anda terima**; tanpa ini tombol Generate AI menampilkan pesan konfigurasi belum lengkap |
| `APP_PORT`, `UPLOAD_DIR` | port (8080) dan folder upload (`uploads`) |

`.env` tidak ikut git; `.env.example` ikut.

## 4. Menjalankan
Butuh JDK 25, Maven (atau IntelliJ), dan internet pada run pertama (Vaadin mengunduh paket frontend).
```powershell
mvn spring-boot:run            # atau .\mvnw.cmd spring-boot:run bila wrapper sudah dibuat
```
Maven Wrapper belum disertakan. Buat sekali dengan `mvn wrapper:wrapper`, atau jalankan dari IntelliJ (Maven > Plugins > spring-boot > spring-boot:run).
Buka http://localhost:8080 , login `admin` / `admin`.

Build JAR (wajib profil production):
```powershell
mvn clean package -Pproduction
java -jar target\<username>-p6-pbo2026-springboot-cashflow-0.0.1-SNAPSHOT.jar
```

## 5. Uji & coverage
```powershell
mvn clean verify       # laporan: target\site\jacoco\index.html
```
Tes JDBC memakai H2 in-memory. Rule Jacoco 100% (view & auth dikecualikan) saat ini **hanya melaporkan**;
ubah `<haltOnFailure>` di pom.xml menjadi `true` bila ingin build gagal saat < 100%.

## 6. Peta fitur
| Fitur | Lokasi |
|---|---|
| Register / login / logout, sesi bertahan saat refresh | `LoginView`, `RegisterView`, `AuthSession` (cookie `cashflow_uid`, bertanda tangan HMAC) |
| Proteksi rute + role | `MainLayout` (login), `UsersView` & `UserTransactionsView` (ADMIN) |
| Kartu ringkasan, cari/filter/urut, grid, tambah/hapus | `FinanceView`, `SummaryCards`, `TransactionGrid` |
| Generate AI (async + ProgressBar + preview) | `FinanceView.openAiDialog`, `FinanceAiUseCase`, `OpenAiFinanceService` |
| Bukti gambar + zoom | `FileStorage`, `ImagePreviewDialog`, `/uploads/**` di `AppConfig` |
| Profil + foto | `ProfileView` |
| Format `Rp 1,000,000.00` | `FinancePresenter` |

## 7. Checklist cepat sebelum kumpul
- [ ] username diganti, folder & package sesuai, `git init -b main`, working tree clean
- [ ] `.env` terisi OPENAI_*; database dibuat; aplikasi jalan di `APP_PORT`
- [ ] uji manual: register/login/logout, USER vs ADMIN, tambah/hapus, saldo, filter/urut, Generate AI, bukti + zoom, profil
- [ ] `mvn clean verify` hijau
