package manjerr.repository;

import manjerr.model.Shift;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementasi penyimpanan shift sementara menggunakan ArrayList. */
public class InMemoryShiftRepository implements ShiftRepository {
    private final List<Shift> data = new ArrayList<>();

    @Override public void simpan(Shift shift) {
        if (cariBerdasarkanId(shift.getIdShift()).isPresent())
            throw new IllegalArgumentException("ID shift sudah digunakan: " + shift.getIdShift());
        data.add(shift);
    }
    @Override public void perbarui(Shift shift) {
        if (cariBerdasarkanId(shift.getIdShift()).isEmpty())
            throw new IllegalArgumentException("Shift tidak ditemukan: " + shift.getIdShift());
        // Objek Shift yang disimpan adalah referensi yang sama dan sudah diperbarui.
    }
    @Override public void hapus(String idShift) {
        if (!data.removeIf(s -> s.getIdShift().equals(idShift)))
            throw new IllegalArgumentException("Shift tidak ditemukan: " + idShift);
    }
    @Override public Optional<Shift> cariBerdasarkanId(String idShift) {
        return data.stream().filter(s -> s.getIdShift().equals(idShift)).findFirst();
    }
    @Override public List<Shift> ambilSemua() { return new ArrayList<>(data); }
    @Override public List<Shift> cariBerdasarkanPegawaiDanTanggal(String idPegawai, LocalDate tanggal) {
        return data.stream().filter(s -> s.getIdPegawai().equals(idPegawai) && s.getTanggal().equals(tanggal)).toList();
    }
}
