package manjerr.service;

import java.time.LocalDateTime;
import java.util.List;
import manjerr.model.CatatanKas;
import manjerr.repository.CatatanKasRepository;

/** Aturan bisnis untuk pencatatan pemasukan non-penjualan dan pengeluaran. */
public class KeuanganService {
    private final CatatanKasRepository catatanRepository;
    private int nomorCatatan = 1;

    public KeuanganService(CatatanKasRepository catatanRepository) {
        this.catatanRepository = catatanRepository;
    }

    public CatatanKas catatPemasukan(String keperluan, double jumlah) {
        return catat(CatatanKas.Jenis.MASUK, keperluan, jumlah);
    }

    public CatatanKas catatPengeluaran(String keperluan, double jumlah) {
        return catat(CatatanKas.Jenis.KELUAR, keperluan, jumlah);
    }

    private CatatanKas catat(CatatanKas.Jenis jenis, String keperluan, double jumlah) {
        if (keperluan == null || keperluan.isBlank())
            throw new IllegalArgumentException("Keperluan wajib diisi.");
        if (!Double.isFinite(jumlah) || jumlah <= 0)
            throw new IllegalArgumentException("Jumlah harus berupa angka lebih dari 0.");
        CatatanKas catatan = new CatatanKas("KAS-" + String.format("%03d", nomorCatatan++),
            jenis, keperluan.trim(), jumlah, LocalDateTime.now());
        catatanRepository.simpan(catatan);
        return catatan;
    }

    public boolean hapusCatatan(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID catatan wajib diisi.");
        return catatanRepository.hapus(id);
    }

    public List<CatatanKas> daftarCatatan() { return catatanRepository.ambilSemua(); }
}
