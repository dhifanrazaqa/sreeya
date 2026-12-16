# Rencana Implementasi: Aplikasi Peminjaman Aset Kantor

Aplikasi web manajemen peminjaman aset kantor dengan arsitektur **Spring Boot (REST API) + MySQL + React** sesuai spesifikasi studi kasus.

---

## 1. Struktur Repository

Seluruh proyek disusun dalam satu repository di `/Users/dhifanrazaqa/Documents/sreeya`:

```text
sreeya/
├── .gitignore                # Ignore .env, backend/target, frontend/node_modules, dll.
├── docker-compose.yml        # MySQL 8.0 siap pakai untuk lokal & memudahkan reviewer
├── PLAN.md                   # Dokumen rencana implementasi & spesifikasi teknis
├── README.md                 # Panduan setup, cara run, akun demo, & dokumentasi API
├── backend/                  # Spring Boot 4.2.0 (Java 25 LTS, Maven 3.10.3)
│   ├── .env                  # Secret lokal (di-gitignore)
│   ├── .env.example          # Template environment variable
│   ├── pom.xml
│   └── src/main/java/com/sreeya/assetlending/
│       ├── AssetlendingApplication.java
│       ├── config/           # PasswordConfig, CORS, DataSeeder (akun & aset awal)
│       ├── security/         # SecurityFilterChain, JwtService, JwtAuthFilter
│       ├── entity/           # User, Asset, LoanRequest (+ enum Role, AssetStatus, LoanStatus)
│       ├── repository/       # UserRepository, AssetRepository, LoanRequestRepository
│       ├── dto/              # Java record untuk Request & Response JSON
│       ├── service/          # AuthService, AssetService, LoanService
│       ├── controller/       # AuthController, AdminAssetController, AdminLoanController, UserAssetController, UserLoanController
│       └── exception/        # GlobalExceptionHandler (@RestControllerAdvice) & custom exceptions
└── frontend/                 # React + Vite + Tailwind CSS (Node.js v24.14.1)
    └── src/
        ├── api/              # Axios instance + interceptor JWT & 401 handling
        ├── context/          # AuthContext (login, logout, state user & role)
        ├── components/       # ProtectedRoute, Modal, AssetFormModal, LoanRequestModal, ReviewLoanModal
        └── pages/
            ├── LoginPage.jsx
            ├── AdminPage.jsx # 1 halaman: Tabel Aset (CRUD pop-up) + Tabel Pengajuan
            └── UserPage.jsx  # 1 halaman: Daftar Aset Tersedia (Ajukan pop-up) + Riwayat Pengajuan
```

---

## 2. Stack & Environment

Environment yang digunakan pada proyek ini:
- **Java:** Oracle JDK `25.0.4.1` LTS
- **Spring Boot:** `4.2.0` (`spring-boot-starter-webmvc`, `data-jpa`, `security`, `validation`) — tanpa Lombok (menggunakan Java `record` untuk DTO)
- **Build Tool:** Apache Maven `3.10.3`
- **Database:** MySQL `8.0` via Docker Compose (`docker-compose.yml`)
- **Frontend Runtime:** Node.js `v24.14.1` (React + Vite + Tailwind CSS)
- **Konfigurasi Env:** `backend/.env` (di-gitignore, di-import via `spring.config.import=optional:file:.env[.properties]`), dengan `JWT_SECRET` format Base64 256-bit (`openssl rand -base64 32`) dan template di `backend/.env.example`.

---

## 3. Desain Database (MySQL)

Tiga tabel utama yang otomatis dibuat/disinkronkan lewat Spring Data JPA (`Hibernate`):

1. **`users`**
   - `id` (PK, BIGINT)
   - `username` (VARCHAR, unique, not null)
   - `password` (VARCHAR, BCrypt hash, not null)
   - `full_name` (VARCHAR, not null)
   - `role` (ENUM: `ADMIN`, `USER`)

2. **`assets`**
   - `id` (PK, BIGINT)
   - `name` (VARCHAR, not null) — contoh: *MacBook Pro 14"*
   - `asset_code` (VARCHAR, unique, not null) — contoh: *LPT-001*
   - `category` (VARCHAR, not null) — contoh: *Laptop*, *Proyektor*, *Kamera*
   - `status` (ENUM: `AVAILABLE`, `UNAVAILABLE`)

3. **`loan_requests`**
   - `id` (PK, BIGINT)
   - `user_id` (FK → `users.id`)
   - `asset_id` (FK → `assets.id`)
   - `borrow_date` (`DATE` / `LocalDate`, not null)
   - `return_date` (`DATE` / `LocalDate`, not null)
   - `purpose` (TEXT/VARCHAR, not null)
   - `status` (ENUM: `PENDING`, `APPROVED`, `REJECTED`, `RETURNED`)
   - `admin_note` (TEXT/VARCHAR, nullable)
   - `created_at` (TIMESTAMP)

**Data Seeder Otomatis (`CommandLineRunner`):**
Saat backend pertama kali jalan dan tabel masih kosong, sistem otomatis mengisi:
- Akun Admin: `admin` / `admin123`
- Akun User: `user` / `user123` dan `budi` / `user123`
- 4–5 contoh aset awal (Laptop, Proyektor, Kamera) agar aplikasi langsung bisa dites.

---

## 4. Desain REST API & Autentikasi

Autentikasi memakai **JWT (Bearer Token)** dengan pembatasan role ketat di `SecurityFilterChain`:

| Endpoint | Method | Role | Deskripsi |
| :--- | :--- | :--- | :--- |
| `/api/auth/login` | `POST` | Publik | Login username & password → return JWT + user info (`username`, `fullName`, `role`) |
| `/api/auth/profile` | `GET` | Login | Cek profil & validitas token saat refresh halaman |
| `/api/admin/assets` | `GET` | `ADMIN` | List semua aset |
| `/api/admin/assets` | `POST` | `ADMIN` | Tambah aset baru |
| `/api/admin/assets/{id}` | `PUT` | `ADMIN` | Ubah data aset |
| `/api/admin/assets/{id}` | `DELETE` | `ADMIN` | Hapus aset (ditolak jika masih ada peminjaman `APPROVED`/`PENDING`) |
| `/api/admin/loans` | `GET` | `ADMIN` | List semua pengajuan peminjaman dari seluruh karyawan |
| `/api/admin/loans/{id}/approve` | `PATCH` | `ADMIN` | Setujui pengajuan (wajib/opsional catatan admin) |
| `/api/admin/loans/{id}/reject` | `PATCH` | `ADMIN` | Tolak pengajuan (dengan catatan admin) |
| `/api/admin/loans/{id}/return` | `PATCH` | `ADMIN` | Tandai aset yang berstatus `APPROVED` menjadi `RETURNED` |
| `/api/user/assets` | `GET` | `USER` | List aset yang tersedia (`AVAILABLE`) |
| `/api/user/loans` | `POST` | `USER` | Ajukan peminjaman baru |
| `/api/user/loans` | `GET` | `USER` | Riwayat & status pengajuan milik user yang sedang login |

> User yang mencoba memanggil `/api/admin/**` (baik dari UI maupun langsung via Postman/curl) otomatis ditolak dengan **`403 Forbidden`**.

---

## 5. Aturan Bisnis & Validasi (Frontend & Backend)

1. **Validasi Tanggal:**
   - `returnDate` tidak boleh lebih awal dari `borrowDate` (`returnDate.isBefore(borrowDate)` → `400 Bad Request`).
   - Di frontend, input `min` pada tanggal kembali mengikuti tanggal pinjam + validasi pesan error sebelum submit.
2. **Pencegahan Tanggal Bentrok (Overlap):**
   - Dua rentang `[borrowDate, returnDate]` bentrok jika:
     `existing.borrowDate <= req.returnDate && existing.returnDate >= req.borrowDate`.
   - Saat **User mengajukan**, backend memeriksa apakah aset tersebut memiliki peminjaman berstatus **`APPROVED`** yang bentrok pada rentang tanggal tersebut.
   - Saat **Admin menyetujui (`approve`)**, backend **memeriksa ulang** bentrok tanggal terhadap peminjaman `APPROVED` lain, supaya jika ada 2 pengajuan `PENDING` di tanggal yang sama, hanya satu yang bisa disetujui.
3. **Validasi Input & Error Format Konsisten:**
   - Backend memakai `@Valid` (`@NotBlank`, `@NotNull`, `@Size`) + `@RestControllerAdvice` yang mengembalikan JSON terstruktur `{ "message": "...", "errors": { "field": "pesan" } }`.
   - Frontend memvalidasi field kosong/format sebelum kirim dan menampilkan pesan error dari backend dengan jelas.

---

## 6. Rancangan Tampilan Frontend (React)

Desain bersih, responsif, dan ringkas sesuai ketentuan (**1 halaman per role + 1 halaman login**):

1. **Halaman Login (`/login`)**
   - Form username & password dengan validasi.
   - Setelah login sukses, otomatis diarahkan ke `/admin` (untuk Admin) atau `/user` (untuk User).
2. **Halaman Admin (`/admin`)**
   - Header dengan nama user & tombol **Logout**.
   - **Bagian 1 — Manajemen Aset:** Tabel aset (Kode Aset, Nama, Kategori, Status, Aksi) + tombol **Tambah Aset**, **Ubah**, dan **Hapus** via form pop-up modal.
   - **Bagian 2 — Daftar Pengajuan Peminjaman:** Tabel semua pengajuan (Peminjam, Aset, Tanggal Pinjam–Kembali, Keperluan, Status, Catatan Admin, Aksi) dengan tombol **Setujui / Tolak** (membuka pop-up input catatan) dan tombol **Tandai Dikembalikan** (muncul saat status `Disetujui`).
3. **Halaman User (`/user`)**
   - Header dengan nama user & tombol **Logout**.
   - **Bagian 1 — Aset Tersedia:** Daftar/kartu/tabel aset yang berstatus tersedia dengan tombol **Ajukan** yang membuka pop-up modal (Tanggal Pinjam, Tanggal Kembali, Keperluan).
   - **Bagian 2 — Riwayat Pengajuan Saya:** Tabel riwayat peminjaman milik sendiri lengkap dengan badge status (**Menunggu**, **Disetujui**, **Ditolak**, **Dikembalikan**) dan catatan dari admin.

---

## 7. Rencana Verifikasi

1. **Automated Test Backend (`mvn test`):**
   - Test aturan bisnis: tanggal kembali < tanggal pinjam ditolak, tanggal bentrok ditolak, tanggal tidak bentrok diterima, dan approve dua pengajuan bentrok ditolak.
   - Test keamanan: User biasa mengakses `/api/admin/**` mendapat `403 Forbidden`.
2. **End-to-End Test Lokal (Browser):**
   - Login Admin → Tambah/Ubah/Hapus aset → Logout.
   - Login User → Ajukan peminjaman → Coba ajukan tanggal terbalik & tanggal bentrok → Cek pesan validasi.
   - Login Admin → Setujui pengajuan dengan catatan → Tandai dikembalikan → Cek riwayat di sisi User.
