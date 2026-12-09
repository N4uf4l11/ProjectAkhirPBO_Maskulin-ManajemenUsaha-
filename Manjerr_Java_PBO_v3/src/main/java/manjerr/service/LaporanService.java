package manjerr.service;

import manjerr.model.Pegawai;
import manjerr.model.Shift;
import manjerr.model.Transaksi;
import manjerr.report.LaporanAbsensi;
import manjerr.report.LaporanKeuangan;
import manjerr.repository.AbsensiRepository;
import manjerr.repository.CatatanKasRepository;
import manjerr.repository.PegawaiRepository;
import manjerr.repository.ShiftRepository;
import manjerr.repository.TransaksiRepository;
import java.time.LocalDate;
import java.util.List;

/** Mengintegrasikan data repository dengan komponen pembentuk laporan. */
public class LaporanService {
    private final AbsensiRepository absensiRepository;
    private final ShiftRepository shiftRepository;
    private final PegawaiRepository pegawaiRepository;
    private final TransaksiRepository transaksiRepository;
    private final CatatanKasRepository catatanKasRepository;

    public LaporanService(AbsensiRepository absensiRepository, ShiftRepository shiftRepository,
                          PegawaiRepository pegawaiRepository, TransaksiRepository transaksiRepository,
                          CatatanKasRepository catatanKasRepository) {
        this.absensiRepository = absensiRepository;
        this.shiftRepository = shiftRepository;
        this.pegawaiRepository = pegawaiRepository;
        this.transaksiRepository = transaksiRepository;
        this.catatanKasRepository = catatanKasRepository;
    }

    public void laporanAbsensi(LocalDate dari, LocalDate sampai, String idPegawai) {
        validasiPeriode(dari, sampai);
        if (idPegawai != null && pegawaiRepository.cariBerdasarkanId(idPegawai).isEmpty())
            throw new IllegalArgumentException("Pegawai tidak ditemukan: " + idPegawai);
        List<Pegawai> pegawai = pegawaiRepository.ambilSemua();
        List<Shift> shift = shiftRepository.ambilSemua();
        LaporanAbsensi laporan = new LaporanAbsensi(absensiRepository.ambilSemua(), shift, pegawai);
        laporan.setFilter(dari, sampai, idPegawai);
        laporan.tampilkanLaporan();
    }

    /** Laporan keuangan menggabungkan penjualan (Transaksi) dan kas manual (CatatanKas). */
    public void laporanKeuangan(LocalDate dari, LocalDate sampai) {
        validasiPeriode(dari, sampai);
        LaporanKeuangan laporan = new LaporanKeuangan(
            transaksiRepository.ambilSemua(), catatanKasRepository.ambilSemua());
        laporan.setPeriode(dari, sampai);
        laporan.tampilkanLaporan();
    }

    private void validasiPeriode(LocalDate dari, LocalDate sampai) {
        if (dari != null && sampai != null && dari.isAfter(sampai))
            throw new IllegalArgumentException("Tanggal awal melebihi tanggal akhir.");
    }
}
