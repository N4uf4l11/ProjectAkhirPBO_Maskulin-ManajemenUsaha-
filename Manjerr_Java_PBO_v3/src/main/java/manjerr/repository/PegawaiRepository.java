package manjerr.repository;

import manjerr.model.Pegawai;
import java.util.List;
import java.util.Optional;

/** Kontrak untuk mengambil data pegawai yang dipakai validasi shift dan absensi. */
public interface PegawaiRepository {
    void simpan(Pegawai pegawai);
    Optional<Pegawai> cariBerdasarkanId(String idPegawai);
    List<Pegawai> ambilSemua();
}
