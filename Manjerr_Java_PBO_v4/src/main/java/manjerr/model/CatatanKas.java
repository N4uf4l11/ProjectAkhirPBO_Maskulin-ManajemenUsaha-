package manjerr.model;

import java.time.LocalDateTime;

/** Catatan pemasukan/pengeluaran manual beserta keperluan, tanggal & waktu. */
public class CatatanKas {
    public enum Jenis { MASUK, KELUAR }

    private final String id;
    private final Jenis jenis;
    private final String keperluan;
    private final double jumlah;
    private final LocalDateTime waktu;

    public CatatanKas(String id, Jenis jenis, String keperluan, double jumlah, LocalDateTime waktu) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        this.id = id; this.jenis = jenis; this.keperluan = keperluan; this.jumlah = jumlah; this.waktu = waktu;
    }

    public String getId() { return id; }
    public Jenis getJenis() { return jenis; }
    public String getKeperluan() { return keperluan; }
    public double getJumlah() { return jumlah; }
    public LocalDateTime getWaktu() { return waktu; }
}
