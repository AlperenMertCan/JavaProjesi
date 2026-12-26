package model;

import exception.GecersizBilgiException;
import java.time.LocalDateTime;

// Seminer ve konferans gibi akademik etkinlikler
public class AkademikEtkinlik extends Etkinlik {

    public static final int MAKS_SURE = 600;

    private String konusmaci;
    private String konu;
    private int sureDakika;
    private boolean sertifikali;

    // Yeni akademik etkinlik oluşturur
    public AkademikEtkinlik(int kulupNo, String ad, String yer, LocalDateTime tarih, int kontenjan,
                            String konusmaci, String konu, int sureDakika, boolean sertifikali) {
        super(kulupNo, ad, yer, tarih, kontenjan);
        setKonusmaci(konusmaci);
        setKonu(konu);
        setSureDakika(sureDakika);
        setSertifikali(sertifikali);
    }

    // Dosyadan okunan akademik etkinliği oluşturur
    public AkademikEtkinlik(int etkinlikNo, int kulupNo, String ad, String yer, LocalDateTime tarih, int kontenjan,
                            String konusmaci, String konu, int sureDakika, boolean sertifikali) {
        super(etkinlikNo, kulupNo, ad, yer, tarih, kontenjan);
        setKonusmaci(konusmaci);
        setKonu(konu);
        setSureDakika(sureDakika);
        setSertifikali(sertifikali);
    }

    // Etkinlik türünün adını döndürür
    @Override
    public String turAdi() {
        return "Akademik";
    }

    // Akademik etkinlik 3 gün önceden hatırlatılır
    @Override
    public int hatirlatmaGunu() {
        return 3;
    }

    // Ortak alanların sonuna akademik etkinliğin alanlarını ekler
    @Override
    public String dosyaSatiri() {
        return ortakSatir() + ";" + konusmaci + ";" + konu + ";" + sureDakika + ";" + sertifikali;
    }

    // Konuşmacıyı döndürür
    public String getKonusmaci() {
        return konusmaci;
    }

    // Konuşmacıyı kontrol ederek değiştirir
    public void setKonusmaci(String konusmaci) {
        if (konusmaci == null || konusmaci.isBlank()) {
            throw new GecersizBilgiException("Konuşmacı adı boş olamaz.");
        }
        this.konusmaci = konusmaci;
    }

    // Konuyu döndürür
    public String getKonu() {
        return konu;
    }

    // Konuyu kontrol ederek değiştirir
    public void setKonu(String konu) {
        if (konu == null || konu.isBlank()) {
            throw new GecersizBilgiException("Konu boş olamaz.");
        }
        this.konu = konu;
    }

    // Süreyi dakika olarak döndürür
    public int getSureDakika() {
        return sureDakika;
    }

    // Süreyi kontrol ederek değiştirir
    public void setSureDakika(int sureDakika) {
        if (sureDakika < 1 || sureDakika > MAKS_SURE) {
            throw new GecersizBilgiException("Süre 1 ile " + MAKS_SURE + " dakika arasında olmalı.");
        }
        this.sureDakika = sureDakika;
    }

    // Sertifika verilip verilmediğini döndürür
    public boolean isSertifikali() {
        return sertifikali;
    }

    // Sertifika durumunu değiştirir
    public void setSertifikali(boolean sertifikali) {
        this.sertifikali = sertifikali;
    }

    // Ortak bilgilere konuşmacı, konu, süre ve sertifika bilgisini ekler
    @Override
    public String toString() {
        return super.toString() + " | Konuşmacı: " + konusmaci + " | Konu: " + konu + " | Süre: "
                + sureDakika / 60 + " sa " + sureDakika % 60 + " dk" + (sertifikali ? " | Sertifikalı" : "");
    }
}
