package model;

import exception.GecersizBilgiException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import util.GirdiKontrol;

// Bir öğrencinin bir kulüpteki üyeliği
public class KulupUyesi extends Ogrenci implements Onaylanabilir, BildirimGonderilebilir {

    private final int kulupNo;
    private UyelikRolu rol;
    private BasvuruDurumu durum;
    private LocalDate kayitTarihi;

    // Yeni üyelik başvurusu oluşturur
    public KulupUyesi(Ogrenci ogrenci, int kulupNo) {
        this(ogrenci, kulupNo, UyelikRolu.UYE, BasvuruDurumu.BEKLEMEDE, LocalDate.now());
    }

    // Bütün bilgileri belli olan üyeliği oluşturur
    public KulupUyesi(Ogrenci ogrenci, int kulupNo, UyelikRolu rol, BasvuruDurumu durum, LocalDate kayitTarihi) {
        super(ogrenci.getOgrenciNo(), ogrenci.getAd(), ogrenci.getSoyad(), ogrenci.getEposta(),
                ogrenci.getTelefon(), ogrenci.getBolum(), ogrenci.getSinif(), ogrenci.getNotOrtalamasi());
        this.kulupNo = kulupNo;
        setRol(rol);
        setDurum(durum);
        setKayitTarihi(kayitTarihi);
    }

    // Kişinin türünü döndürür
    @Override
    public String kisiTuru() {
        return "Kulüp üyesi";
    }

    // Üyenin yetkisini döndürür
    @Override
    public String yetkiAciklamasi() {
        return "Kulüp etkinliklerine katılabilir.";
    }

    // Bekleyen başvuruyu onaylar
    @Override
    public void onayla() {
        beklemedeKontrol();
        durum = BasvuruDurumu.ONAYLANDI;
    }

    // Bekleyen başvuruyu reddeder
    @Override
    public void reddet() {
        beklemedeKontrol();
        durum = BasvuruDurumu.REDDEDILDI;
    }

    // Başvurunun onay bekleyip beklemediğini döndürür
    @Override
    public boolean onayBekliyorMu() {
        return durum == BasvuruDurumu.BEKLEMEDE;
    }

    // Sonuçlanmış başvurunun yeniden değiştirilmesini engeller
    private void beklemedeKontrol() {
        if (!onayBekliyorMu()) {
            throw new GecersizBilgiException("Bu başvuru zaten sonuçlanmış.");
        }
    }

    // Üyeye varsayılan başlıkla bildirim gönderir
    @Override
    public void bildirimGonder(String mesaj) {
        bildirimGonder("Bildirim", mesaj);
    }

    // Üyeye verilen başlıkla bildirim gönderir
    public void bildirimGonder(String baslik, String mesaj) {
        if (!bildirimAlabilirMi()) {
            throw new GecersizBilgiException(getTamAd() + " onaylı üye olmadığı için bildirim alamaz.");
        }
        System.out.println(baslik + " -> " + iletisimBilgisi() + ": " + mesaj);
    }

    // Üyenin iletişim bilgisini döndürür
    @Override
    public String iletisimBilgisi() {
        return getTamAd() + " <" + getEposta() + ">";
    }

    // Yalnızca onaylı üyeler bildirim alabilir
    @Override
    public boolean bildirimAlabilirMi() {
        return durum == BasvuruDurumu.ONAYLANDI;
    }

    // Kayıttan bugüne geçen gün sayısını hesaplar
    public long uyelikGunu() {
        return ChronoUnit.DAYS.between(kayitTarihi, LocalDate.now());
    }

    // Üyeliğin ait olduğu kulübün numarasını döndürür
    public int getKulupNo() {
        return kulupNo;
    }

    // Üyenin rolünü döndürür
    public UyelikRolu getRol() {
        return rol;
    }

    // Rol boş değilse değiştirir
    public void setRol(UyelikRolu rol) {
        if (rol == null) {
            throw new GecersizBilgiException("Rol boş olamaz.");
        }
        this.rol = rol;
    }

    // Başvurunun durumunu döndürür
    public BasvuruDurumu getDurum() {
        return durum;
    }

    // Durum boş değilse değiştirir
    public void setDurum(BasvuruDurumu durum) {
        if (durum == null) {
            throw new GecersizBilgiException("Başvuru durumu boş olamaz.");
        }
        this.durum = durum;
    }

    // Kayıt tarihini döndürür
    public LocalDate getKayitTarihi() {
        return kayitTarihi;
    }

    // Kayıt tarihi gelecekte değilse değiştirir
    public void setKayitTarihi(LocalDate kayitTarihi) {
        if (kayitTarihi == null || kayitTarihi.isAfter(LocalDate.now())) {
            throw new GecersizBilgiException("Kayıt tarihi boş veya gelecekte olamaz.");
        }
        this.kayitTarihi = kayitTarihi;
    }

    // Üyelik bilgilerini metne çevirir
    @Override
    public String toString() {
        return super.toString() + " | " + durum + ", kayıt: " + kayitTarihi.format(GirdiKontrol.GUN_BICIMI);
    }
}
