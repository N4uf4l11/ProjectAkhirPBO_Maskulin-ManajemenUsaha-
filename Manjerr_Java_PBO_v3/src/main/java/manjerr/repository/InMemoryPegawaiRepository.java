package manjerr.repository;

import manjerr.model.Pegawai;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementasi penyimpanan pegawai sementara menggunakan ArrayList. */
public class InMemoryPegawaiRepository implements PegawaiRepository {
    private final List<Pegawai> data = new ArrayList<>();
    @Override public void simpan(Pegawai pegawai) {
        if (cariBerdasarkanId(pegawai.getId()).isPresent())
            throw new IllegalArgumentException("ID pegawai sudah digunakan: " + pegawai.getId());
        data.add(pegawai);
    }
    @Override public Optional<Pegawai> cariBerdasarkanId(String idPegawai) {
        return data.stream().filter(p -> p.getId().equals(idPegawai)).findFirst();
    }
    @Override public List<Pegawai> ambilSemua() { return new ArrayList<>(data); }
}
