package model;

import exception.GecersizBilgiException;
import util.GirdiKontrol;

// Üniversite öğrencisi
public class Ogrenci extends Kisi {

    private final String ogrenciNo;
    private String bolum;
    private byte sinif;
    private float notOrtalamasi;

    // Öğrenci bilgilerini kontrol ederek atar
    public Ogrenci(String ogrenciNo, String ad, String soyad, String eposta, String telefon,
                   String bolum, byte sinif, float notOrtalamasi) {
        super(ad, soyad, eposta, telefon);
        metinKontrol(ogrenciNo, "Öğrenci no", 1, 15);
        rakamKontrol(ogrenciNo, "Öğrenci no");
        this.ogrenciNo = ogrenciNo.trim();
        setBolum(bolum);
        setSinif(sinif);
        setNotOrtalamasi(notOrtalamasi);
    }

    // Kişinin türünü döndürür
    @Override
    public String kisiTuru() {
        return "Öğrenci";
    }

    // Öğrencinin yetkisini döndürür
    @Override
    public String yetkiAciklamasi() {
        return "Kulüplere üyelik başvurusu yapabilir.";
    }

    // Kısa bilgiye öğrenci numarasını ekler
    @Override
    protected String bilgiSatiri() {
        return super.bilgiSatiri() + " (" + ogrenciNo + ")";
    }

    // Öğrenci numarasını döndürür
    public String getOgrenciNo() {
        return ogrenciNo;
    }

    // Öğrencinin bölümünü döndürür
    public String getBolum() {
        return bolum;
    }

    // Bölümü 2-50 karakter ise değiştirir
    public void setBolum(String bolum) {
        metinKontrol(bolum, "Bölüm", 2, 50);
        this.bolum = bolum.trim();
    }

    // Öğrencinin sınıfını döndürür
    public byte getSinif() {
        return sinif;
    }

    // Sınıf 1-6 arasındaysa değiştirir
    public void setSinif(byte sinif) {
        if (sinif < 1 || sinif > 6) {
            throw new GecersizBilgiException("Sınıf 1-6 arasında olmalı.");
        }
        this.sinif = sinif;
    }

    // Öğrencinin not ortalamasını döndürür
    public float getNotOrtalamasi() {
        return notOrtalamasi;
    }

    // Not ortalaması 0-4 arasındaysa değiştirir
    public void setNotOrtalamasi(float notOrtalamasi) {
        if (Float.isNaN(notOrtalamasi) || notOrtalamasi < 0 || notOrtalamasi > 4) {
            throw new GecersizBilgiException("Not ortalaması 0-4 arasında olmalı.");
        }
        this.notOrtalamasi = notOrtalamasi;
    }

    // Aynı numaraya sahip öğrencileri eşit sayar
    @Override
    public boolean equals(Object nesne) {
        if (this == nesne) {
            return true;
        }
        if (!(nesne instanceof Ogrenci)) {
            return false;
        }
        Ogrenci diger = (Ogrenci) nesne;
        return ogrenciNo.equals(diger.ogrenciNo);
    }

    // equals ile uyumlu olarak numaradan hash üretir
    @Override
    public int hashCode() {
        return ogrenciNo.hashCode();
    }

    // Öğrenci bilgilerini metne çevirir
    @Override
    public String toString() {
        return super.toString() + ", " + bolum + ", " + sinif + ". sınıf, ortalama: "
                + String.format(GirdiKontrol.TURKCE, "%.2f", notOrtalamasi);
    }
}
