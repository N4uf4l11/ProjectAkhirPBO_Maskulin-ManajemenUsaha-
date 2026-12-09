package manjerr.report;

import manjerr.interfaces.Pelaporan;
import manjerr.model.Absensi;
import manjerr.model.Pegawai;
import manjerr.model.Pengguna;
import manjerr.model.Shift;
import manjerr.util.Fmt;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/** Laporan absensi: membandingkan check-in/out dengan shift terjadwal. */
public class LaporanAbsensi implements Pelaporan {
    private static final int TOLERANSI_MENIT = 5;
    private final List<Absensi> daftarAbsensi;
    private final List<Shift> daftarShift;
    private final List<Pegawai> daftarPegawai;
    private LocalDate dari, sampai;
    private String idPegawai;   // null = semua

    public LaporanAbsensi(List<Absensi> a, List<Shift> s, List<Pegawai> p) { daftarAbsensi = a; daftarShift = s; daftarPegawai = p; }

    public void setFilter(LocalDate dari, LocalDate sampai, String idPegawai) {
        if (dari != null && sampai != null && dari.isAfter(sampai)) throw new IllegalArgumentException("Tanggal awal melebihi tanggal akhir");
        this.dari = dari; this.sampai = sampai; this.idPegawai = idPegawai;
    }
    private boolean ok(LocalDate d, String id) {
        return (dari == null || !d.isBefore(dari)) && (sampai == null || !d.isAfter(sampai)) && (idPegawai == null || idPegawai.equals(id));
    }
    private String nama(String id) { return daftarPegawai.stream().filter(p -> p.getId().equals(id)).map(Pengguna::getNama).findFirst().orElse(id); }
    private Shift shiftPertama(String id, LocalDate d) {
        return daftarShift.stream().filter(s -> s.getIdPegawai().equals(id) && s.getTanggal().equals(d)).min(Comparator.comparing(Shift::getMulai)).orElse(null);
    }

    @Override
    public void tampilkanLaporan() {
        System.out.println("=== LAPORAN ABSENSI (" + (dari == null ? "awal" : dari) + " s/d " + (sampai == null ? "sekarang" : sampai) + ") ===");
        Map<String, long[]> rekap = new TreeMap<>();   // [hadir, terlambat, tidakHadir, menitKerja]
        List<String> baris = new ArrayList<>();
        for (Absensi a : daftarAbsensi) {
            if (!ok(a.getTanggal(), a.getIdPegawai())) continue;
            Shift s = shiftPertama(a.getIdPegawai(), a.getTanggal());
            long telat = s == null ? 0 : java.time.Duration.between(s.getMulai(), a.getCheckIn().toLocalTime()).toMinutes();
            String st = s == null ? "Tanpa shift" : telat > TOLERANSI_MENIT ? "Terlambat " + telat + " m" : telat < -TOLERANSI_MENIT ? "Lebih awal " + Math.abs(telat) + " m" : "Tepat waktu";
            long[] r = rekap.computeIfAbsent(nama(a.getIdPegawai()), k -> new long[4]);
            r[0]++; r[3] += a.durasiMenit(); if (st.startsWith("Terlambat")) r[1]++;
            baris.add(a.getTanggal() + " | " + nama(a.getIdPegawai()) + " | shift " + (s == null ? "-" : s.getMulai() + "-" + s.getSelesai())
                + " | in " + Fmt.jam(a.getCheckIn()) + " | out " + Fmt.jam(a.getCheckOut()) + " | " + Fmt.durasi(a.durasiMenit()) + " | " + st);
        }
        LocalDateTime now = LocalDateTime.now();
        for (Shift s : daftarShift) {   // shift lewat tanpa absensi = tidak hadir
            LocalDateTime akhirShift = s.getTanggal().atTime(s.getSelesai());
            if (!s.getSelesai().isAfter(s.getMulai())) akhirShift = akhirShift.plusDays(1);
            boolean lewat = !now.isBefore(akhirShift);
            boolean ada = daftarAbsensi.stream().anyMatch(a -> a.getIdPegawai().equals(s.getIdPegawai()) && a.getTanggal().equals(s.getTanggal()));
            if (!ok(s.getTanggal(), s.getIdPegawai()) || !lewat || ada) continue;
            rekap.computeIfAbsent(nama(s.getIdPegawai()), k -> new long[4])[2]++;
            baris.add(s.getTanggal() + " | " + nama(s.getIdPegawai()) + " | shift " + s.getMulai() + "-" + s.getSelesai() + " | - | - | - | Tidak hadir");
        }
        System.out.println("-- Rekap per pegawai --");
        rekap.forEach((n, r) -> System.out.println(n + " | hadir " + r[0] + " | terlambat " + r[1] + " | tidak hadir " + r[2] + " | jam kerja " + Fmt.durasi(r[3])));
        System.out.println("-- Detail (tanggal | pegawai | shift | in | out | durasi | status) --");
        baris.stream().sorted(Comparator.reverseOrder()).forEach(System.out::println);
    }
}
