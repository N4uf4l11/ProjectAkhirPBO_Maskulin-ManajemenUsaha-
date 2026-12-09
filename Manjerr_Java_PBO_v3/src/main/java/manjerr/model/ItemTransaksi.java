package manjerr.model;
/** Detail dimiliki oleh Transaksi; Produk tetap dapat hidup mandiri. */
public final class ItemTransaksi {
    private final Produk produk;
    private final int jumlah;
    ItemTransaksi(Produk produk, int jumlah) { this.produk = produk; this.jumlah = jumlah; }
    public Produk getProduk() { return produk; }
    public int getJumlah() { return jumlah; }
    public double subtotal() { return produk.getHarga() * jumlah; }
}
