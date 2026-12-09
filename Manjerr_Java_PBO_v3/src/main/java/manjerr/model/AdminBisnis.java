package manjerr.model;

import manjerr.report.LaporanAbsensi;
import manjerr.util.Fmt;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AdminBisnis extends Pengguna {
    private final List<Produk> daftarProduk = new ArrayList<>();
    private final List<Shift> daftarShift;
    private final List<Pegawai> daftarPegawai;
    private final LaporanAbsensi laporanAbsensi;
    private List<Pengguna> semuaPengguna = new ArrayList<>();

    public AdminBisnis(String id, String nama, String password, List<Shift> daftarShift,
                       List<Pegawai> daftarPegawai, LaporanAbsensi laporanAbsensi) {
        super(id, nama, password);
        this.daftarShift = daftarShift; this.daftarPegawai = daftarPegawai; this.laporanAbsensi = laporanAbsensi;
    }

    public void setSemuaPengguna(List<Pengguna> semuaPengguna) { this.semuaPengguna = new ArrayList<>(semuaPengguna); }
    public List<Pengguna> getSemuaPengguna() { return new ArrayList<>(semuaPengguna); }

    /** Admin Bisnis dapat mengubah nama dan password akun lain, tetapi ID/peran tidak diubah. */
    public boolean ubahAkun(String id, String namaBaru, String passwordBaru) {
        Pengguna target = semuaPengguna.stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null);
        return ubahAkun(id, namaBaru, passwordBaru, target == null || target.isAktif());
    }

    public boolean ubahAkun(String id, String namaBaru, String passwordBaru, boolean aktif) {
        if (!cekLogin()) return false;
        Pengguna target = semuaPengguna.stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null);
        if (target == null) { System.out.println("Akun tidak ditemukan."); return false; }
        if (target == this) { System.out.println("Gunakan fitur ubah profil untuk akun sendiri."); return false; }
        if (namaBaru == null || namaBaru.isBlank()) throw new IllegalArgumentException("Nama tidak boleh kosong");
        if (passwordBaru != null && !passwordBaru.isBlank() && passwordBaru.length() < 6)
            throw new IllegalArgumentException("Password minimal 6 karakter");
        target.setNama(namaBaru.trim());
        if (passwordBaru != null && !passwordBaru.isBlank()) target.setPassword(passwordBaru);
        target.setAktif(aktif);
        System.out.println("Akun " + id + " berhasil diperbarui.");
        return true;
    }

    @Override public String getPeran() { return "Admin Bisnis"; }

    // ---- Produk: tambah, ubah, hapus, stok ----
    public void kelolaProduk(Produk produk) {
        if (!cekLogin()) return;
        daftarProduk.add(produk);
        System.out.println("Produk ditambahkan: " + produk.getNama());
    }
    public void ubahProduk(int id, String nama, double harga) {
        if (!cekLogin()) return;
        Produk p = cariProduk(id);
        if (p == null) { System.out.println("Produk tidak ditemukan."); return; }
        p.setNama(nama); p.setHarga(harga);
        System.out.println("Produk diubah: " + nama + " " + Fmt.rp(harga));
    }
    public void hapusProduk(int id) {
        if (!cekLogin()) return;
        System.out.println(daftarProduk.removeIf(p -> p.getId() == id) ? "Produk dihapus." : "Produk tidak ditemukan.");
    }
    public void kelolaStok(Produk produk, int jumlah) { if (cekLogin()) produk.updateStok(jumlah); }
    private Produk cariProduk(int id) { return daftarProduk.stream().filter(p -> p.getId() == id).findFirst().orElse(null); }

    // ---- Pegawai: CRUD ----
    public void tambahPegawai(Pegawai p) {
        if (!cekLogin()) return;
        if (cariPegawai(p.getId()) != null) { System.out.println("ID pegawai sudah digunakan."); return; }
        p.setDaftarShift(daftarShift);
        daftarPegawai.add(p);
        if (!semuaPengguna.contains(p)) semuaPengguna.add(p);
        System.out.println("Pegawai ditambahkan: " + p.getNama());
    }
    public void ubahPegawai(String id, String nama, String telepon) {
        if (!cekLogin()) return;
        Pegawai p = cariPegawai(id);
        if (p == null) { System.out.println("Pegawai tidak ditemukan."); return; }
        p.setNama(nama); p.setTelepon(telepon);
        System.out.println("Pegawai diubah: " + nama);
    }
    public void hapusPegawai(String id) {
        if (!cekLogin()) return;
        Pegawai dihapus = cariPegawai(id);
        if (dihapus == null) { System.out.println("Pegawai tidak ditemukan."); return; }
        daftarPegawai.remove(dihapus);
        semuaPengguna.remove(dihapus);
        daftarShift.removeIf(s -> s.getIdPegawai().equals(id));   // jadwalnya ikut dihapus
        System.out.println("Pegawai " + id + " dan jadwal shiftnya dihapus.");
    }
    public List<Pegawai> getDaftarPegawai() { return daftarPegawai; }
    private Pegawai cariPegawai(String id) { return daftarPegawai.stream().filter(p -> p.getId().equals(id)).findFirst().orElse(null); }

    // ---- Shift: input pegawai, tanggal, jam kerja ----
    public void kelolaShift(Shift shift) {
        if (!cekLogin()) return;
        if (cariPegawai(shift.getIdPegawai()) == null) { System.out.println("Pegawai tidak terdaftar."); return; }
        if (daftarShift.stream().anyMatch(s -> s.bentrok(shift))) { System.out.println("Shift bentrok dengan shift lain pegawai ini."); return; }
        shift.aturShift();
        daftarShift.add(shift);
    }
    public void ubahShift(String idShift, String idPegawai, LocalDate tgl, LocalTime mulai, LocalTime selesai) {
        if (!cekLogin()) return;
        Shift s = daftarShift.stream().filter(x -> x.getIdShift().equals(idShift)).findFirst().orElse(null);
        if (s == null) { System.out.println("Shift tidak ditemukan."); return; }
        Shift uji = new Shift("uji", idPegawai, tgl, mulai, selesai);
        if (daftarShift.stream().anyMatch(x -> x != s && x.bentrok(uji))) { System.out.println("Shift bentrok."); return; }
        s.ubah(idPegawai, tgl, mulai, selesai);
        System.out.println("Shift diubah: " + s);
    }
    public void hapusShift(String idShift) {
        if (!cekLogin()) return;
        System.out.println(daftarShift.removeIf(s -> s.getIdShift().equals(idShift)) ? "Shift dihapus." : "Shift tidak ditemukan.");
    }

    // ---- Laporan absensi ----
    public void lihatLaporanAbsensi(LocalDate dari, LocalDate sampai, String idPegawai) {
        if (!cekLogin()) return;
        laporanAbsensi.setFilter(dari, sampai, idPegawai);
        laporanAbsensi.tampilkanLaporan();
    }

    public List<Produk> getDaftarProduk() { return daftarProduk; }
}
