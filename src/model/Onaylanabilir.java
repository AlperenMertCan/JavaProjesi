package model;

// Onaylanıp reddedilebilen kayıtlar için interface
public interface Onaylanabilir {

    // Kaydı onaylar
    void onayla();

    // Kaydı reddeder
    void reddet();

    // Kaydın hâlâ onay bekleyip beklemediğini döndürür
    boolean onayBekliyorMu();
}
