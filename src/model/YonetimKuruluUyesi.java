package model;

import exception.GecersizBilgiException;
import java.time.LocalDate;
import util.GirdiKontrol;

// Yönetim kurulunda görevli kulüp üyesi
public class YonetimKuruluUyesi extends KulupUyesi {

    public static final short MAKS_GOREV_SURESI = 24;
    private static final int UYARI_GUNU = 30;

    private String gorev;
    private LocalDate baslangicTarihi;
    private short gorevSuresiAy;
    private boolean imzaYetkisi;

    // Kulüp üyesinin bilgilerinden yönetim kurulu üyesi oluşturur
    public YonetimKuruluUyesi(KulupUyesi uye, UyelikRolu rol, String gorev, LocalDate baslangicTarihi,
                              short gorevSuresiAy, boolean imzaYetkisi) {
        super(uye, uye.getKulupNo(), rol, uye.getDurum(), uye.getKayitTarihi());
        setGorev(gorev);
        setBaslangicTarihi(baslangicTarihi);
        setGorevSuresiAy(gorevSuresiAy);
        setImzaYetkisi(imzaYetkisi);
    }

    // Kişinin türünü rolüne göre döndürür
    @Override
    public String kisiTuru() {
        return getRol() == UyelikRolu.BASKAN ? "Kulüp başkanı" : "Yönetim kurulu üyesi";
    }

    // Üyenin yetkisine yönetim yetkisini ekler
    @Override
    public String yetkiAciklamasi() {
        String yetki = super.yetkiAciklamasi() + " Kulübü yönetir.";
        return imzaYetkisi ? yetki + " İmza yetkisi var." : yetki;
    }

    // Kısa bilgiye görevi ekler
    @Override
    protected String bilgiSatiri() {
        return super.bilgiSatiri() + " - " + gorev;
    }

    // Görevin biteceği tarihi hesaplar
    public LocalDate bitisTarihi() {
        return baslangicTarihi.plusMonths(gorevSuresiAy);
    }

    // Görevin bitmesine 30 gün veya daha az kaldıysa true döndürür
    public boolean gorevSuresiDoluyorMu() {
        LocalDate uyariTarihi = bitisTarihi().minusDays(UYARI_GUNU);
        return !LocalDate.now().isBefore(uyariTarihi);
    }

    // Görev süresini yıl ve ay olarak yazar
    public String sureYazisi() {
        int yil = gorevSuresiAy / 12;
        int ay = gorevSuresiAy % 12;
        if (yil == 0) {
            return ay + " ay";
        } else if (ay == 0) {
            return yil + " yıl";
        } else {
            return yil + " yıl " + ay + " ay";
        }
    }

    // Yönetim kurulu üyesinin rolü normal üye olamaz
    @Override
    public void setRol(UyelikRolu rol) {
        if (rol == UyelikRolu.UYE) {
            throw new GecersizBilgiException("Yönetim kurulu üyesinin rolü UYE olamaz.");
        }
        super.setRol(rol);
    }

    // Üyenin görevini döndürür
    public String getGorev() {
        return gorev;
    }

    // Görevi 2-40 karakter ise değiştirir
    public void setGorev(String gorev) {
        metinKontrol(gorev, "Görev", 2, 40);
        this.gorev = gorev.trim();
    }

    // Görevin başlangıç tarihini döndürür
    public LocalDate getBaslangicTarihi() {
        return baslangicTarihi;
    }

    // Başlangıç tarihi boş değilse değiştirir
    public void setBaslangicTarihi(LocalDate baslangicTarihi) {
        if (baslangicTarihi == null) {
            throw new GecersizBilgiException("Görev başlangıç tarihi boş olamaz.");
        }
        this.baslangicTarihi = baslangicTarihi;
    }

    // Görev süresini ay olarak döndürür
    public short getGorevSuresiAy() {
        return gorevSuresiAy;
    }

    // Görev süresi 1-24 ay arasındaysa değiştirir
    public void setGorevSuresiAy(short gorevSuresiAy) {
        if (gorevSuresiAy < 1 || gorevSuresiAy > MAKS_GOREV_SURESI) {
            throw new GecersizBilgiException("Görev süresi 1-" + MAKS_GOREV_SURESI + " ay arasında olmalı.");
        }
        this.gorevSuresiAy = gorevSuresiAy;
    }

    // Üyenin imza yetkisi olup olmadığını döndürür
    public boolean isImzaYetkisi() {
        return imzaYetkisi;
    }

    // İmza yetkisini değiştirir
    public void setImzaYetkisi(boolean imzaYetkisi) {
        this.imzaYetkisi = imzaYetkisi;
    }

    // Yönetim kurulu üyesinin bilgilerini metne çevirir
    @Override
    public String toString() {
        return super.toString() + ", görev süresi: " + sureYazisi()
                + ", bitiş: " + bitisTarihi().format(GirdiKontrol.GUN_BICIMI);
    }
}
