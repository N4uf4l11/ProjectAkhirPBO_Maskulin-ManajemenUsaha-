package manjerr.model;

import manjerr.util.Fmt;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

/** Jadwal kerja: pegawai + tanggal + jam mulai/selesai. */
public class Shift {
    private final String idShift;
    private String idPegawai;
    private LocalDate tanggal;
    private LocalTime mulai, selesai;

    public Shift(String idShift, String idPegawai, LocalDate tanggal, LocalTime mulai, LocalTime selesai) {
        this.idShift = idShift;
        ubah(idPegawai, tanggal, mulai, selesai);
    }

    public final void ubah(String idPegawai, LocalDate tanggal, LocalTime mulai, LocalTime selesai) {
        if (mulai.equals(selesai)) throw new IllegalArgumentException("Jam mulai dan selesai tidak boleh sama");
        this.idPegawai = idPegawai; this.tanggal = tanggal; this.mulai = mulai; this.selesai = selesai;
    }

    public long durasiMenit() {
        long d = Duration.between(mulai, selesai).toMinutes();
        return d <= 0 ? d + 1440 : d;
    }

    public boolean bentrok(Shift o) {
        return idPegawai.equals(o.idPegawai) && tanggal.equals(o.tanggal) && mulai.isBefore(o.selesai) && o.mulai.isBefore(selesai);
    }

    public void aturShift() { System.out.println("Shift " + idShift + " diatur: " + this); }

    public String getIdShift() { return idShift; }
    public String getIdPegawai() { return idPegawai; }
    public LocalDate getTanggal() { return tanggal; }
    public LocalTime getMulai() { return mulai; }
    public LocalTime getSelesai() { return selesai; }

    @Override public String toString() {
        return tanggal + " " + tanggal.getDayOfWeek() + " | pegawai " + idPegawai + " | " + mulai + "-" + selesai + " (" + Fmt.durasi(durasiMenit()) + ")";
    }
}
