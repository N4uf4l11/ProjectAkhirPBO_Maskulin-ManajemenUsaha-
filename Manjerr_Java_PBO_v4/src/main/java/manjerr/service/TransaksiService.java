package manjerr.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import manjerr.model.Produk;
import manjerr.exception.StokTidakCukupException;
import manjerr.model.Transaksi;
import manjerr.repository.ProdukRepository;
import manjerr.repository.TransaksiRepository;

/** Aturan bisnis transaksi penjualan. */
public class TransaksiService {
    private final ProdukRepository produkRepository;
    private final TransaksiRepository transaksiRepository;

    public TransaksiService(ProdukRepository produkRepository, TransaksiRepository transaksiRepository) {
        this.produkRepository = produkRepository;
        this.transaksiRepository = transaksiRepository;
    }

    /**
     * Membuat transaksi dari pasangan ID produk dan jumlah.
     * Seluruh produk/stok divalidasi lebih dahulu sebelum stok dikurangi.
     */
    public Transaksi buatTransaksi(String idTransaksi, Map<Integer, Integer> itemDibeli) {
        if (idTransaksi == null || idTransaksi.isBlank())
            throw new IllegalArgumentException("ID transaksi wajib diisi.");
        if (itemDibeli == null || itemDibeli.isEmpty())
            throw new IllegalArgumentException("Transaksi harus memiliki minimal satu produk.");

        if (transaksiRepository.ambilSemua().stream().anyMatch(t -> t.getIdTransaksi().equals(idTransaksi)))
            throw new IllegalArgumentException("ID transaksi sudah digunakan: " + idTransaksi);
        Map<Produk, Integer> itemValid = validasiItem(itemDibeli);
        Transaksi transaksi = new Transaksi(idTransaksi);
        for (Map.Entry<Produk, Integer> item : itemValid.entrySet()) {
            if (!transaksi.tambahItem(item.getKey(), item.getValue()))
                throw new IllegalStateException("Item gagal ditambahkan: " + item.getKey().getNama());
        }
        transaksi.hitungTotal();
        transaksiRepository.simpan(transaksi);
        return transaksi;
    }

    private Map<Produk, Integer> validasiItem(Map<Integer, Integer> itemDibeli) {
        Map<Produk, Integer> itemValid = new LinkedHashMap<>();
        double total = 0;
        for (Map.Entry<Integer, Integer> item : itemDibeli.entrySet()) {
            Produk produk = produkRepository.cariBerdasarkanId(item.getKey())
                .orElseThrow(() -> new IllegalArgumentException("Produk ID " + item.getKey() + " tidak ditemukan."));
            int jumlah = item.getValue();
            if (jumlah <= 0) throw new IllegalArgumentException("Jumlah produk harus lebih dari 0.");
            if (produk.getStok() < jumlah)
                throw new StokTidakCukupException(produk.getNama(), jumlah, produk.getStok());
            total += produk.getHarga() * jumlah;
            itemValid.put(produk, jumlah);
        }

        if (!Double.isFinite(total) || total <= 0) throw new IllegalArgumentException("Total transaksi harus positif dan terbatas.");
        return itemValid;
    }

    public List<Transaksi> riwayatTransaksi() { return transaksiRepository.ambilSemua(); }
}
