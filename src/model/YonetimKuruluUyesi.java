package model;

// Yönetim kurulunda görevli kulüp üyesi
public class YonetimKuruluUyesi extends KulupUyesi {

    // Üyenin öğrenci bilgilerini üst sınıfa iletir
    public YonetimKuruluUyesi(String ogrenciNo, String ad, String soyad, String eposta, String telefon,
                      String bolum, byte sinif, float notOrtalamasi) {
        super(ogrenciNo, ad, soyad, eposta, telefon, bolum, sinif, notOrtalamasi);
    }
}
