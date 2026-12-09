package manjerr.model;

import manjerr.interfaces.LihatShift;
import manjerr.util.Fmt;

import java.time.LocalDateTime;
import java.util.List;

public class AdminKeuangan extends Pengguna implements LihatShift {
    private final List<Transaksi> daftarTransaksi;
    private final List<CatatanKas> daftarKas;
    private int nomorKas = 1;

    public AdminKeuangan(String id, String nama, String password, List<Transaksi> daftarTransaksi, List<CatatanKas> daftarKas) {
        super(id, nama, password);
        this.daftarTransaksi = daftarTransaksi; this.daftarKas = daftarKas;
    }

    @Override public String getPeran() { return "Admin Keuangan"; }

    /** Catat pemasukan/pengeluaran lengkap dengan keperluan, tanggal & waktu. */
    public void catatKas(CatatanKas.Jenis jenis, String keperluan, double jumlah, LocalDateTime waktu) {
        if (!cekLogin()) return;
        daftarKas.add(new CatatanKas("C" + nomorKas++, jenis, keperluan, jumlah, waktu));
        System.out.println(jenis + " dicatat: " + Fmt.rp(jumlah) + " - " + keperluan + " (" + Fmt.dt(waktu) + ")");
    }
    public void kelolaPemasukan(double jumlah, String keperluan) { catatKas(CatatanKas.Jenis.MASUK, keperluan, jumlah, LocalDateTime.now()); }
    public void kelolaPengeluaran(double jumlah, String keperluan) { catatKas(CatatanKas.Jenis.KELUAR, keperluan, jumlah, LocalDateTime.now()); }

    public void hapusKas(String id) {
        if (cekLogin()) System.out.println(daftarKas.removeIf(k -> k.getId().equals(id)) ? "Catatan dihapus." : "Catatan tidak ditemukan.");
    }

    public void kelolaTransaksi(Transaksi transaksi) {
        if (!cekLogin()) return;
        if (transaksi.hitungTotal() <= 0) { System.out.println("Transaksi kosong, tidak disimpan."); return; }
        daftarTransaksi.add(transaksi);   // penjualan otomatis dihitung sebagai pemasukan
    }

    @Override
    public void lihatShift(List<Shift> daftarShift) {
        if (cekLogin()) daftarShift.forEach(s -> System.out.println("  " + s));
    }

    public double getTotalPemasukan() {
        return daftarTransaksi.stream().mapToDouble(Transaksi::getTotal).sum()
             + daftarKas.stream().filter(k -> k.getJenis() == CatatanKas.Jenis.MASUK).mapToDouble(CatatanKas::getJumlah).sum();
    }
    public double getTotalPengeluaran() {
        return daftarKas.stream().filter(k -> k.getJenis() == CatatanKas.Jenis.KELUAR).mapToDouble(CatatanKas::getJumlah).sum();
    }
    public double getSaldo() { return getTotalPemasukan() - getTotalPengeluaran(); }
}
