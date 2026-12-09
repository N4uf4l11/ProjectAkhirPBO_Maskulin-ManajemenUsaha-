package manjerr.service;

import java.util.List;
import manjerr.model.Produk;
import manjerr.repository.ProdukRepository;

/** Aturan bisnis untuk pengelolaan produk dan stok. */
public class ProdukService {
    private final ProdukRepository produkRepository;
    public ProdukService(ProdukRepository produkRepository) { this.produkRepository = produkRepository; }

    public void tambahProduk(int id, String nama, double harga, int stokAwal) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama produk wajib diisi.");
        if (!Double.isFinite(harga) || harga <= 0) throw new IllegalArgumentException("Harga harus lebih dari 0.");
        if (stokAwal < 0) throw new IllegalArgumentException("Stok tidak boleh negatif.");
        produkRepository.simpan(new Produk(id, nama.trim(), harga, stokAwal));
    }
    public void tambahStok(int idProduk, int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah penambahan stok harus lebih dari 0.");
        Produk produk = cariProdukWajib(idProduk);
        produk.updateStok(jumlah);
    }
    public Produk cariProdukWajib(int id) {
        return produkRepository.cariBerdasarkanId(id)
            .orElseThrow(() -> new IllegalArgumentException("Produk dengan ID " + id + " tidak ditemukan."));
    }
    public List<Produk> daftarProduk() { return produkRepository.ambilSemua(); }
}
