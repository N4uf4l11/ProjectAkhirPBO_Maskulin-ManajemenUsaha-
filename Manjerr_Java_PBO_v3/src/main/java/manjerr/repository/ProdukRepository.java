package manjerr.repository;

import java.util.List;
import java.util.Optional;
import manjerr.model.Produk;

/** Kontrak penyimpanan data produk. */
public interface ProdukRepository {
    void simpan(Produk produk);
    Optional<Produk> cariBerdasarkanId(int id);
    List<Produk> ambilSemua();
}
