package manjerr.repository;

import manjerr.model.Absensi;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementasi penyimpanan absensi sementara menggunakan ArrayList. */
public class InMemoryAbsensiRepository implements AbsensiRepository {
    private final List<Absensi> data = new ArrayList<>();
    @Override public void simpan(Absensi absensi) { data.add(absensi); }
    @Override public List<Absensi> ambilSemua() { return new ArrayList<>(data); }
    @Override public List<Absensi> cariBerdasarkanPegawai(String idPegawai) {
        return data.stream().filter(a -> a.getIdPegawai().equals(idPegawai)).toList();
    }
    @Override public Optional<Absensi> cariBerdasarkanPegawaiDanTanggal(String idPegawai, LocalDate tanggal) {
        return data.stream().filter(a -> a.getIdPegawai().equals(idPegawai) && a.getTanggal().equals(tanggal)).findFirst();
    }
}
