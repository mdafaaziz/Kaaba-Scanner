# Kaaba Scanner — Sistem Deteksi Label Perawatan Pakaian

Aplikasi Android untuk mendeteksi dan memahami simbol-simbol label perawatan pakaian standar internasional (**ISO 3758**) menggunakan metode **OCR (Optical Character Recognition)** dan **SVM (Support Vector Machine)** pada **Kaaba Coin Laundry**.

---

## Fitur Utama

1. **Autentikasi & Hak Akses Berbasis Peran (*Role-Based Access Control*)**
   - Halaman login modern dengan manajemen sesi (`SharedPreferences`) dan fitur *Ingat Saya*.
   - **Administrator**: Akses penuh (deteksi label, kelola/hapus riwayat deteksi, tambah simbol baru, cetak laporan PDF).
   - **Pelanggan**: Akses penggunaan standar (deteksi label, lihat riwayat, lihat katalog simbol, cetak PDF) tanpa izin mengubah/menghapus data.

2. **Deteksi Label Perawatan Pakaian**
   - Pengambilan gambar langsung menggunakan kamera (**CameraX**) atau memilih gambar dari galeri.
   - Klasifikasi simbol perawatan pakaian (Mencuci, Memutihkan, Mengeringkan, Menyetrika, Perawatan Profesional) beserta nilai akurasi OCR & SVM.

3. **Riwayat Deteksi & Laporan PDF**
   - Penyimpanan riwayat lokal menggunakan **Room Database**.
   - Detail hasil deteksi dalam tampilan *Bottom Sheet* lengkap dengan foto label, keterangan simbol, dan catatan.
   - Ekspor, cetak langsung, atau bagikan laporan hasil deteksi ke format **PDF**.

4. **Katalog Simbol ISO 3758 & Cetak Katalog PDF**
   - Daftar lengkap simbol standar perawatan pakaian beserta kode, kategori, dan penjelasannya.
   - **Tambah Simbol Baru** (khusus akun Administrator) yang tersimpan permanen.
   - **Cetak Katalog PDF** berisi ringkasan jumlah simbol per kategori, nama petugas/operator, dan tabel simbol multi-halaman otomatis.

---

## Akun Pengujian (Default)

| Peran | Username | Password | Hak Akses |
| :--- | :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` | Akses penuh (termasuk tambah simbol & hapus riwayat) |
| **Pelanggan** | `pelanggan` | `pelanggan123` | Penggunaan aplikasi biasa (tanpa hapus riwayat / tambah simbol) |

> *Catatan: Akun pelanggan lain juga dapat masuk menggunakan username bebas dengan password minimal 4 karakter.*

---

## Teknologi yang Digunakan

- **Bahasa**: Kotlin
- **UI**: Android XML Views, Material Design Components, ViewBinding
- **Arsitektur**: MVVM (`ViewModel`, `LiveData`, `Repository`)
- **Database Lokal**: Room Persistence Library (`androidx.room`)
- **Kamera**: AndroidX CameraX (`camera-core`, `camera2`, `lifecycle`, `view`)
- **Dokumen**: Android `PdfDocument`, `PrintManager`, `FileProvider`
- **Minimum SDK**: Android 7.0 (API 24) | **Target/Compile SDK**: API 36 | **Java**: 11

---

## Struktur Proyek

```text
app/src/main/java/com/example/myapplication/
├── data/
│   ├── db/            # AppDatabase, Converters, DAO (DeteksiDao, PakaianDao), Entity
│   ├── model/         # HasilDeteksi, LabelPerawatan, KategoriLabel
│   └── repository/    # DeteksiRepository, PakaianRepository
├── ui/
│   ├── adapter/       # LabelAdapter, PanduanAdapter, RiwayatAdapter
│   ├── fragment/      # Beranda, Deteksi, Riwayat, DetailRiwayatBottomSheet, Panduan, Tentang
│   ├── viewmodel/     # DeteksiViewModel, PakaianViewModel
│   ├── LoginActivity.kt
│   └── MainActivity.kt
└── util/              # DeteksiEngine, PdfGenerator, SessionManager, ImageUtil, DateUtil
```

---

## Cara Menjalankan Proyek

1. **Clone repository ini:**
   ```bash
   git clone https://github.com/mdafaaziz/Kaaba-Scanner.git
   ```
2. Buka folder proyek menggunakan **Android Studio** (disarankan versi terbaru yang mendukung AGP 9.x & JDK 17/21).
3. Tunggu proses **Gradle Sync** selesai.
4. Sambungkan perangkat Android atau jalankan Android Emulator (minimal API 24).
5. Klik tombol **Run (▶)** untuk menjalankan aplikasi.

---

## Pengembang

- **Nama**: Muhammad Dafa Aziz
- **Proyek**: Proyek Skripsi — Kaaba Coin Laundry
- **Versi**: 1.0
