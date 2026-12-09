package manjerr.interfaces;

import manjerr.model.Shift;
import java.util.List;

/** Interface: kemampuan melihat jadwal shift (Admin Keuangan & Pegawai). */
public interface LihatShift {
    void lihatShift(List<Shift> daftarShift);
}
