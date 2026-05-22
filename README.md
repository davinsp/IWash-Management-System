# 👕 iWash LoundryApp
A Personal Project for assist Loundry store
<div align="center">

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Java Swing](https://img.shields.io/badge/Java%20Swing-Desktop-blue?style=for-the-badge&logo=java&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)
![NetBeans](https://img.shields.io/badge/NetBeans-1B6AC6?style=for-the-badge&logo=apache-netbeans-ide&logoColor=white)
![iText](https://img.shields.io/badge/iTextPDF-5.5-orange?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-Completed-brightgreen?style=for-the-badge)

**Aplikasi manajemen laundry desktop berbasis Java Swing untuk mengelola order, pelanggan, karyawan, layanan, pembayaran, dan keuangan secara terintegrasi.**

</div>

---

## 📋 Daftar Isi

- [Tentang Proyek](#-tentang-proyek)
- [Fitur Utama](#-fitur-utama)
- [Teknologi yang Digunakan](#️-teknologi-yang-digunakan)
- [Struktur Database (ERD)](#-struktur-database-erd)
- [Struktur Proyek](#-struktur-proyek)
- [Prasyarat](#-prasyarat)
- [Instalasi & Konfigurasi](#-instalasi--konfigurasi)
- [Cara Penggunaan](#-cara-penggunaan)
- [Screenshot](#-screenshot)
- [Lisensi](#-lisensi)
- [Kontak](#-kontak)

---

## 📖 Tentang Proyek

**iWash LoundryApp** adalah aplikasi manajemen laundry berbasis desktop yang dibangun dengan **Java Swing** dan **Maven**. Aplikasi ini dirancang untuk membantu operasional usaha laundry sehari-hari mulai dari penerimaan order, pelacakan status, manajemen karyawan, pencatatan pengeluaran, hingga pembuatan struk pembayaran dalam format PDF.

Proyek ini dikembangkan sebagai bagian dari pembelajaran pengembangan aplikasi desktop Java dengan integrasi database MySQL dan ekspor dokumen PDF menggunakan iText.

---

## ✨ Fitur Utama

### 🏠 Dashboard
- Ringkasan total order bulan ini
- Statistik order berstatus *Antrian*, *Proses*, *Kemas*, dan *Selesai*
- Pendapatan hari ini (khusus pembayaran lunas)
- Tabel order terbaru
- Layanan paling populer & pelanggan paling sering order

### 🧺 List Order
- Input order baru dengan pilihan pelanggan, layanan, dan berat (kg)
- Kalkulasi harga otomatis
- Update status order: **Antrian → Proses → Kemas → Selesai**
- Pencarian dan filter order

### 👥 Pelanggan
- Tambah, edit, hapus data pelanggan
- Pencarian pelanggan berdasarkan nama / nomor telepon

### 🛎️ Layanan
- Manajemen jenis layanan (nama, harga per kg)
- Tambah, edit, hapus layanan

### 👨‍💼 Karyawan
- Manajemen data karyawan (nama, jabatan, kontak)
- Tambah, edit, hapus karyawan

### 💳 Pembayaran
- Daftar order yang belum lunas
- Proses pembayaran dengan pilihan metode (Tunai / Transfer)
- **Cetak struk PDF** ukuran 80mm otomatis tersimpan ke folder lokal (menggunakan iTextPDF)

### 💰 Keuangan
- Rekap pemasukan dari order (filter tanggal)
- Pencatatan dan manajemen pengeluaran operasional
- Tambah, edit, hapus data pengeluaran

---

## 🛠️ Teknologi yang Digunakan

| Teknologi               | Versi        | Keterangan                         |
|-------------------------|--------------|------------------------------------|
| Java                    | JDK 25       | Bahasa pemrograman utama           |
| Java Swing              | Built-in JDK | Framework UI Desktop               |
| MySQL                   | 5.7+ / 8.0   | Database Management System         |
| MySQL Connector/J       | 8.0.33       | Driver JDBC untuk MySQL            |
| Apache Maven            | 3.x          | Build tool & dependency management |
| iTextPDF                | 5.5.13.3     | Generasi struk pembayaran PDF      |
| NetBeans AbsoluteLayout | RELEASE290   | Layout manager untuk form GUI      |
| Apache NetBeans IDE     | 29           | IDE yang digunakan                 |

---

## 🗃️ Struktur Database (ERD)

```
┌──────────────────┐        ┌──────────────────────────-┐
│    pelanggan     │        │          orders           │
├──────────────────┤        ├──────────────────────────-┤
│ PK id_pelanggan  │───┐    │ PK id_order               │
│    nama          │   └───►│ FK id_pelanggan (nama)    │
│    no_telp       │        │    layanan (jenis)        │
│    alamat        │        │    berat_kg               │
└──────────────────┘        │    total                  │
                            │    status                 │◄──┐
┌──────────────────┐        │    status_bayar           │   │
│    layanan       │        │    metode_bayar           │   │
├──────────────────┤        │    order_date             │   │
│ PK id_layanan    │───────►│                           │   │
│    nama_layanan  │        └──────────────────────────-┘   │
│    harga_per_kg  │                                        │
└──────────────────┘        ┌──────────────────────────┐    │
                            │       pengeluaran        │    │
┌──────────────────┐        ├──────────────────────────┤    │
│    karyawan      │        │ PK id_cost               │    │
├──────────────────┤        │    nama_barang           │    │
│ PK id_karyawan   │        │    tipe_barang           │    │
│    nama          │        │    harga                 │    │
│    jabatan       │        │    jumlah                │    │
│    no_telp       │        │    total                 │    │
│    ...           │        │    tanggal               │    │
└──────────────────┘        └──────────────────────────┘    │
         │                                                  │
         └──────────────── (mengelola) ────────────────────-┘
```

> 💡 *ERD di atas merupakan gambaran umum berdasarkan query SQL di source code. Sesuaikan dengan skema aktual database kamu.*

---

## 📁 Struktur Proyek

```
LoundryApp/
├── src/
│   └── main/
│       ├── java/
│       │   ├── com/mycompany/loundryapp/
│       │   │   └── LoundryApp.java          # Entry point aplikasi
│       │   ├── Koneksi/
│       │   │   └── Koneksi.java             # Konfigurasi koneksi MySQL
│       │   └── Tampilan/
│       │       ├── Login.java / .form       # Halaman login
│       │       ├── MenuUtama.java / .form   # Jendela utama + navigasi sidebar
│       │       ├── Loundry.java / .form     # (Form tambahan)
│       │       ├── PanelDashboard.java      # Dashboard ringkasan
│       │       ├── PanelPelanggan.java      # Manajemen pelanggan
│       │       ├── PanelListOrder.java      # Manajemen order
│       │       ├── PanelLayanan.java        # Manajemen layanan
│       │       ├── PanelKaryawan.java       # Manajemen karyawan
│       │       ├── PanelPembayaran.java     # Pembayaran & cetak struk PDF
│       │       └── PanelKeuangan.java       # Laporan keuangan & pengeluaran
│       └── resources/
│           ├── logoiWash.jpg / .png         # Logo aplikasi
│           ├── MiniLogoiWash.png            # Logo kecil sidebar
│           ├── ProfilePict.png              # Foto profil default
│           └── IconBank.png                 # Ikon metode pembayaran
├── Libraries/                               # Library eksternal (jika ada)
├── pom.xml                                  # Konfigurasi Maven & dependencies
└── nbactions.xml                            # Konfigurasi run NetBeans
```

---

## ✅ Prasyarat

Pastikan sudah terinstall sebelum menjalankan aplikasi:

- [Java JDK 25](https://www.oracle.com/java/technologies/downloads/) *(atau sesuaikan dengan versi di `pom.xml`)*
- [MySQL Server 5.7+ / 8.0](https://dev.mysql.com/downloads/mysql/)
- [Apache NetBeans IDE 21+](https://netbeans.apache.org/download/)
- [Apache Maven 3.x](https://maven.apache.org/download.cgi) *(biasanya sudah bundled di NetBeans)*

---

## ⚙️ Instalasi & Konfigurasi

### 1. Clone Repository

```bash
git clone https://github.com/username/LoundryApp.git
cd LoundryApp
```

### 2. Buat Database MySQL

Buka MySQL client (MySQL Workbench / terminal) dan buat database:

```sql
CREATE DATABASE Loundry_data;
USE Loundry_data;
```

Kemudian import tabel yang diperlukan (buat script SQL sesuai struktur ERD di atas, atau import dari file `.sql` jika tersedia).

### 3. Konfigurasi Koneksi Database

Edit file `src/main/java/Koneksi/Koneksi.java`:

```java
private static final String URL  = "jdbc:mysql://localhost:3306/Loundry_data";
private static final String USER = "root";       // ← sesuaikan username MySQL kamu
private static final String PASS = "";           // ← sesuaikan password MySQL kamu
```

### 4. Konfigurasi Path Output Struk PDF

Edit file `src/main/java/Tampilan/PanelPembayaran.java` dan sesuaikan path penyimpanan struk:

```java
// Cari baris ini dan sesuaikan dengan path di komputer kamu:
String path = "C:\\Users\\NamaKamu\\Downloads\\OutputProjek\\Struk_" + ...;
```

### 5. Build & Jalankan via NetBeans

1. Buka NetBeans → *File* → *Open Project* → pilih folder `LoundryApp`
2. Klik kanan pada project → *Build* (Maven akan mengunduh dependency otomatis)
3. Klik kanan → *Run* atau tekan `F6`

### 6. Jalankan via Maven (Terminal)

```bash
mvn clean install
mvn exec:java
```

---

## 🚀 Cara Penggunaan

1. **Login** — Masukkan kredensial untuk masuk ke aplikasi
2. **Dashboard** — Lihat ringkasan order dan pendapatan bulan/hari ini
3. **List Order** — Buat order baru, pilih pelanggan & layanan, update status order
4. **Pelanggan** — Kelola data pelanggan (tambah / edit / hapus)
5. **Layanan** — Atur jenis dan harga layanan laundry
6. **Karyawan** — Kelola data karyawan
7. **Pembayaran** — Proses pembayaran order yang belum lunas & cetak struk PDF
8. **Keuangan** — Catat pengeluaran operasional & lihat rekap pemasukan

---

## 📸 Screenshot

> *Screenshot akan ditambahkan. Silakan jalankan aplikasi dan ambil screenshot tiap panel.*

| Panel                  | Preview         |
|------------------------|-----------------|
| Login                  | *(coming soon)* |
| Dashboard              | *(coming soon)* |
| List Order             | *(coming soon)* |
| Pelanggan              | *(coming soon)* |
| Pembayaran & Struk PDF | *(coming soon)* |
| Keuangan               | *(coming soon)* |

---

## 📄 Lisensi

Proyek ini menggunakan lisensi [MIT](LICENSE). Bebas digunakan untuk keperluan belajar dan pengembangan.

---

## 📬 Kontak

**Davin Sofyan Pratama**

[![GitHub](https://img.shields.io/badge/GitHub-100000?style=for-the-badge&logo=github&logoColor=white)](https://github.com/davinsp)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-0077B5?style=for-the-badge&logo=linkedin&logoColor=white)](https://linkedin.com/in/username)
[![Email](https://img.shields.io/badge/Email-D14836?style=for-the-badge&logo=gmail&logoColor=white)](mailto:email@example.com)

---

<div align="center">
  <sub>Dibuat dengan ❤️ menggunakan Java Swing & iText PDF</sub>
</div>
