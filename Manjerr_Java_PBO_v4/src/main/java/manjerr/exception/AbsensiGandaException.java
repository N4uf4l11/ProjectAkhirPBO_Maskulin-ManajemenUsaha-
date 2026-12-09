package manjerr.exception;
public class AbsensiGandaException extends IllegalStateException {
    public AbsensiGandaException(String id) { super("Pegawai " + id + " sudah melakukan absensi pada tanggal tersebut."); }
}
