package service;

// Etkinlik, katılım ve bütçe işlemleri
public class EtkinlikService {

    private final KulupService kulupService;

    // Kulüp ve öğrenci bilgilerine ulaşmak için kulüp servisini alır
    public EtkinlikService(KulupService kulupService) {
        this.kulupService = kulupService;
    }

    // Etkinlik oluşturma, düzenleme ve iptal menüsü
    public void etkinlikMenusu() {
    }

    // Etkinlik katılımı ve kontenjan menüsü
    public void katilimMenusu() {
    }

    // Kulüp bütçesi menüsü
    public void butceMenusu() {
    }

    // Etkinliklerde arama yapar
    public void etkinlikAra() {
    }

    // Öğrencinin etkinlik katılım geçmişini gösterir
    public void katilimGecmisiGoster() {
    }
}
