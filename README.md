# Kasir Pintar POS 📱💰

[![License: Apache-2.0](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![Android](https://img.shields.io/badge/Platform-Android-3DDC84.svg?logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-4285F4.svg?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Room Database](https://img.shields.io/badge/Database-Room%20(SQLite)-00599C.svg)](https://developer.android.com/training/data-storage/room)
[![ML Kit](https://img.shields.io/badge/Vision-Google%20ML%20Kit-FFCA28.svg?logo=google&logoColor=black)](https://developers.google.com/ml-kit)

**Kasir Pintar** adalah aplikasi Point of Sale (POS) Android modern dan open-source yang dirancang untuk UMKM, toko ritel, minimarket, warung, dan kafe. Dibangun menggunakan teknologi Android terkini: **Jetpack Compose (Material 3)**, **Room Database**, **CameraX + Google ML Kit Barcode Vision**, dan **Android Native PDF Document Printing**.

---

## 🌟 Fitur Utama (Key Features)

### 1. 🛒 Kasir & Checkout Cepat (Fast POS Interface)
- Pencarian produk instan berdasarkan nama, barcode, atau kategori.
- Pemindai Barcode & QR Code langsung via kamera perangkat (CameraX + ML Kit).
- Keranjang belanja interaktif dengan penyesuaian kuantitas dan kalkulasi subtotal otomatis.
- Berbagai metode pembayaran (Tunai, QRIS, Transfer Bank, Kartu Debit/Kredit).
- Kalkulator kembalian instan dengan tombol nominal cepat (*exact*, +10k, +50k, +100k).
- Cetak dan bagikan struk digital WhatsApp / PDF.

### 2. 📈 Analisis Margin, Omset & Keuntungan (Full Margin & Profit Engine)
- **Omset Kotor (Gross Revenue)**: Total perputaran uang masuk dari penjualan.
- **Harga Pokok Penjualan (HPP / COGS)**: Perhitungan modal barang otomatis secara real-time.
- **Margin Kotor (Gross Profit)**: Keuntungan sebelum dikurangi beban operasional.
- **Biaya Operasional (Expenses)**: Pencatatan pengeluaran berkala toko (sewa, listrik, gaji, operasional, dll).
- **Keuntungan Bersih (Net Profit)**: Laba bersih riil toko setelah dikurangi seluruh pengeluaran.
- **Persentase Margin**: Indikator rasio margin kesehatan finansial bisnis.

### 3. 📊 Statistik Penjualan & Produk Terlaris (Comprehensive Analytics)
- Visualisasi ringkasan kinerja harian, mingguan, bulanan, dan tahunan.
- Peringkat produk terlaris (*Top Selling Products*) beserta kontribusi omset dan keuntungannya.
- Pelacakan stok menipis (*Low Stock Alert*) otomatis.

### 4. 📄 Ekspor Laporan Bulanan ke PDF (PDF Report Export)
- Fitur ekspor laporan keuangan dan penjualan bulanan ke dalam format PDF standar A4.
- Pratinjau cetak langsung (*Native Print Preview*) atau simpan sebagai file PDF.
- Format laporan mencakup header toko, ringkasan eksekutif (Omset, Modal, Margin Kotor, Pengeluaran, Laba Bersih), rincian pengeluaran per kategori, dan tabel rincian transaksi harian.

### 5. 📦 Manajemen Inventaris & Produk (Inventory Management)
- Tambah, edit, dan hapus produk dengan foto/ikon, barcode/SKU, kategori, harga modal, harga jual, dan stok awal.
- Input barcode otomatis menggunakan kamera scanner saat menambah produk.
- Fitur restock cepat (*Quick Restock Dialog*).

---

## 🛠️ Arsitektur & Teknologi (Tech Stack)

- **Language:** Kotlin 100%
- **UI Toolkit:** Jetpack Compose dengan Material Design 3 (M3) "Sleek Interface"
- **Architecture:** MVVM (Model-View-ViewModel) + Clean Architecture
- **Local Persistence:** Room Database (SQLite) dengan Kotlin Coroutines Flow
- **Barcode & Vision:** CameraX + Google ML Kit Barcode Scanning
- **Document Generation:** Android Native `PdfDocument` & `PrintDocumentAdapter`
- **Testing:** JUnit, Robolectric (SDK 36), Roborazzi

---

## 🚀 Cara Menjalankan Project (Getting Started)

### Prasyarat:
- Android Studio Ladybug / Iguana atau yang lebih baru.
- JDK 17 atau JDK 21.
- Perangkat Android fisik atau Emulator dengan Android 8.0 (API level 26) ke atas (direkomendasikan Android 12+).

### Langkah Instalasi:

1. **Clone repositori:**
   ```bash
   git clone https://github.com/your-username/kasir-pintar-pos.git
   cd kasir-pintar-pos
   ```

2. **Buka di Android Studio:**
   Pilih `File` > `Open...` dan arahkan ke direktori repositori yang telah di-clone.

3. **Sinkronkan Gradle:**
   Biarkan Gradle mengunduh dan menyinkronkan seluruh dependensi proyek (`gradle/libs.versions.toml`).

4. **Jalankan Aplikasi:**
   Pilih perangkat atau emulator, lalu klik tombol **Run (`Shift + F10`)** atau jalankan perintah:
   ```bash
   gradle :app:installDebug
   ```

5. **Menjalankan Unit & Robolectric Tests:**
   ```bash
   gradle :app:testDebugUnitTest
   ```

---

## 📂 Struktur Direktori (Project Structure)

```
app/src/main/java/com/example/
├── data/
│   ├── dao/                 # Room DAOs (ProductDao, TransactionDao, ExpenseDao)
│   ├── database/            # Room AppDatabase & TypeConverters
│   ├── model/               # Room Entities (ProductEntity, SaleTransactionEntity, ExpenseEntity)
│   └── repository/          # Repository layer implementing offline-first Flow queries
├── ui/
│   ├── components/          # Reusable Compose UI & CameraBarcodeScanner
│   ├── expense/             # Pengeluaran bulanan UI & ViewModel
│   ├── navigation/          # Compose Navigation Bar & Destinations
│   ├── pos/                 # Kasir Checkout UI & ViewModel
│   ├── product/             # Katalog Produk & Inventaris UI & ViewModel
│   ├── report/              # Laporan Keuangan, Omset, Margin & PDF Exporter
│   ├── theme/               # Material 3 Theme, Color palette, Typography, Shapes
│   └── MainViewModel.kt
└── util/
    ├── Formatters.kt        # Indonesian Rupiah Currency & Date Formatters
    └── PdfReportGenerator.kt# Android Native PDF Document Builder & Print Spooler
```

---

## 🤝 Kontribusi (Contributing)

Kami sangat menyambut kontribusi dari komunitas! Silakan baca panduan di [CONTRIBUTING.md](CONTRIBUTING.md) untuk mempelajari alur pengajuan *pull request*, pelaporan *bug*, dan pedoman kode.

---

## 📜 Lisensi (License)

Proyek ini dilisensikan di bawah lisensi open-source **Apache License 2.0**. Lihat file [LICENSE](LICENSE) untuk informasi lebih lanjut.
