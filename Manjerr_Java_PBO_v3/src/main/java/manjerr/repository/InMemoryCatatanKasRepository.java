package manjerr.repository;

import java.util.ArrayList;
import java.util.List;
import manjerr.model.CatatanKas;

/** Implementasi penyimpanan catatan kas menggunakan ArrayList. */
public class InMemoryCatatanKasRepository implements CatatanKasRepository {
    private final List<CatatanKas> data = new ArrayList<>();
    @Override public void simpan(CatatanKas catatan) { data.add(catatan); }
    @Override public boolean hapus(String id) { return data.removeIf(k -> k.getId().equals(id)); }
    @Override public List<CatatanKas> ambilSemua() { return new ArrayList<>(data); }
}
