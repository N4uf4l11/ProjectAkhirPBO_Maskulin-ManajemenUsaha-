package manjerr.model;

import manjerr.interfaces.Autentikasi;

/** Abstract class: induk semua jenis pengguna. Data dibungkus (enkapsulasi). */
public abstract class Pengguna implements Autentikasi {
    private final String id;          // final: tidak boleh berubah
    private String nama;
    private String password;          // private: tidak bisa diakses langsung
    private boolean sedangLogin;
    private boolean aktif = true;

    protected Pengguna(String id, String nama, String password) {
        this.id = id;
        this.nama = nama;
        this.password = password;
    }

    // Getter & setter (enkapsulasi)
    public String getId()   { return id; }
    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) throw new IllegalArgumentException("Nama tidak boleh kosong");
        this.nama = nama.trim();
    }

    /** Pengguna dapat mengubah profilnya sendiri setelah login. Password kosong berarti tidak diubah. */
    public boolean ubahProfil(String namaBaru, String passwordBaru) {
        if (!cekLogin()) return false;
        if (namaBaru == null || namaBaru.trim().isEmpty()) throw new IllegalArgumentException("Nama tidak boleh kosong");
        if (passwordBaru != null && !passwordBaru.isBlank()) {
            if (passwordBaru.length() < 6) throw new IllegalArgumentException("Password minimal 6 karakter");
            this.password = passwordBaru;
        }
        this.nama = namaBaru.trim();
        return true;
    }
    public void setPassword(String passwordBaru) {
        if (passwordBaru != null && passwordBaru.length() >= 6) {
            this.password = passwordBaru;
        } else {
            System.out.println("Password minimal 6 karakter.");
        }
    }
    public boolean isSedangLogin() { return sedangLogin; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    @Override
    public boolean login(String idInput, String passwordInput) {
        if (aktif && id.equals(idInput) && password.equals(passwordInput)) {
            sedangLogin = true;
            System.out.println(getPeran() + " " + nama + " berhasil login.");
            return true;
        }
        System.out.println("Login gagal.");
        return false;
    }

    @Override
    public void logout() {
        sedangLogin = false;
        System.out.println(nama + " telah logout.");
    }

    /** Method abstrak: wajib di-override oleh subclass. */
    public abstract String getPeran();

    /** Guard untuk subclass (protected). */
    protected boolean cekLogin() {
        if (!sedangLogin) System.out.println("Silakan login terlebih dahulu.");
        return sedangLogin;
    }
}
