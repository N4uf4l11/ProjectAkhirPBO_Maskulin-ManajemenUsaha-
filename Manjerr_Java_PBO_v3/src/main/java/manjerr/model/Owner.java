package manjerr.model;

import manjerr.interfaces.LihatShift;
import manjerr.report.LaporanAbsensi;
import manjerr.report.LaporanKeuangan;
import manjerr.util.Fmt;

import java.time.LocalDate;
import java.util.List;

public class Owner extends Pengguna implements LihatShift {
    private final LaporanKeuangan laporanKeuangan;
    private final LaporanAbsensi laporanAbsensi;

    public Owner(String id, String nama, String password, LaporanKeuangan laporanKeuangan, LaporanAbsensi laporanAbsensi) {
        super(id, nama, password);
        this.laporanKeuangan = laporanKeuangan; this.laporanAbsensi = laporanAbsensi;
    }

    @Override public String getPeran() { return "Owner"; }

    public void lihatLaporan(LocalDate dari, LocalDate sampai) {
        if (!cekLogin()) return;
        laporanKeuangan.setPeriode(dari, sampai);
        laporanKeuangan.tampilkanLaporan();
    }
    public void lihatLaporanAbsensi(LocalDate dari, LocalDate sampai, String idPegawai) {
        if (!cekLogin()) return;
        laporanAbsensi.setFilter(dari, sampai, idPegawai);
        laporanAbsensi.tampilkanLaporan();
    }
    @Override
    public void lihatShift(List<Shift> daftarShift) { if (cekLogin()) daftarShift.forEach(s -> System.out.println("  " + s)); }
}
