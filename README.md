# Aplikasi Peminjaman Aset Kantor

Aplikasi web sederhana untuk mengelola peminjaman aset kantor (laptop, proyektor, kamera, dll.). Karyawan dapat melihat aset yang tersedia dan mengajukan peminjaman, sedangkan admin dapat mengelola data aset serta menyetujui, menolak, atau menandai aset sudah dikembalikan.

## Tech Stack

- **Backend:** Java 25, Spring Boot 4.2.0 (Spring Web MVC, Spring Data JPA, Spring Security + JWT via HttpOnly Cookie, Spring Cache, Validation), Maven
- **Database:** MySQL 8.0 (dengan composite index untuk query bentrok & riwayat)
- **Frontend:** React 19, Vite, Tailwind CSS, React Router, Axios

## Prasyarat

- **Cara tercepat:** cukup Docker & Docker Compose
- **Cara manual (tanpa Docker untuk app):** Java JDK 25, Maven 3.9+, Node.js 20+, dan MySQL 8

## Cara Menjalankan di Lokal

### Opsi 1: Docker Compose

Cukup jalankan dari root proyek:

```bash
docker compose up --build
```

Tunggu hingga ketiga container (`sreeya-mysql`, `sreeya-backend`, `sreeya-frontend`) aktif:
- **Frontend:** `http://localhost:5173`
- **Backend API:** `http://localhost:8080`
- **MySQL:** `localhost:3306` (`asset_lending` / `root` / `rootpassword`)

Untuk menghentikan container:

```bash
docker compose down
```

### Opsi 2: Manual di Lokal (Development)

#### 1. Jalankan Database MySQL

Dari root proyek:

```bash
docker compose up -d mysql
```

Database `asset_lending` akan berjalan di `localhost:3306` (`root` / `rootpassword`).

#### 2. Jalankan Backend (Spring Boot)

```bash
cd backend
cp .env.example .env
mvn spring-boot:run
```

> Catatan: Isi `JWT_SECRET` di `backend/.env` dengan Base64 string minimal 32 byte (contoh: `openssl rand -base64 32`). Untuk lokal HTTP gunakan `COOKIE_SECURE=false`, dan aktifkan `COOKIE_SECURE=true` saat dijalankan di balik HTTPS.

Backend berjalan di `http://localhost:8080`. Saat pertama kali dijalankan, `DataSeeder` otomatis mengisi akun demo dan 4 aset awal jika tabel masih kosong.

#### 3. Jalankan Frontend (React)

Buka terminal baru:

```bash
cd frontend
npm install
npm run dev
```

Frontend berjalan di `http://localhost:5173`.

## Akun Demo

| Role | Username | Password |
| :--- | :--- | :--- |
| Admin | `admin` | `admin123` |
| User | `user` | `user123` |
| User | `budi` | `user123` |

## Menjalankan Test Backend

```bash
cd backend
mvn test -Dtest=LoanServiceTest,AssetServiceTest
```

## Ringkasan API

| Method | Endpoint | Akses | Keterangan |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Publik | Login dan set JWT di `HttpOnly` cookie (`access_token`) |
| `POST` | `/api/auth/logout` | Publik | Hapus cookie `access_token` |
| `GET` | `/api/auth/profile` | Login | Profil user dari cookie/token aktif |
| `GET` | `/api/admin/assets` | `ADMIN` | Daftar aset (`?search=&status=&page=0&size=10`, di-cache) |
| `POST` | `/api/admin/assets` | `ADMIN` | Tambah aset baru (evict cache) |
| `PUT` | `/api/admin/assets/{id}` | `ADMIN` | Ubah data aset (evict cache) |
| `DELETE` | `/api/admin/assets/{id}` | `ADMIN` | Hapus aset (ditolak jika ada peminjaman aktif, evict cache) |
| `GET` | `/api/admin/loans` | `ADMIN` | Daftar semua pengajuan (`?search=&status=&page=0&size=10`) |
| `PATCH` | `/api/admin/loans/{id}/approve` | `ADMIN` | Setujui pengajuan (dengan catatan) |
| `PATCH` | `/api/admin/loans/{id}/reject` | `ADMIN` | Tolak pengajuan (dengan catatan) |
| `PATCH` | `/api/admin/loans/{id}/return` | `ADMIN` | Tandai aset sudah dikembalikan |
| `GET` | `/api/user/assets` | `USER` | Daftar aset tersedia (`?search=&page=0&size=10`, di-cache) |
| `POST` | `/api/user/loans` | `USER` | Ajukan peminjaman aset |
| `GET` | `/api/user/loans` | `USER` | Riwayat pengajuan sendiri (`?status=&page=0&size=10`) |

## Aturan Bisnis & Optimisasi

- **Autentikasi & Role:** JWT disimpan di `HttpOnly` cookie (`SameSite=Lax`, flag `Secure` dapat dikonfigurasi via `COOKIE_SECURE`). Endpoint `/api/admin/**` hanya untuk `ADMIN` dan `/api/user/**` hanya untuk `USER` (selain itu `403 Forbidden`).
- **Validasi Tanggal & Bentrok:** Tanggal kembali tidak boleh lebih awal dari tanggal pinjam (divalidasi di frontend dan backend). Aset yang berstatus `APPROVED` pada rentang tanggal tertentu tidak bisa diajukan atau disetujui lagi pada tanggal yang bentrok.
- **Database Index:** Composite index pada `loan_requests (asset_id, status, borrow_date, return_date)`, `(user_id, created_at)`, dan `(status, created_at)` untuk mempercepat query overlap dan riwayat.
- **Caching:** Query baca daftar aset menggunakan Spring Cache (`@Cacheable`) dan otomatis di-invalidate (`@CacheEvict`) setiap kali aset ditambah, diubah, atau dihapus.
