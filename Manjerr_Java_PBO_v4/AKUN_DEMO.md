# Akun Demo Manjerr

Jalankan `manjerr.ui.App`, lalu masukkan salah satu akun berikut pada layar login.

| Role | ID | Password |
|---|---|---|
| Owner | `OWN-001` | `owner123` |
| Admin Bisnis | `ADM-BIS-001` | `bisnis123` |
| Admin Keuangan | `ADM-KEU-001` | `keuangan123` |
| Pegawai | `PGW-001` | `pegawai123` |

Password tersebut hanya untuk demonstrasi tugas dan tidak boleh digunakan sebagai kredensial aplikasi produksi.

## Pembagian hak akses menu

- **Owner:** melihat produk/stok, laporan keuangan, laporan absensi, dan jadwal shift.
- **Admin Bisnis:** melihat dan menambah produk, menambah stok, mengatur shift, serta melihat laporan absensi.
- **Admin Keuangan:** membuat transaksi penjualan, melihat riwayat transaksi, mencatat pemasukan/pengeluaran, dan melihat laporan keuangan.
- **Pegawai:** melihat jadwal shift sendiri, check-in, check-out, dan melihat riwayat absensi sendiri.

Pada layar login, masukkan ID `0` untuk keluar dari aplikasi. Pilih menu `0` pada menu role untuk logout dan kembali ke layar login.

Catatan: aplikasi ini masih menggunakan repository in-memory (`ArrayList`) dan akun demo dengan password teks biasa. Ini sesuai untuk demonstrasi lokal PBO, bukan implementasi autentikasi produksi.
