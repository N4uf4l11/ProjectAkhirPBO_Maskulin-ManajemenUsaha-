package manjerr;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static manjerr.SkenarioUji.*;
import manjerr.exception.*;
import manjerr.model.*;
import java.util.Map;
class MaskulinTest {
    @Test void stokPas(){ var f=new Fixture(); var t=f.ts.buatTransaksi("T1",Map.of(1,5)); assertEquals(50000.0,t.getTotal()); assertEquals(0,f.p.getStok()); assertEquals(1,f.ts.riwayatTransaksi().size()); }
    @Test void jumlahSatu(){ var f=new Fixture(); var t=f.ts.buatTransaksi("T1",Map.of(1,1)); assertEquals(10000.0,t.getTotal()); assertEquals(4,f.p.getStok()); }
    @Test void jumlahNol(){ var f=new Fixture(); assertThrows(IllegalArgumentException.class,()->f.ts.buatTransaksi("T1",Map.of(1,0))); assertEquals(5,f.p.getStok()); }
    @Test void jumlahNegatif(){ var f=new Fixture(); assertThrows(IllegalArgumentException.class,()->f.ts.buatTransaksi("T1",Map.of(1,-1))); assertEquals(5,f.p.getStok()); }
    @Test void stokKurang(){ var f=new Fixture(); assertThrows(StokTidakCukupException.class,()->f.ts.buatTransaksi("T1",Map.of(1,6))); assertEquals(5,f.p.getStok()); assertEquals(0,f.ts.riwayatTransaksi().size()); }
    @Test void produkHilang(){ var f=new Fixture(); assertThrows(IllegalArgumentException.class,()->f.ts.buatTransaksi("T1",Map.of(99,1))); assertEquals(5,f.p.getStok()); }
    @Test void keranjangKosong(){ var f=new Fixture(); assertThrows(IllegalArgumentException.class,()->f.ts.buatTransaksi("T1",Map.of())); assertEquals(0,f.ts.riwayatTransaksi().size()); }
    @Test void idGanda(){ var f=new Fixture(); f.ts.buatTransaksi("T1",Map.of(1,1)); assertThrows(IllegalArgumentException.class,()->f.ts.buatTransaksi("T1",Map.of(1,1))); assertEquals(4,f.p.getStok()); assertEquals(1,f.ts.riwayatTransaksi().size()); }
    @Test void hargaNaN(){ var f=new Fixture(); assertThrows(IllegalArgumentException.class,()->f.ps.tambahProduk(2,"Teh",Double.NaN,5)); assertEquals(1,f.ps.daftarProduk().size()); }
    @Test void checkInOut(){ var f=new Fixture(); var a=f.as.checkIn("P1",TIME); f.as.checkOut("P1",TIME.plusHours(2)); assertEquals(120L,a.durasiMenit()); assertEquals(false,a.isOpen()); }
    @Test void absensiGanda(){ var f=new Fixture(); f.as.checkIn("P1",TIME); assertThrows(AbsensiGandaException.class,()->f.as.checkIn("P1",TIME.plusMinutes(1))); assertEquals(1,f.as.semuaAbsensi().size()); }
    @Test void tanpaShift(){ var f=new Fixture(); assertThrows(IllegalStateException.class,()->f.as.checkIn("P1",TIME.plusDays(1))); assertEquals(0,f.as.semuaAbsensi().size()); }
    @Test void checkoutTanpaMasuk(){ var f=new Fixture(); assertThrows(IllegalStateException.class,()->f.as.checkOut("P1",TIME)); assertEquals(0,f.as.semuaAbsensi().size()); }
    @Test void checkoutLebihAwal(){ var f=new Fixture(); var a=f.as.checkIn("P1",TIME); assertThrows(IllegalArgumentException.class,()->f.as.checkOut("P1",TIME.minusMinutes(1))); assertEquals(true,a.isOpen()); }
    @Test void unitStok(){ var p=new Produk(1,"Kopi",10000,2); assertEquals(true,p.updateStok(-2)); assertEquals(0,p.getStok()); assertEquals(false,p.updateStok(-1)); assertEquals(0,p.getStok()); }
    @Test void unitDurasi(){ var a=new Absensi("P1",TIME); a.checkOut(TIME.plusMinutes(60)); assertEquals(60L,a.durasiMenit()); assertEquals(false,a.isOpen()); }
    @Test void unitDetail(){ var p=new Produk(1,"Kopi",10000,5); var t=new Transaksi("T1",TIME); assertEquals(true,t.tambahItem(p,2)); assertEquals(20000.0,t.hitungTotal()); assertEquals("Kopi x2",t.getRingkasanItem()); }
}
