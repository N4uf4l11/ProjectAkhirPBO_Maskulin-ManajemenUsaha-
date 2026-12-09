package manjerr.repository;

import manjerr.model.Absensi;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Kontrak penyimpanan catatan absensi. */
public interface AbsensiRepository {
    void simpan(Absensi absensi);
    List<Absensi> ambilSemua();
    List<Absensi> cariBerdasarkanPegawai(String idPegawai);
    Optional<Absensi> cariBerdasarkanPegawaiDanTanggal(String idPegawai, LocalDate tanggal);
}
