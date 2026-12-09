package manjerr.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import manjerr.model.Produk;

/** Implementasi repository menggunakan ArrayList (data sementara di memori). */
public class InMemoryProdukRepository implements ProdukRepository {
    private final List<Produk> data = new ArrayList<>();

    @Override public void simpan(Produk produk) {
        if (cariBerdasarkanId(produk.getId()).isPresent())
            throw new IllegalArgumentException("ID produk sudah digunakan: " + produk.getId());
        data.add(produk);
    }
    @Override public Optional<Produk> cariBerdasarkanId(int id) {
        return data.stream().filter(p -> p.getId() == id).findFirst();
    }
    @Override public List<Produk> ambilSemua() { return new ArrayList<>(data); }
}
