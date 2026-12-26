package model;

import exception.GecersizBilgiException;
import java.time.LocalDateTime;
import util.GirdiKontrol;

// Konser ve gezi gibi sosyal etkinlikler
public class SosyalEtkinlik extends Etkinlik {

    public static final int MAKS_YAS_SINIRI = 100;

    private String tema;
    private double biletUcreti;
    private byte yasSiniri;
    private boolean ikramli;

    // Yeni sosyal etkinlik oluşturur
    public SosyalEtkinlik(int kulupNo, String ad, String yer, LocalDateTime tarih, int kontenjan,
                          String tema, double biletUcreti, int yasSiniri, boolean ikramli) {
        super(kulupNo, ad, yer, tarih, kontenjan);
        setTema(tema);
        setBiletUcreti(biletUcreti);
        setYasSiniri(yasSiniri);
        setIkramli(ikramli);
    }

    // Dosyadan okunan sosyal etkinliği oluşturur
    public SosyalEtkinlik(int etkinlikNo, int kulupNo, String ad, String yer, LocalDateTime tarih, int kontenjan,
                          String tema, double biletUcreti, int yasSiniri, boolean ikramli) {
        super(etkinlikNo, kulupNo, ad, yer, tarih, kontenjan);
        setTema(tema);
        setBiletUcreti(biletUcreti);
        setYasSiniri(yasSiniri);
        setIkramli(ikramli);
    }

    // Etkinlik türünün adını döndürür
    @Override
    public String turAdi() {
        return "Sosyal";
    }

    // Sosyal etkinlik 1 gün önceden hatırlatılır
    @Override
    public int hatirlatmaGunu() {
        return 1;
    }

    // Ortak alanların sonuna sosyal etkinliğin alanlarını ekler
    @Override
    public String dosyaSatiri() {
        return ortakSatir() + ";" + tema + ";" + biletUcreti + ";" + yasSiniri + ";" + ikramli;
    }

    // Temayı döndürür
    public String getTema() {
        return tema;
    }

    // Temayı kontrol ederek değiştirir
    public void setTema(String tema) {
        if (tema == null || tema.isBlank()) {
            throw new GecersizBilgiException("Tema boş olamaz.");
        }
        this.tema = tema;
    }

    // Bilet ücretini döndürür
    public double getBiletUcreti() {
        return biletUcreti;
    }

    // Bilet ücretini kontrol ederek değiştirir
    public void setBiletUcreti(double biletUcreti) {
        if (biletUcreti < 0 || Double.isNaN(biletUcreti) || Double.isInfinite(biletUcreti)) {
            throw new GecersizBilgiException("Bilet ücreti 0 veya daha büyük bir sayı olmalı.");
        }
        this.biletUcreti = biletUcreti;
    }

    // Yaş sınırını döndürür
    public byte getYasSiniri() {
        return yasSiniri;
    }

    // Yaş sınırını kontrol ederek değiştirir
    public void setYasSiniri(int yasSiniri) {
        if (yasSiniri < 0 || yasSiniri > MAKS_YAS_SINIRI) {
            throw new GecersizBilgiException("Yaş sınırı 0 ile " + MAKS_YAS_SINIRI + " arasında olmalı.");
        }
        this.yasSiniri = (byte) yasSiniri;
    }

    // İkram olup olmadığını döndürür
    public boolean isIkramli() {
        return ikramli;
    }

    // İkram durumunu değiştirir
    public void setIkramli(boolean ikramli) {
        this.ikramli = ikramli;
    }

    // Ortak bilgilere tema, ücret, yaş sınırı ve ikram bilgisini ekler
    @Override
    public String toString() {
        return super.toString() + " | Tema: " + tema + " | Ücret: "
                + String.format(GirdiKontrol.TURKCE, "%.2f TL", biletUcreti) + " | Yaş sınırı: " + yasSiniri + (ikramli ? " | İkramlı" : "");
    }
}
