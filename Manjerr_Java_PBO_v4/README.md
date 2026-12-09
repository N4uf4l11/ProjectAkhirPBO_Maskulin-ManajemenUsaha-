# Manjerr – Java PBO (struktur berlapis)

Versi ini disusun dari kode Java pada arsip `ManajemenUsahaWeb_Fitur_Profil_Absensi.zip` dan menambahkan pemisahan layer agar sesuai kebutuhan implementasi PBO V2/V3.

## Struktur package

```text
src/main/java/manjerr/
├── interfaces/   # Autentikasi, LihatShift, Pelaporan
├── model/        # Pengguna, Owner, AdminBisnis, AdminKeuangan, Pegawai,
│                 # Produk, Shift, Transaksi, Absensi, CatatanKas
├── report/       # LaporanAbsensi, LaporanKeuangan
├── repository/  # Kontrak dan penyimpanan sementara produk, transaksi, kas, shift, absensi, pegawai
├── service/      # Aturan bisnis produk, transaksi, keuangan, shift, absensi, dan laporan
├── ui/           # App.java (menu konsol)
└── util/         # Fmt (format rupiah, tanggal, durasi)
```

## Fitur konsol yang berjalan

1. Melihat produk dan stok.
2. Menambah produk.
3. Menambah stok.
4. Membuat transaksi penjualan; stok berkurang otomatis setelah validasi.
5. Melihat riwayat transaksi.
6. Melihat jadwal shift.
7. Check-in pegawai demo (`PGW-001`).
8. Check-out pegawai demo (`PGW-001`).
9. Menampilkan laporan absensi dari data repository.
10. Mencatat pemasukan lain di luar transaksi penjualan.
11. Mencatat pengeluaran usaha.
12. Menampilkan laporan keuangan gabungan dari transaksi penjualan, pemasukan lain, dan pengeluaran.
13. Melihat seluruh catatan kas.

Alur produk/transaksi, keuangan, serta shift/absensi/laporan telah dirangkai melalui `App` → `Service` → `Repository` → `Model`.

## Keuangan dan laporan keuangan

- `KeuanganService` menangani pencatatan pemasukan lain dan pengeluaran, validasi keterangan/jumlah, daftar catatan, serta penghapusan catatan melalui repository.
- `CatatanKasRepository` merupakan kontrak penyimpanan catatan kas; `InMemoryCatatanKasRepository` menjadi implementasi sementara berbasis `ArrayList`.
- Transaksi penjualan yang berhasil disimpan oleh `TransaksiService` otomatis dihitung sebagai pemasukan penjualan dalam laporan. Jangan mencatat ulang penjualan yang sama sebagai pemasukan manual agar tidak terjadi penghitungan ganda.
- Pemasukan manual digunakan untuk pemasukan selain penjualan, sedangkan pengeluaran digunakan untuk biaya seperti bahan baku, listrik, atau operasional.
- `LaporanService.laporanKeuangan(dari, sampai)` mengambil data transaksi dan catatan kas dari repository, lalu meneruskannya ke `LaporanKeuangan`.
- Laporan menampilkan rincian transaksi penjualan, pemasukan lain, pengeluaran, rekap harian, total pemasukan, total pengeluaran, dan saldo bersih periode. Parameter tanggal `null` berarti tidak membatasi awal/akhir periode.

## Shift, absensi, dan laporan

- `ShiftService` mengelola tambah, ubah, hapus, daftar, dan pencarian jadwal pegawai; validasi pegawai dan bentrok dilakukan di service.
- `AbsensiService` menangani check-in/check-out, mencegah absensi ganda pada tanggal yang sama, memeriksa keberadaan shift, serta menyediakan riwayat absensi.
- `LaporanService` mengambil data dari `AbsensiRepository`, `ShiftRepository`, dan `PegawaiRepository`, lalu meneruskannya ke `LaporanAbsensi` untuk rekap hadir, terlambat, tidak hadir, dan durasi kerja.
- `App.java` sudah merangkai ketiga service dan menyediakan menu demo absensi/laporan. Data demo pegawai menggunakan ID `PGW-001`.
- Repository memakai `ArrayList`, sehingga data hanya tersedia selama aplikasi berjalan.

## Menjalankan dengan JDK 17+

Dari folder proyek:

```bash
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
java -cp out manjerr.ui.App
```

Di Windows PowerShell, jika `find` tidak tersedia, gunakan perintah kompilasi melalui IDE NetBeans dengan Source Package `manjerr`.

## Catatan penting

- Repository saat ini memakai `ArrayList`, sehingga data hanya tersimpan selama program berjalan dan akan hilang saat aplikasi ditutup.
- Prototype web HTML/CSS/JavaScript dari ZIP asal tidak otomatis terhubung ke Java. `App.java` ini adalah aplikasi konsol Java untuk memenuhi alur implementasi PBO.
- Kelas role, absensi, shift, dan laporan dari program asal tetap disertakan sebagai model/domain. Fitur transaksi dan stok menjadi contoh utama yang sudah dipisahkan ke Service dan Repository.
- Ini belum merupakan backend web atau aplikasi produksi. Integrasi web memerlukan backend Java, API, dan database.
