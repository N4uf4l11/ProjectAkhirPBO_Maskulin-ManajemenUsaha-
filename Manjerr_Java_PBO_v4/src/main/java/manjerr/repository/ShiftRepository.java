package manjerr.repository;

import manjerr.model.Shift;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Kontrak penyimpanan jadwal shift. */
public interface ShiftRepository {
    void simpan(Shift shift);
    void perbarui(Shift shift);
    void hapus(String idShift);
    Optional<Shift> cariBerdasarkanId(String idShift);
    List<Shift> ambilSemua();
    List<Shift> cariBerdasarkanPegawaiDanTanggal(String idPegawai, LocalDate tanggal);
}
