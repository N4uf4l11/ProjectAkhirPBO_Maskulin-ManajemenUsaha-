package manjerr.exception;
public class StokTidakCukupException extends IllegalArgumentException {
    private final int diminta, tersedia;
    public StokTidakCukupException(String nama, int diminta, int tersedia) {
        super("Stok " + nama + " tidak mencukupi: diminta " + diminta + ", tersedia " + tersedia);
        this.diminta = diminta; this.tersedia = tersedia;
    }
    public int getDiminta() { return diminta; }
    public int getTersedia() { return tersedia; }
}
