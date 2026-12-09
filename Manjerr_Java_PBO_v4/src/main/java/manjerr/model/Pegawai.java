package manjerr.model;

import manjerr.interfaces.LihatShift;
import manjerr.util.Fmt;

import java.time.LocalDateTime;
import java.util.List;

public class Pegawai extends Pengguna implements LihatShift {
    private String telepon;
    private final List<Absensi> daftarAbsensi;   // dibagi bersama untuk laporan
    private List<Shift> daftarShift = java.util.Collections.emptyList();

    public Pegawai(String id, String nama, String password, String telepon, List<Absensi> daftarAbsensi) {
        super(id, nama, password);
        this.telepon = telepon;
        this.daftarAbsensi = daftarAbsensi;
    }

    public Pegawai(String id, String nama, String password, String telepon,
                   List<Absensi> daftarAbsensi, List<Shift> daftarShift) {
        this(id, nama, password, telepon, daftarAbsensi);
        this.daftarShift = daftarShift;
    }

    public void setDaftarShift(List<Shift> daftarShift) { this.daftarShift = daftarShift; }

    private Shift daftarShiftHariIni(LocalDateTime waktu) {
        return daftarShift.stream().filter(s -> s.getIdPegawai().equals(getId())
            && s.getTanggal().equals(waktu.toLocalDate()))
            .min(java.util.Comparator.comparing(Shift::getMulai)).orElse(null);
    }

    private boolean sudahLewatAkhirShift(Shift s, LocalDateTime waktu) {
        LocalDateTime akhir = s.getTanggal().atTime(s.getSelesai());
        if (!s.getSelesai().isAfter(s.getMulai())) akhir = akhir.plusDays(1);
        return !waktu.isBefore(akhir);
    }

    @Override
    public String getPeran() { return "Pegawai"; }
    public String getTelepon() { return telepon; }
    public void setTelepon(String telepon) { this.telepon = telepon; }

    public boolean ubahProfil(String namaBaru, String passwordBaru, String teleponBaru) {
        if (teleponBaru == null || teleponBaru.isBlank())
            throw new IllegalArgumentException("Nomor telepon tidak boleh kosong");
        boolean berhasil = super.ubahProfil(namaBaru, passwordBaru);
        if (berhasil) this.telepon = teleponBaru.trim();
        return berhasil;
    }

    /** Menampilkan seluruh shift; shift milik sendiri diberi tanda ★. */
    @Override
    public void lihatShift(List<Shift> daftarShift) {
        if (!cekLogin()) return;
        daftarShift.forEach(s -> System.out.println((s.getIdPegawai().equals(getId()) ? "★ " : "  ") + s));
    }

    public void checkIn() { checkIn(LocalDateTime.now()); }
    public void checkIn(LocalDateTime waktu) {
        if (!cekLogin()) return;
        Shift shiftHariIni = daftarShiftHariIni(waktu);
        if (shiftHariIni != null && sudahLewatAkhirShift(shiftHariIni, waktu)) {
            System.out.println("Shift telah selesai. Status absensi: Tidak hadir.");
            return;
        }
        if (cariHariIni(waktu) != null) { System.out.println(getNama() + " sudah check-in hari ini."); return; }
        daftarAbsensi.add(new Absensi(getId(), waktu));
        System.out.println(getNama() + " check-in " + Fmt.dt(waktu));
    }

    public void checkOut() { checkOut(LocalDateTime.now()); }
    public void checkOut(LocalDateTime waktu) {
        if (!cekLogin()) return;
        Absensi a = cariHariIni(waktu);
        if (a == null) { System.out.println("Belum check-in hari ini."); return; }
        if (!a.isOpen()) { System.out.println("Sudah check-out."); return; }
        a.checkOut(waktu);
        System.out.println(getNama() + " check-out " + Fmt.dt(waktu) + " (durasi " + Fmt.durasi(a.durasiMenit()) + ")");
    }

    public void lihatRiwayatAbsensi() {
        if (!cekLogin()) return;
        daftarAbsensi.stream().filter(a -> a.getIdPegawai().equals(getId())).forEach(a ->
            System.out.println(a.getTanggal() + " in " + Fmt.jam(a.getCheckIn()) + " out " + Fmt.jam(a.getCheckOut()) + " " + Fmt.durasi(a.durasiMenit())));
    }

    private Absensi cariHariIni(LocalDateTime w) {
        return daftarAbsensi.stream().filter(a -> a.getIdPegawai().equals(getId()) && a.getTanggal().equals(w.toLocalDate())).findFirst().orElse(null);
    }
}
