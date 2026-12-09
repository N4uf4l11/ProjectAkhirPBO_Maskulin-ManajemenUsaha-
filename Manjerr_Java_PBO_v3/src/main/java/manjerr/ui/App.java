package manjerr.ui;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import manjerr.model.Absensi;
import manjerr.model.AdminBisnis;
import manjerr.model.AdminKeuangan;
import manjerr.model.Owner;
import manjerr.model.Pegawai;
import manjerr.model.Pengguna;
import manjerr.model.Produk;
import manjerr.model.Transaksi;
import manjerr.report.LaporanAbsensi;
import manjerr.report.LaporanKeuangan;
import manjerr.repository.AbsensiRepository;
import manjerr.repository.CatatanKasRepository;
import manjerr.repository.InMemoryAbsensiRepository;
import manjerr.repository.InMemoryCatatanKasRepository;
import manjerr.repository.InMemoryPegawaiRepository;
import manjerr.repository.InMemoryProdukRepository;
import manjerr.repository.InMemoryShiftRepository;
import manjerr.repository.InMemoryTransaksiRepository;
import manjerr.repository.PegawaiRepository;
import manjerr.repository.ProdukRepository;
import manjerr.repository.ShiftRepository;
import manjerr.repository.TransaksiRepository;
import manjerr.service.AbsensiService;
import manjerr.service.KeuanganService;
import manjerr.service.LaporanService;
import manjerr.service.ProdukService;
import manjerr.service.ShiftService;
import manjerr.service.TransaksiService;
import manjerr.util.Fmt;

/** Titik masuk aplikasi konsol Manjerr dengan autentikasi dan menu berdasarkan role. */
public class App {
    private final Scanner input = new Scanner(System.in);
    private final ProdukService produkService;
    private final TransaksiService transaksiService;
    private final ShiftService shiftService;
    private final AbsensiService absensiService;
    private final LaporanService laporanService;
    private final KeuanganService keuanganService;
    private final Map<String, Pengguna> akun = new LinkedHashMap<>();
    private Pengguna penggunaAktif;
    private boolean keluarDariLogin;
    private int nomorTransaksi = 1;

    public App(ProdukService produkService, TransaksiService transaksiService,
               ShiftService shiftService, AbsensiService absensiService,
               LaporanService laporanService, KeuanganService keuanganService,
               List<Pengguna> daftarPengguna) {
        this.produkService = produkService;
        this.transaksiService = transaksiService;
        this.shiftService = shiftService;
        this.absensiService = absensiService;
        this.laporanService = laporanService;
        this.keuanganService = keuanganService;
        for (Pengguna p : daftarPengguna) akun.put(p.getId(), p);
        // Admin Bisnis memperoleh referensi seluruh akun untuk pengelolaan akun.
        for (Pengguna p : akun.values()) {
            if (p instanceof AdminBisnis admin) admin.setSemuaPengguna(new ArrayList<>(akun.values()));
        }
    }

    public static void main(String[] args) {
        // Composition root: seluruh implementasi repository dan service dirangkai di App.
        ProdukRepository produkRepo = new InMemoryProdukRepository();
        TransaksiRepository transaksiRepo = new InMemoryTransaksiRepository();
        CatatanKasRepository kasRepo = new InMemoryCatatanKasRepository();
        ShiftRepository shiftRepo = new InMemoryShiftRepository();
        AbsensiRepository absensiRepo = new InMemoryAbsensiRepository();
        PegawaiRepository pegawaiRepo = new InMemoryPegawaiRepository();

        ProdukService produkService = new ProdukService(produkRepo);
        TransaksiService transaksiService = new TransaksiService(produkRepo, transaksiRepo);
        ShiftService shiftService = new ShiftService(shiftRepo, pegawaiRepo);
        AbsensiService absensiService = new AbsensiService(absensiRepo, shiftRepo, pegawaiRepo);
        KeuanganService keuanganService = new KeuanganService(kasRepo);
        LaporanService laporanService = new LaporanService(absensiRepo, shiftRepo, pegawaiRepo, transaksiRepo, kasRepo);

        // Akun demo untuk masing-masing role. Password hanya untuk demonstrasi tugas.
        List<Absensi> absensiModelPegawai = new ArrayList<>();
        Pegawai pegawai = new Pegawai("PGW-001", "Pegawai Demo", "pegawai123", "08123456789", absensiModelPegawai);
        pegawaiRepo.simpan(pegawai);
        Owner owner = new Owner("OWN-001", "Pemilik Manjerr", "owner123",
            new LaporanKeuangan(new ArrayList<>(), new ArrayList<>()),
            new LaporanAbsensi(new ArrayList<>(), new ArrayList<>(), new ArrayList<>()));
        AdminBisnis adminBisnis = new AdminBisnis("ADM-BIS-001", "Admin Bisnis", "bisnis123",
            new ArrayList<>(), new ArrayList<>(),
            new LaporanAbsensi(new ArrayList<>(), new ArrayList<>(), new ArrayList<>()));
        AdminKeuangan adminKeuangan = new AdminKeuangan("ADM-KEU-001", "Admin Keuangan", "keuangan123",
            new ArrayList<>(), new ArrayList<>());

        // Contoh data awal.
        produkService.tambahProduk(1, "Kopi Susu", 18000, 20);
        produkService.tambahProduk(2, "Teh", 8000, 15);
        shiftService.tambahShift("SH-001", pegawai.getId(), LocalDate.now(), LocalTime.of(7, 0), LocalTime.of(23, 0));

        List<Pengguna> pengguna = List.of(owner, adminBisnis, adminKeuangan, pegawai);
        new App(produkService, transaksiService, shiftService, absensiService,
            laporanService, keuanganService, pengguna).jalankan();
    }

    public void jalankan() {
        boolean aplikasiBerjalan = true;
        while (aplikasiBerjalan) {
            penggunaAktif = login();
            if (penggunaAktif == null) {
                if (keluarDariLogin) break;
                System.out.println("Login gagal. Periksa ID dan password.");
                continue;
            }
            boolean sesiBerjalan = true;
            while (sesiBerjalan && aplikasiBerjalan) {
                tampilkanMenuBerdasarkanRole();
                int pilihan = bacaInt("Pilih menu: ");
                try {
                    if (pilihan == 0) {
                        penggunaAktif.logout();
                        penggunaAktif = null;
                        sesiBerjalan = false;
                        continue;
                    }
                    jalankanMenuRole(pilihan);
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("Operasi gagal: " + e.getMessage());
                }
            }
        }
        System.out.println("Program Manjerr selesai.");
    }

    private Pengguna login() {
        System.out.println("\n=== LOGIN MANJERR ===");
        System.out.print("ID pengguna: ");
        String id = input.nextLine().trim();
        if (id.equals("0")) { keluarDariLogin = true; return null; }
        System.out.print("Password: ");
        String password = input.nextLine();
        Pengguna pengguna = akun.get(id);
        if (pengguna != null && pengguna.login(id, password)) return pengguna;
        return null;
    }

    private void tampilkanMenuBerdasarkanRole() {
        System.out.println("\n=== MANJERR | " + penggunaAktif.getPeran().toUpperCase()
            + " : " + penggunaAktif.getNama() + " ===");
        if (penggunaAktif instanceof Owner) {
            System.out.println("1. Lihat produk dan stok");
            System.out.println("2. Laporan keuangan");
            System.out.println("3. Laporan absensi");
            System.out.println("4. Lihat jadwal shift");
            System.out.println("5. Ubah profil saya");
        } else if (penggunaAktif instanceof AdminBisnis) {
            System.out.println("1. Lihat produk dan stok");
            System.out.println("2. Tambah produk");
            System.out.println("3. Tambah stok produk");
            System.out.println("4. Tambah jadwal shift");
            System.out.println("5. Lihat jadwal shift");
            System.out.println("6. Laporan absensi");
            System.out.println("7. Kelola semua akun");
            System.out.println("8. Ubah profil saya");
        } else if (penggunaAktif instanceof AdminKeuangan) {
            System.out.println("1. Buat transaksi penjualan");
            System.out.println("2. Lihat riwayat transaksi");
            System.out.println("3. Catat pemasukan lainnya");
            System.out.println("4. Catat pengeluaran");
            System.out.println("5. Lihat laporan keuangan");
            System.out.println("6. Lihat catatan kas");
            System.out.println("7. Ubah profil saya");
        } else if (penggunaAktif instanceof Pegawai) {
            System.out.println("1. Lihat jadwal shift saya");
            System.out.println("2. Check-in");
            System.out.println("3. Check-out");
            System.out.println("4. Lihat riwayat absensi saya");
            System.out.println("5. Ubah profil saya");
        }
        System.out.println("0. Logout");
    }

    private void jalankanMenuRole(int pilihan) {
        if (penggunaAktif instanceof Owner) {
            switch (pilihan) {
                case 1 -> tampilkanProduk();
                case 2 -> laporanService.laporanKeuangan(null, null);
                case 3 -> laporanService.laporanAbsensi(null, null, null);
                case 4 -> shiftService.daftarShift().forEach(System.out::println);
                case 5 -> ubahProfilSaya();
                default -> menuTidakTersedia();
            }
        } else if (penggunaAktif instanceof AdminBisnis) {
            switch (pilihan) {
                case 1 -> tampilkanProduk();
                case 2 -> tambahProduk();
                case 3 -> tambahStok();
                case 4 -> tambahShift();
                case 5 -> shiftService.daftarShift().forEach(System.out::println);
                case 6 -> laporanService.laporanAbsensi(null, null, null);
                case 7 -> kelolaAkun();
                case 8 -> ubahProfilSaya();
                default -> menuTidakTersedia();
            }
        } else if (penggunaAktif instanceof AdminKeuangan) {
            switch (pilihan) {
                case 1 -> buatTransaksi();
                case 2 -> tampilkanTransaksi();
                case 3 -> catatPemasukan();
                case 4 -> catatPengeluaran();
                case 5 -> laporanService.laporanKeuangan(null, null);
                case 6 -> tampilkanCatatanKas();
                case 7 -> ubahProfilSaya();
                default -> menuTidakTersedia();
            }
        } else if (penggunaAktif instanceof Pegawai pegawai) {
            switch (pilihan) {
                case 1 -> shiftService.jadwalPegawai(pegawai.getId(), LocalDate.now()).forEach(System.out::println);
                case 2 -> {
                    var a = absensiService.checkIn(pegawai.getId());
                    System.out.println("Check-in berhasil: " + Fmt.dt(a.getCheckIn()));
                }
                case 3 -> {
                    var a = absensiService.checkOut(pegawai.getId());
                    System.out.println("Check-out berhasil. Durasi: " + Fmt.durasi(a.durasiMenit()));
                }
                case 4 -> absensiService.riwayatAbsensi(pegawai.getId()).forEach(a ->
                    System.out.println(a.getTanggal() + " | masuk " + Fmt.jam(a.getCheckIn())
                        + " | keluar " + Fmt.jam(a.getCheckOut()) + " | " + Fmt.durasi(a.durasiMenit())));
                case 5 -> ubahProfilSaya();
                default -> menuTidakTersedia();
            }
        }
    }

    /** Setiap pengguna hanya dapat mengubah profil akun yang sedang login. */
    private void ubahProfilSaya() {
        System.out.println("\n--- UBAH PROFIL SAYA ---");
        System.out.println("ID akun : " + penggunaAktif.getId() + " (tidak dapat diubah)");
        System.out.println("Nama saat ini: " + penggunaAktif.getNama());
        System.out.print("Nama baru: ");
        String namaBaru = input.nextLine().trim();
        System.out.print("Password baru (kosongkan jika tidak diubah): ");
        String passwordBaru = input.nextLine();
        try {
            boolean berhasil;
            if (penggunaAktif instanceof Pegawai pegawai) {
                System.out.print("Nomor telepon baru: ");
                String teleponBaru = input.nextLine().trim();
                berhasil = pegawai.ubahProfil(namaBaru, passwordBaru, teleponBaru);
            } else {
                berhasil = penggunaAktif.ubahProfil(namaBaru, passwordBaru);
            }
            System.out.println(berhasil ? "Profil berhasil diperbarui." : "Profil gagal diperbarui.");
        } catch (IllegalArgumentException e) {
            System.out.println("Profil gagal diperbarui: " + e.getMessage());
        }
    }

    /** Khusus Admin Bisnis: melihat dan memperbarui akun pengguna lain. */
    private void kelolaAkun() {
        if (!(penggunaAktif instanceof AdminBisnis admin)) {
            menuTidakTersedia();
            return;
        }
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n--- KELOLA SEMUA AKUN ---");
            System.out.println("Daftar akun:");
            for (Pengguna p : akun.values()) {
                String status = p.isAktif() ? "Aktif" : "Nonaktif";
                System.out.printf("%s | %-18s | %-15s | %s%n",
                    p.getId(), p.getNama(), p.getPeran(), status);
            }
            System.out.println("1. Ubah akun pengguna lain");
            System.out.println("0. Kembali");
            int pilihan = bacaInt("Pilih menu: ");
            if (pilihan == 0) {
                    kembali = true;
            } else if (pilihan == 1) {
                System.out.print("Masukkan ID akun yang akan diubah: ");
                String id = input.nextLine().trim();
                Pengguna target = akun.get(id);
                if (target == null) {
                    System.out.println("Akun tidak ditemukan.");
                    continue;
                }
                if (target == penggunaAktif) {
                    System.out.println("Untuk akun sendiri, gunakan menu Ubah profil saya.");
                    continue;
                }
                System.out.println("Mengubah: " + target.getNama() + " (" + target.getPeran() + ")");
                System.out.print("Nama baru: ");
                String nama = input.nextLine().trim();
                System.out.print("Password baru (kosongkan jika tidak diubah): ");
                String password = input.nextLine();
                System.out.print("Status akun (1=Aktif, 0=Nonaktif): ");
                int statusInput = bacaInt("");
                if (statusInput != 0 && statusInput != 1) {
                    System.out.println("Status harus 1 atau 0.");
                    continue;
                }
                try {
                    boolean sukses = admin.ubahAkun(id, nama, password, statusInput == 1);
                    if (sukses) System.out.println("Data akun berhasil diperbarui. ID dan role tetap.");
                } catch (IllegalArgumentException e) {
                    System.out.println("Gagal mengubah akun: " + e.getMessage());
                }
            } else {
                System.out.println("Pilihan tidak tersedia.");
            }
        }
    }

    private void tampilkanProduk() {
        System.out.println("\n--- DAFTAR PRODUK ---");
        for (Produk p : produkService.daftarProduk())
            System.out.printf("ID: %d | %s | %s | Stok: %d | Status: %s%n",
                p.getId(), p.getNama(), Fmt.rp(p.getHarga()), p.getStok(), p.getStatus());
    }
    private void tambahProduk() {
        int id = bacaInt("ID produk: ");
        System.out.print("Nama produk: "); String nama = input.nextLine();
        double harga = bacaDouble("Harga: ");
        int stok = bacaInt("Stok awal: ");
        produkService.tambahProduk(id, nama, harga, stok);
        System.out.println("Produk berhasil ditambahkan.");
    }
    private void tambahStok() {
        tampilkanProduk();
        int id = bacaInt("ID produk: ");
        int jumlah = bacaInt("Jumlah penambahan: ");
        produkService.tambahStok(id, jumlah);
        System.out.println("Stok berhasil diperbarui.");
    }
    private void tambahShift() {
        System.out.print("ID shift: "); String idShift = input.nextLine().trim();
        System.out.print("ID pegawai: "); String idPegawai = input.nextLine().trim();
        LocalDate tanggal = bacaTanggal("Tanggal (YYYY-MM-DD): ");
        LocalTime mulai = bacaWaktu("Jam mulai (HH:MM): ");
        LocalTime selesai = bacaWaktu("Jam selesai (HH:MM): ");
        shiftService.tambahShift(idShift, idPegawai, tanggal, mulai, selesai);
        System.out.println("Jadwal shift berhasil ditambahkan.");
    }
    private void buatTransaksi() {
        tampilkanProduk();
        Map<Integer, Integer> item = new LinkedHashMap<>();
        System.out.println("Masukkan ID produk dan jumlah. Masukkan ID 0 jika selesai.");
        while (true) {
            int id = bacaInt("ID produk (0 untuk selesai): ");
            if (id == 0) break;
            int jumlah = bacaInt("Jumlah: ");
            item.merge(id, jumlah, Integer::sum);
        }
        String idTransaksi = String.format("TRX-%03d", nomorTransaksi++);
        Transaksi hasil = transaksiService.buatTransaksi(idTransaksi, item);
        System.out.println("Transaksi berhasil: " + hasil.getIdTransaksi() + " | Total: " + Fmt.rp(hasil.getTotal()));
    }
    private void tampilkanTransaksi() {
        System.out.println("\n--- RIWAYAT TRANSAKSI ---");
        if (transaksiService.riwayatTransaksi().isEmpty()) { System.out.println("Belum ada transaksi."); return; }
        transaksiService.riwayatTransaksi().forEach(t -> System.out.println(t.getIdTransaksi() + " | "
            + t.getWaktu() + " | " + t.getRingkasanItem() + " | " + Fmt.rp(t.getTotal())));
    }
    private void catatPemasukan() {
        System.out.print("Keterangan pemasukan (selain penjualan): ");
        String keterangan = input.nextLine();
        var catatan = keuanganService.catatPemasukan(keterangan, bacaDouble("Jumlah pemasukan: "));
        System.out.println("Pemasukan dicatat: " + catatan.getId());
    }
    private void catatPengeluaran() {
        System.out.print("Keperluan pengeluaran: ");
        String keperluan = input.nextLine();
        var catatan = keuanganService.catatPengeluaran(keperluan, bacaDouble("Jumlah pengeluaran: "));
        System.out.println("Pengeluaran dicatat: " + catatan.getId());
    }
    private void tampilkanCatatanKas() {
        System.out.println("\n--- CATATAN KAS ---");
        if (keuanganService.daftarCatatan().isEmpty()) { System.out.println("Belum ada catatan kas."); return; }
        keuanganService.daftarCatatan().forEach(k -> System.out.println(k.getId() + " | " + k.getWaktu()
            + " | " + k.getJenis() + " | " + k.getKeperluan() + " | " + Fmt.rp(k.getJumlah())));
    }
    private LocalDate bacaTanggal(String pesan) {
        while (true) { System.out.print(pesan); try { return LocalDate.parse(input.nextLine().trim()); }
            catch (Exception e) { System.out.println("Format tanggal harus YYYY-MM-DD."); } }
    }
    private LocalTime bacaWaktu(String pesan) {
        while (true) { System.out.print(pesan); try { return LocalTime.parse(input.nextLine().trim()); }
            catch (Exception e) { System.out.println("Format waktu harus HH:MM."); } }
    }
    private int bacaInt(String pesan) {
        while (true) { System.out.print(pesan); try { return Integer.parseInt(input.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Masukkan bilangan bulat yang valid."); } }
    }
    private double bacaDouble(String pesan) {
        while (true) { System.out.print(pesan); try { return Double.parseDouble(input.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Masukkan angka yang valid."); } }
    }
    private void menuTidakTersedia() { System.out.println("Menu tidak tersedia untuk role " + penggunaAktif.getPeran() + "."); }
}
