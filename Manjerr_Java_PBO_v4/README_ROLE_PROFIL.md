# Manjerr - Pengelolaan Profil dan Akun

## Fitur
- Semua role (Owner, Admin Bisnis, Admin Keuangan, Pegawai) memiliki menu `Ubah profil saya`.
- Pengguna hanya dapat mengubah profil akun yang sedang login.
- ID akun dan role tidak dapat diubah melalui menu profil.
- Pegawai dapat mengubah nama, password (opsional), dan nomor telepon.
- Role lain dapat mengubah nama dan password (opsional).
- Admin Bisnis memiliki menu `Kelola semua akun` untuk melihat seluruh akun dan mengubah nama, password opsional, serta status aktif/nonaktif akun lain.
- Admin Bisnis tidak dapat mengubah akun sendiri melalui menu kelola akun; gunakan `Ubah profil saya`.
- Admin Bisnis tidak dapat mengubah ID atau role akun.

## Akun demo
| Role | ID | Password |
|---|---|---|
| Owner | OWN-001 | owner123 |
| Admin Bisnis | ADM-BIS-001 | bisnis123 |
| Admin Keuangan | ADM-KEU-001 | keuangan123 |
| Pegawai | PGW-001 | pegawai123 |

## Menjalankan
Jalankan `manjerr.ui.App` dari IDE, atau kompilasi source Java:

```bash
javac -encoding UTF-8 -d out $(find src/main/java -name '*.java')
java -cp out manjerr.ui.App
```

Data akun masih disimpan dalam memori (Map) selama aplikasi berjalan, bukan database permanen.
