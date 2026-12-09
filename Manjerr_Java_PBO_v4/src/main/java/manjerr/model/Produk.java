package manjerr.model;

public class Produk {
    private final int id;
    private String nama;
    private double harga;
    private int stok;

    public Produk(int id, String nama, double harga, int stok) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama produk tidak boleh kosong");
        validasiHarga(harga);
        if (stok < 0) throw new IllegalArgumentException("Stok tidak boleh negatif");
        this.id = id;
        this.nama = nama;
        this.harga = harga;
        this.stok = stok;
    }

    public int getId()       { return id; }
    public String getNama()  { return nama; }
    public double getHarga() { return harga; }
    public int getStok()     { return stok; }
    public void setNama(String nama) { if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama produk tidak boleh kosong"); this.nama = nama; }
    private static void validasiHarga(double harga) {
        if (!Double.isFinite(harga) || harga <= 0) throw new IllegalArgumentException("Harga harus berupa angka positif dan terbatas");
    }

    public void setHarga(double harga) {
        validasiHarga(harga);
        this.harga = harga;
    }

    /** jumlah positif = tambah stok, negatif = kurangi stok. */
    public boolean updateStok(int jumlah) {
        if (stok + jumlah < 0) {
            System.out.println("Stok " + nama + " tidak cukup.");
            return false;
        }
        stok += jumlah;
        System.out.println("Stok " + nama + " sekarang: " + stok);
        return true;
    }

    public String getStatus() { return stok == 0 ? "Habis" : stok < 10 ? "Menipis" : "Tersedia"; }
}
