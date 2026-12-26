package model;

// Bir öğrencinin bir kulüpteki üyeliği
public class KulupUyesi extends Ogrenci implements Onaylanabilir, BildirimGonderilebilir {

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
