package manjerr.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Utilitas format uang & tanggal. */
public final class Fmt {
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private Fmt() {}
    public static String rp(double n) { return String.format(Locale.forLanguageTag("id-ID"), "Rp%,.0f", n); }
    public static String dt(LocalDateTime t) { return t == null ? "-" : t.format(DT); }
    public static String jam(LocalDateTime t) { return t == null ? "-" : t.toLocalTime().withSecond(0).withNano(0).toString(); }
    public static String durasi(long menit) { return (menit / 60) + "j " + (menit % 60) + "m"; }
}
