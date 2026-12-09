# Arsitektur Berlapis Manjerr

```text
UI / Presentation
  manjerr.ui.App
        |
        v
Service
  manjerr.service.ProdukService
  manjerr.service.TransaksiService
  manjerr.service.ShiftService
  manjerr.service.AbsensiService
  manjerr.service.KeuanganService
  manjerr.service.LaporanService
        |
        v
Repository (interface)
  ProdukRepository
  TransaksiRepository
  ShiftRepository
  AbsensiRepository
  PegawaiRepository
  CatatanKasRepository
        |
        v
Repository Implementation
  InMemoryProdukRepository
  InMemoryTransaksiRepository
  InMemoryShiftRepository
  InMemoryAbsensiRepository
  InMemoryPegawaiRepository
  InMemoryCatatanKasRepository
        |
        v
Model / Domain
  Produk, Transaksi, Pengguna, Pegawai, Shift, Absensi, CatatanKas, ...
```

`App` merakit implementasi konkret repository dan memasukkannya ke service melalui konstruktor. Service bergantung pada interface repository, bukan pada kelas penyimpanan konkretnya.


## Alur shift, absensi, dan laporan

```text
App
 ├── ShiftService ── ShiftRepository ── InMemoryShiftRepository ── Shift
 ├── AbsensiService ── AbsensiRepository ── InMemoryAbsensiRepository ── Absensi
 │                  └─ ShiftRepository (validasi jadwal)
 └── LaporanService
       ├── AbsensiRepository
       ├── ShiftRepository
       ├── PegawaiRepository
       └── LaporanAbsensi (rekapitulasi dan tampilan laporan)
```

`LaporanService` menjadi penghubung antara data repository dan kelas `LaporanAbsensi`. Dengan demikian, kelas laporan tidak perlu mengakses penyimpanan secara langsung.


## Alur keuangan dan laporan keuangan

```text
App
 ├── KeuanganService ── CatatanKasRepository ── InMemoryCatatanKasRepository ── CatatanKas
 ├── TransaksiService ── TransaksiRepository ── InMemoryTransaksiRepository ── Transaksi
 └── LaporanService
       ├── TransaksiRepository (pemasukan dari penjualan)
       ├── CatatanKasRepository (pemasukan lain dan pengeluaran)
       └── LaporanKeuangan (rekapitulasi berdasarkan periode)
```

Penjualan dihitung sebagai pemasukan secara otomatis dari objek `Transaksi`. Catatan kas manual hanya untuk pemasukan di luar penjualan dan pengeluaran agar omzet tidak dihitung dua kali.
