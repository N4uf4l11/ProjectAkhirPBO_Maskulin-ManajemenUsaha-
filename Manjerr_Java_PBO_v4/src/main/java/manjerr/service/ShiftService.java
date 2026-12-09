package manjerr.service;

import manjerr.model.Shift;
import manjerr.repository.PegawaiRepository;
import manjerr.repository.ShiftRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Aturan bisnis pengelolaan jadwal shift pegawai. */
public class ShiftService {
    private final ShiftRepository shiftRepository;
    private final PegawaiRepository pegawaiRepository;

    public ShiftService(ShiftRepository shiftRepository, PegawaiRepository pegawaiRepository) {
        this.shiftRepository = shiftRepository;
        this.pegawaiRepository = pegawaiRepository;
    }

    public void tambahShift(String idShift, String idPegawai, LocalDate tanggal, LocalTime mulai, LocalTime selesai) {
        validasiPegawai(idPegawai);
        Shift baru = new Shift(idShift, idPegawai, tanggal, mulai, selesai);
        validasiTidakBentrok(baru, null);
        shiftRepository.simpan(baru);
    }

    public void ubahShift(String idShift, String idPegawai, LocalDate tanggal, LocalTime mulai, LocalTime selesai) {
        Shift lama = shiftRepository.cariBerdasarkanId(idShift)
            .orElseThrow(() -> new IllegalArgumentException("Shift tidak ditemukan: " + idShift));
        validasiPegawai(idPegawai);
        Shift perubahan = new Shift(idShift, idPegawai, tanggal, mulai, selesai);
        validasiTidakBentrok(perubahan, idShift);
        lama.ubah(idPegawai, tanggal, mulai, selesai);
        shiftRepository.perbarui(lama);
    }

    public void hapusShift(String idShift) { shiftRepository.hapus(idShift); }
    public List<Shift> daftarShift() { return shiftRepository.ambilSemua(); }
    public List<Shift> jadwalPegawai(String idPegawai, LocalDate tanggal) {
        validasiPegawai(idPegawai);
        return shiftRepository.cariBerdasarkanPegawaiDanTanggal(idPegawai, tanggal);
    }

    private void validasiPegawai(String idPegawai) {
        if (pegawaiRepository.cariBerdasarkanId(idPegawai).isEmpty())
            throw new IllegalArgumentException("Pegawai tidak terdaftar: " + idPegawai);
    }
    private void validasiTidakBentrok(Shift kandidat, String idYangDikecualikan) {
        boolean bentrok = shiftRepository.ambilSemua().stream()
            .filter(s -> idYangDikecualikan == null || !s.getIdShift().equals(idYangDikecualikan))
            .anyMatch(s -> s.bentrok(kandidat));
        if (bentrok) throw new IllegalStateException("Jadwal shift bentrok dengan shift lain pegawai tersebut.");
    }
}
