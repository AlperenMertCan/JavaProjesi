package model;

// Bir öğrencinin bir kulüpteki üyeliği
public class KulupUyesi extends Ogrenci implements Onaylanabilir, BildirimGonderilebilir {

    // Üyenin öğrenci bilgilerini üst sınıfa iletir
    public KulupUyesi(String ogrenciNo, String ad, String soyad, String eposta, String telefon,
                      String bolum, byte sinif, float notOrtalamasi) {
        super(ogrenciNo, ad, soyad, eposta, telefon, bolum, sinif, notOrtalamasi);
    }

    // Üyelik başvurusunu onaylar
    @Override
    public void onayla() {
    }

    // Üyelik başvurusunu reddeder
    @Override
    public void reddet() {
    }

    // Başvurunun onay bekleyip beklemediğini döndürür
    @Override
    public boolean onayBekliyorMu() {
        return false;
    }

    // Üyeye bildirim gönderir
    @Override
    public void bildirimGonder(String mesaj) {
    }

    // Üyenin iletişim bilgisini döndürür
    @Override
    public String iletisimBilgisi() {
        return null;
    }

    // Üyenin bildirim alıp alamayacağını döndürür
    @Override
    public boolean bildirimAlabilirMi() {
        return false;
    }
}
