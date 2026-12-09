package manjerr;
import java.time.*; import java.util.*;
import manjerr.model.*; import manjerr.repository.*; import manjerr.service.*;
public class SkenarioUji {
    static final LocalDateTime TIME=LocalDateTime.of(2026,11,20,8,0);
    static class Fixture {
        ProdukRepository pr=new InMemoryProdukRepository();
        ProdukService ps=new ProdukService(pr);
        TransaksiService ts=new TransaksiService(pr,new InMemoryTransaksiRepository());
        PegawaiRepository pe=new InMemoryPegawaiRepository();
        ShiftRepository sh=new InMemoryShiftRepository();
        AbsensiService as=new AbsensiService(new InMemoryAbsensiRepository(),sh,pe);
        Produk p;
        Fixture(){ps.tambahProduk(1,"Kopi",10000,5);p=ps.cariProdukWajib(1);pe.simpan(new Pegawai("P1","Demo","demo123","0",new ArrayList<>()));new ShiftService(sh,pe).tambahShift("S1","P1",TIME.toLocalDate(),LocalTime.of(7,0),LocalTime.of(16,0));}
    }
    static void eq(Object expected,Object actual){if(!Objects.equals(expected,actual))throw new AssertionError("expected="+expected+", actual="+actual);}
    static void fail(Class<? extends Throwable> type,Runnable action){try{action.run();}catch(Throwable t){if(type.isInstance(t))return;throw new AssertionError("wrong exception",t);}throw new AssertionError("expected exception "+type.getSimpleName());}
    public static void stokPas(){var f=new Fixture(); var t=f.ts.buatTransaksi("T1",Map.of(1,5)); eq(50000.0,t.getTotal()); eq(0,f.p.getStok()); eq(1,f.ts.riwayatTransaksi().size());}
    public static void jumlahSatu(){var f=new Fixture(); var t=f.ts.buatTransaksi("T1",Map.of(1,1)); eq(10000.0,t.getTotal()); eq(4,f.p.getStok());}
    public static void jumlahNol(){var f=new Fixture(); fail(IllegalArgumentException.class,()->f.ts.buatTransaksi("T1",Map.of(1,0))); eq(5,f.p.getStok());}
    public static void jumlahNegatif(){var f=new Fixture(); fail(IllegalArgumentException.class,()->f.ts.buatTransaksi("T1",Map.of(1,-1))); eq(5,f.p.getStok());}
    public static void stokKurang(){var f=new Fixture(); fail(IllegalArgumentException.class,()->f.ts.buatTransaksi("T1",Map.of(1,6))); eq(5,f.p.getStok()); eq(0,f.ts.riwayatTransaksi().size());}
    public static void produkHilang(){var f=new Fixture(); fail(IllegalArgumentException.class,()->f.ts.buatTransaksi("T1",Map.of(99,1))); eq(5,f.p.getStok());}
    public static void keranjangKosong(){var f=new Fixture(); fail(IllegalArgumentException.class,()->f.ts.buatTransaksi("T1",Map.of())); eq(0,f.ts.riwayatTransaksi().size());}
    public static void idGanda(){var f=new Fixture(); f.ts.buatTransaksi("T1",Map.of(1,1)); fail(IllegalArgumentException.class,()->f.ts.buatTransaksi("T1",Map.of(1,1))); eq(4,f.p.getStok()); eq(1,f.ts.riwayatTransaksi().size());}
    public static void hargaNaN(){var f=new Fixture(); fail(IllegalArgumentException.class,()->f.ps.tambahProduk(2,"Teh",Double.NaN,5)); eq(1,f.ps.daftarProduk().size());}
    public static void checkInOut(){var f=new Fixture(); var a=f.as.checkIn("P1",TIME); f.as.checkOut("P1",TIME.plusHours(2)); eq(120L,a.durasiMenit()); eq(false,a.isOpen());}
    public static void absensiGanda(){var f=new Fixture(); f.as.checkIn("P1",TIME); fail(IllegalStateException.class,()->f.as.checkIn("P1",TIME.plusMinutes(1))); eq(1,f.as.semuaAbsensi().size());}
    public static void tanpaShift(){var f=new Fixture(); fail(IllegalStateException.class,()->f.as.checkIn("P1",TIME.plusDays(1))); eq(0,f.as.semuaAbsensi().size());}
    public static void checkoutTanpaMasuk(){var f=new Fixture(); fail(IllegalStateException.class,()->f.as.checkOut("P1",TIME)); eq(0,f.as.semuaAbsensi().size());}
    public static void checkoutLebihAwal(){var f=new Fixture(); var a=f.as.checkIn("P1",TIME); fail(IllegalArgumentException.class,()->f.as.checkOut("P1",TIME.minusMinutes(1))); eq(true,a.isOpen());}
    public static void unitStok(){var p=new Produk(1,"Kopi",10000,2); eq(true,p.updateStok(-2)); eq(0,p.getStok()); eq(false,p.updateStok(-1)); eq(0,p.getStok());}
    public static void unitDurasi(){var a=new Absensi("P1",TIME); a.checkOut(TIME.plusMinutes(60)); eq(60L,a.durasiMenit()); eq(false,a.isOpen());}
    public static void unitDetail(){var p=new Produk(1,"Kopi",10000,5); var t=new Transaksi("T1",TIME); eq(true,t.tambahItem(p,2)); eq(20000.0,t.hitungTotal()); eq("Kopi x2",t.getRingkasanItem());}
    public static void main(String[] args){int ok=0; for(String n:List.of("stokPas","jumlahSatu","jumlahNol","jumlahNegatif","stokKurang","produkHilang","keranjangKosong","idGanda","hargaNaN","checkInOut","absensiGanda","tanpaShift","checkoutTanpaMasuk","checkoutLebihAwal","unitStok","unitDurasi","unitDetail")){try{SkenarioUji.class.getMethod(n).invoke(null);System.out.println("PASS "+n);ok++;}catch(Exception e){System.out.println("FAIL "+n);e.getCause().printStackTrace(System.out);}}System.out.println("RESULT "+ok+"/17");if(ok!=17)System.exit(1);}
}
