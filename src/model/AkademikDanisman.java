package model;

// Kulübün akademik danışmanı
public class AkademikDanisman extends Kisi implements BildirimGonderilebilir {

    // Danışmana bildirim gönderir
    @Override
    public void bildirimGonder(String mesaj) {
    }

    // Danışmanın iletişim bilgisini döndürür
    @Override
    public String iletisimBilgisi() {
        return null;
    }

    // Danışmanın bildirim alıp alamayacağını döndürür
    @Override
    public boolean bildirimAlabilirMi() {
        return false;
    }
}
