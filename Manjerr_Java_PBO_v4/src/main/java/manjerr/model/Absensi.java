package manjerr.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Catatan kehadiran: check-in & check-out. */
public class Absensi {
    private final String idPegawai;
    private final LocalDate tanggal;
    private final LocalDateTime checkIn;
    private LocalDateTime checkOut;

    public Absensi(String idPegawai, LocalDateTime checkIn) {
        this.idPegawai = idPegawai; this.checkIn = checkIn; this.tanggal = checkIn.toLocalDate();
    }

    public void checkOut(LocalDateTime waktu) {
        if (waktu.isBefore(checkIn)) throw new IllegalArgumentException("Check-out sebelum check-in");
        this.checkOut = waktu;
    }

    public boolean isOpen() { return checkOut == null; }
    public long durasiMenit() { return isOpen() ? 0 : Duration.between(checkIn, checkOut).toMinutes(); }
    public String getIdPegawai() { return idPegawai; }
    public LocalDate getTanggal() { return tanggal; }
    public LocalDateTime getCheckIn() { return checkIn; }
    public LocalDateTime getCheckOut() { return checkOut; }
}
