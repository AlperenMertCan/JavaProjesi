package model;

import exception.GecersizBilgiException;

// Sistemdeki bütün kişilerin ortak üst sınıfı
public abstract class Kisi {

    private String ad;
    private String soyad;
    private String eposta;
    private String telefon;

    // Ortak kişi bilgilerini kontrol ederek atar
    public Kisi(String ad, String soyad, String eposta, String telefon) {
        setAd(ad);
        setSoyad(soyad);
        setEposta(eposta);
        setTelefon(telefon);
    }

    // Kişinin türünü döndürür
    public abstract String kisiTuru();

    // Kişinin sistemde neler yapabildiğini döndürür
    public abstract String yetkiAciklamasi();

    // Ad ve soyadı birleştirir, alt sınıflar değiştiremez
    public final String getTamAd() {
        return ad + " " + soyad;
    }

    // Alt sınıfların genişlettiği kısa bilgi satırı
    protected String bilgiSatiri() {
        return kisiTuru() + ": " + getTamAd();
    }

    // Metnin boş olmadığını ve uzunluğunun uygun olduğunu kontrol eder
    protected static void metinKontrol(String metin, String alanAdi, int enAz, int enCok) {
        if (metin == null) {
            throw new GecersizBilgiException(alanAdi + " boş olamaz.");
        }
        int uzunluk = metin.trim().length();
        if (uzunluk < enAz || uzunluk > enCok) {
            throw new GecersizBilgiException(alanAdi + " " + enAz + "-" + enCok + " karakter olmalı.");
        }
        if (metin.contains(";")) {
            throw new GecersizBilgiException(alanAdi + " ; karakteri içeremez.");
        }
    }

    // Metnin yalnızca rakamlardan oluştuğunu kontrol eder
    protected static void rakamKontrol(String metin, String alanAdi) {
        String numara = metin.trim();
        for (int i = 0; i < numara.length(); i++) {
            if (!Character.isDigit(numara.charAt(i))) {
                throw new GecersizBilgiException(alanAdi + " yalnızca rakam içermeli.");
            }
        }
    }

    // Kişinin adını döndürür
    public String getAd() {
        return ad;
    }

    // Adı 2-30 karakter ise değiştirir
    public void setAd(String ad) {
        metinKontrol(ad, "Ad", 2, 30);
        this.ad = ad.trim();
    }

    // Kişinin soyadını döndürür
    public String getSoyad() {
        return soyad;
    }

    // Soyadı 2-30 karakter ise değiştirir
    public void setSoyad(String soyad) {
        metinKontrol(soyad, "Soyad", 2, 30);
        this.soyad = soyad.trim();
    }

    // Kişinin e-posta adresini döndürür
    public String getEposta() {
        return eposta;
    }

    // E-posta @ içeriyorsa ve en fazla 50 karakterse değiştirir
    public void setEposta(String eposta) {
        metinKontrol(eposta, "E-posta", 3, 50);
        if (!eposta.contains("@")) {
            throw new GecersizBilgiException("E-posta @ içermeli.");
        }
        this.eposta = eposta.trim();
    }

    // Kişinin telefon numarasını döndürür
    public String getTelefon() {
        return telefon;
    }

    // Telefon 10-11 rakamdan oluşuyorsa değiştirir
    public void setTelefon(String telefon) {
        metinKontrol(telefon, "Telefon", 10, 11);
        rakamKontrol(telefon, "Telefon");
        this.telefon = telefon.trim();
    }

    // Kişi bilgilerini metne çevirir
    @Override
    public String toString() {
        return bilgiSatiri() + ", " + eposta + ", " + telefon;
    }
}
