package model;

import exception.GecersizBilgiException;
import java.time.LocalDate;
import util.GirdiKontrol;

// Kulüp bütçesindeki tek bir gelir ya da gider kaydı
public class Butce implements Raporlanabilir {

    public static final char GELIR = '+';
    public static final char GIDER = '-';

    private static int sonNo = 0;

    private final int kayitNo;
    private final int kulupNo;
    private char tur;
    private double tutar;
    private String aciklama;
    private LocalDate tarih;

    // Bugünün tarihiyle yeni kayıt oluşturur, numarayı otomatik verir
    public Butce(int kulupNo, char tur, double tutar, String aciklama) {
        this(sonNo + 1, kulupNo, tur, tutar, aciklama, LocalDate.now());
    }

    // Dosyadan okunan kaydı bütün alanlarıyla oluşturur
    public Butce(int kayitNo, int kulupNo, char tur, double tutar, String aciklama, LocalDate tarih) {
        this.kayitNo = kayitNo;
        this.kulupNo = kulupNo;
        setTur(tur);
        setTutar(tutar);
        setAciklama(aciklama);
        setTarih(tarih);
        sonNo = Math.max(sonNo, kayitNo);
    }

    // Gelirde tutarı, giderde tutarın negatifini döndürür
    public double isaretliTutar() {
        return tur == GELIR ? tutar : -tutar;
    }

    // Kaydı dosyaya yazılacak satıra çevirir
    public String dosyaSatiri() {
        return kayitNo + ";" + kulupNo + ";" + tur + ";" + tutar + ";" + aciklama + ";" + tarih;
    }

    // Rapor başlığını döndürür
    @Override
    public String raporBasligi() {
        return (tur == GELIR ? "Gelir: " : "Gider: ") + aciklama;
    }

    // İşaretli tutarı rapor için döndürür
    @Override
    public String raporDetayi() {
        return String.format(GirdiKontrol.TURKCE, "%+.2f TL", isaretliTutar());
    }

    // Kayıt tarihini rapor için döndürür
    @Override
    public LocalDate raporTarihi() {
        return tarih;
    }

    // Kayıt numarasını döndürür
    public int getKayitNo() {
        return kayitNo;
    }

    // Kaydın ait olduğu kulübün numarasını döndürür
    public int getKulupNo() {
        return kulupNo;
    }

    // Kaydın türünü döndürür
    public char getTur() {
        return tur;
    }

    // Kaydın türünü değiştirir, sadece + ve - kabul eder
    public void setTur(char tur) {
        if (tur != GELIR && tur != GIDER) {
            throw new GecersizBilgiException("Tür + (gelir) veya - (gider) olmalı.");
        }
        this.tur = tur;
    }

    // Tutarı döndürür
    public double getTutar() {
        return tutar;
    }

    // Tutarı kontrol ederek değiştirir
    public void setTutar(double tutar) {
        if (tutar <= 0 || Double.isNaN(tutar) || Double.isInfinite(tutar)) {
            throw new GecersizBilgiException("Tutar 0'dan büyük bir sayı olmalı.");
        }
        this.tutar = tutar;
    }

    // Açıklamayı döndürür
    public String getAciklama() {
        return aciklama;
    }

    // Açıklamayı kontrol ederek değiştirir
    public void setAciklama(String aciklama) {
        if (aciklama == null || aciklama.isBlank()) {
            throw new GecersizBilgiException("Açıklama boş olamaz.");
        }
        this.aciklama = aciklama;
    }

    // Kayıt tarihini döndürür
    public LocalDate getTarih() {
        return tarih;
    }

    // Kayıt tarihini kontrol ederek değiştirir
    public void setTarih(LocalDate tarih) {
        if (tarih == null) {
            throw new GecersizBilgiException("Kayıt tarihi boş olamaz.");
        }
        this.tarih = tarih;
    }

    // Kaydı ekranda gösterilecek metne çevirir
    @Override
    public String toString() {
        return "[" + kayitNo + "] Kulüp " + kulupNo + " | " + raporBasligi() + " | " + raporDetayi() + " | "
                + tarih.format(GirdiKontrol.GUN_BICIMI);
    }
}
