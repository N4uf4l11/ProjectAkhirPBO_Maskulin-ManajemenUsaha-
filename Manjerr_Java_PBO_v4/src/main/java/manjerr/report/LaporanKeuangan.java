package manjerr.report;

import manjerr.interfaces.Pelaporan;
import manjerr.model.CatatanKas;
import manjerr.model.Transaksi;
import manjerr.util.Fmt;

import java.time.LocalDate;
import java.util.*;

/** Laporan pemasukan penjualan, pemasukan lain, pengeluaran, dan saldo per periode. */
public class LaporanKeuangan implements Pelaporan {
    private final List<Transaksi> daftarTransaksi;
    private final List<CatatanKas> daftarKas;
    private LocalDate dari, sampai;

    public LaporanKeuangan(List<Transaksi> daftarTransaksi, List<CatatanKas> daftarKas) {
        this.daftarTransaksi = new ArrayList<>(daftarTransaksi);
        this.daftarKas = new ArrayList<>(daftarKas);
    }

    public void setPeriode(LocalDate dari, LocalDate sampai) {
        if (dari != null && sampai != null && dari.isAfter(sampai))
            throw new IllegalArgumentException("Tanggal awal melebihi tanggal akhir");
        this.dari = dari; this.sampai = sampai;
    }

    private boolean dalamPeriode(LocalDate tanggal) {
        return (dari == null || !tanggal.isBefore(dari)) && (sampai == null || !tanggal.isAfter(sampai));
    }

    @Override public void tampilkanLaporan() {
        System.out.println("=== LAPORAN KEUANGAN (" + (dari == null ? "awal" : dari)
            + " s/d " + (sampai == null ? "sekarang" : sampai) + ") ===");
        Map<LocalDate, double[]> harian = new TreeMap<>(); // indeks 0=pemasukan, 1=pengeluaran
        double penjualan = 0, pemasukanLain = 0, pengeluaran = 0;
        System.out.println("-- Rincian Transaksi Penjualan --");
        for (Transaksi t : daftarTransaksi) {
            if (!dalamPeriode(t.getWaktu().toLocalDate())) continue;
            System.out.println(Fmt.dt(t.getWaktu()) + " | PENJUALAN | " + t.getIdTransaksi()
                + " (" + t.getRingkasanItem() + ") | " + Fmt.rp(t.getTotal()));
            harian.computeIfAbsent(t.getWaktu().toLocalDate(), k -> new double[2])[0] += t.getTotal();
            penjualan += t.getTotal();
        }
        System.out.println("-- Rincian Pemasukan/Pengeluaran Lain --");
        for (CatatanKas k : daftarKas) {
            if (!dalamPeriode(k.getWaktu().toLocalDate())) continue;
            boolean masuk = k.getJenis() == CatatanKas.Jenis.MASUK;
            System.out.println(Fmt.dt(k.getWaktu()) + " | " + (masuk ? "PEMASUKAN" : "PENGELUARAN")
                + " | " + k.getId() + " | " + k.getKeperluan() + " | " + Fmt.rp(k.getJumlah()));
            harian.computeIfAbsent(k.getWaktu().toLocalDate(), x -> new double[2])[masuk ? 0 : 1] += k.getJumlah();
            if (masuk) pemasukanLain += k.getJumlah(); else pengeluaran += k.getJumlah();
        }
        double totalMasuk = penjualan + pemasukanLain;
        System.out.println("-- Rekap Harian --");
        harian.forEach((tanggal, nilai) -> System.out.println(tanggal + " " + tanggal.getDayOfWeek()
            + " | masuk " + Fmt.rp(nilai[0]) + " | keluar " + Fmt.rp(nilai[1])
            + " | saldo " + Fmt.rp(nilai[0] - nilai[1])));
        System.out.println("-- Ringkasan Periode --");
        System.out.println("Total penjualan       : " + Fmt.rp(penjualan));
        System.out.println("Pemasukan lainnya     : " + Fmt.rp(pemasukanLain));
        System.out.println("Total pemasukan       : " + Fmt.rp(totalMasuk));
        System.out.println("Total pengeluaran     : " + Fmt.rp(pengeluaran));
        System.out.println("Saldo bersih periode  : " + Fmt.rp(totalMasuk - pengeluaran));
    }
}
