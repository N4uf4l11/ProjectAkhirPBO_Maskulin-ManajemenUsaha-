package manjerr.repository;

import java.util.List;
import manjerr.model.Transaksi;

/** Kontrak penyimpanan transaksi. */
public interface TransaksiRepository {
    void simpan(Transaksi transaksi);
    List<Transaksi> ambilSemua();
}
