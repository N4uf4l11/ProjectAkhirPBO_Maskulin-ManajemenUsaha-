package manjerr.repository;

import java.util.List;
import manjerr.model.CatatanKas;

/** Kontrak penyimpanan catatan pemasukan dan pengeluaran. */
public interface CatatanKasRepository {
    void simpan(CatatanKas catatan);
    boolean hapus(String id);
    List<CatatanKas> ambilSemua();
}
