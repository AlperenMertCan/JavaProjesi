package model;

// Kulübün akademik danışmanı
public class AkademikDanisman extends Kisi implements BildirimGonderilebilir {

    private final String sicilNo;
    private String unvan;
    private String bolum;
    private String odaNo;

    // Danışman bilgilerini kontrol ederek atar
    public AkademikDanisman(String sicilNo, String ad, String soyad, String eposta, String telefon,
                            String unvan, String bolum, String odaNo) {
        super(ad, soyad, eposta, telefon);
        metinKontrol(sicilNo, "Sicil no", 1, 15);
        this.sicilNo = sicilNo.trim();
        setUnvan(unvan);
        setBolum(bolum);
        setOdaNo(odaNo);
    }

    // Kişinin türünü döndürür
    @Override
    public String kisiTuru() {
        return "Akademik danışman";
    }

    // Danışmanın yetkisini döndürür
    @Override
    public String yetkiAciklamasi() {
        return "Kulübe danışmanlık yapar.";
    }

    // Kısa bilgiye unvanı ekler
    @Override
    protected String bilgiSatiri() {
        return super.bilgiSatiri() + " (" + unvan + ")";
    }

    // Danışmana bildirim gönderir
    @Override
    public void bildirimGonder(String mesaj) {
        System.out.println("Bildirim -> " + iletisimBilgisi() + ": " + mesaj);
    }

    // Danışmanın iletişim bilgisini döndürür
    @Override
    public String iletisimBilgisi() {
        return unvan + " " + getTamAd() + " <" + getEposta() + ">";
    }

    // Danışman her zaman bildirim alabilir
    @Override
    public boolean bildirimAlabilirMi() {
        return true;
    }

    // Danışmanın sicil numarasını döndürür
    public String getSicilNo() {
        return sicilNo;
    }

    // Danışmanın unvanını döndürür
    public String getUnvan() {
        return unvan;
    }

    // Unvanı 2-30 karakter ise değiştirir
    public void setUnvan(String unvan) {
        metinKontrol(unvan, "Unvan", 2, 30);
        this.unvan = unvan.trim();
    }

    // Danışmanın bölümünü döndürür
    public String getBolum() {
        return bolum;
    }

    // Bölümü 2-50 karakter ise değiştirir
    public void setBolum(String bolum) {
        metinKontrol(bolum, "Bölüm", 2, 50);
        this.bolum = bolum.trim();
    }

    // Danışmanın oda numarasını döndürür
    public String getOdaNo() {
        return odaNo;
    }

    // Oda numarasını 1-10 karakter ise değiştirir
    public void setOdaNo(String odaNo) {
        metinKontrol(odaNo, "Oda no", 1, 10);
        this.odaNo = odaNo.trim();
    }

    // Danışman bilgilerini metne çevirir
    @Override
    public String toString() {
        return super.toString() + ", " + bolum + ", oda: " + odaNo;
    }
}
