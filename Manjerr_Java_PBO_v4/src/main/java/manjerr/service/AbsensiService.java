package manjerr.service;

import manjerr.model.Absensi;
import manjerr.exception.AbsensiGandaException;
import manjerr.model.Shift;
import manjerr.repository.AbsensiRepository;
import manjerr.repository.PegawaiRepository;
import manjerr.repository.ShiftRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Aturan bisnis check-in, check-out, dan riwayat absensi. */
public class AbsensiService {
    private final AbsensiRepository absensiRepository;
    private final ShiftRepository shiftRepository;
    private final PegawaiRepository pegawaiRepository;

    public AbsensiService(AbsensiRepository absensiRepository, ShiftRepository shiftRepository,
                          PegawaiRepository pegawaiRepository) {
        this.absensiRepository = absensiRepository;
        this.shiftRepository = shiftRepository;
        this.pegawaiRepository = pegawaiRepository;
    }

    public Absensi checkIn(String idPegawai) { return checkIn(idPegawai, LocalDateTime.now()); }
    public Absensi checkIn(String idPegawai, LocalDateTime waktu) {
        validasiPegawai(idPegawai);
        LocalDate tanggal = waktu.toLocalDate();
        List<Shift> jadwal = shiftRepository.cariBerdasarkanPegawaiDanTanggal(idPegawai, tanggal);
        if (jadwal.isEmpty()) throw new IllegalStateException("Pegawai tidak memiliki shift pada tanggal tersebut.");
        if (absensiRepository.cariBerdasarkanPegawaiDanTanggal(idPegawai, tanggal).isPresent())
            throw new AbsensiGandaException(idPegawai);
        Absensi absensi = new Absensi(idPegawai, waktu);
        absensiRepository.simpan(absensi);
        return absensi;
    }

    public Absensi checkOut(String idPegawai) { return checkOut(idPegawai, LocalDateTime.now()); }
    public Absensi checkOut(String idPegawai, LocalDateTime waktu) {
        validasiPegawai(idPegawai);
        Absensi absensi = absensiRepository.cariBerdasarkanPegawaiDanTanggal(idPegawai, waktu.toLocalDate())
            .orElseThrow(() -> new IllegalStateException("Belum ada data check-in untuk tanggal tersebut."));
        if (!absensi.isOpen()) throw new IllegalStateException("Pegawai sudah melakukan check-out.");
        absensi.checkOut(waktu);
        return absensi;
    }

    public List<Absensi> riwayatAbsensi(String idPegawai) {
        validasiPegawai(idPegawai);
        return absensiRepository.cariBerdasarkanPegawai(idPegawai);
    }
    public List<Absensi> semuaAbsensi() { return absensiRepository.ambilSemua(); }
    private void validasiPegawai(String idPegawai) {
        if (pegawaiRepository.cariBerdasarkanId(idPegawai).isEmpty())
            throw new IllegalArgumentException("Pegawai tidak terdaftar: " + idPegawai);
    }
}
