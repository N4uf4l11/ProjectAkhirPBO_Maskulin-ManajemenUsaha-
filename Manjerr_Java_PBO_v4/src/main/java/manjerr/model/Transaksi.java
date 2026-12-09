package manjerr.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Transaksi {
    private final String idTransaksi;
    private final LocalDateTime waktu;
    private double total;
    private final List<ItemTransaksi> items = new ArrayList<>();

    public Transaksi(String idTransaksi) { this(idTransaksi, LocalDateTime.now()); }
    public Transaksi(String idTransaksi, LocalDateTime waktu) { this.idTransaksi = idTransaksi; this.waktu = waktu; }

    /** Item hanya ditambahkan jika stok mencukupi. */
    public boolean tambahItem(Produk produk, int jumlah) {
        if (jumlah <= 0 || !produk.updateStok(-jumlah)) return false;
        items.add(new ItemTransaksi(produk, jumlah));
        return true;
    }

    public double hitungTotal() {
        total = items.stream().mapToDouble(ItemTransaksi::subtotal).sum();
        return total;
    }

    public String getRingkasanItem() {
        return items.stream().map(i -> i.getProduk().getNama() + " x" + i.getJumlah())
            .collect(java.util.stream.Collectors.joining(", "));
    }

    public String getIdTransaksi() { return idTransaksi; }
    public LocalDateTime getWaktu() { return waktu; }
    public double getTotal()       { return total; }
}
