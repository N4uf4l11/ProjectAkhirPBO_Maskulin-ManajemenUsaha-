package manjerr.repository;

import java.util.ArrayList;
import java.util.List;
import manjerr.model.Transaksi;

/** Implementasi repository transaksi menggunakan ArrayList. */
public class InMemoryTransaksiRepository implements TransaksiRepository {
    private final List<Transaksi> data = new ArrayList<>();
    @Override public void simpan(Transaksi transaksi) { data.add(transaksi); }
    @Override public List<Transaksi> ambilSemua() { return new ArrayList<>(data); }
}
