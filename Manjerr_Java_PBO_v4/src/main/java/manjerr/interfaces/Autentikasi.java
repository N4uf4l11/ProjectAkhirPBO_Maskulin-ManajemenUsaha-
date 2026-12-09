package manjerr.interfaces;

/** Interface: kontrak autentikasi untuk semua pengguna. */
public interface Autentikasi {
    boolean login(String idInput, String passwordInput);
    void logout();
}
