package service;

// Servisleri tek noktada tutan Singleton sınıf
public class SistemYoneticisi {

    private static SistemYoneticisi ornek;

    private final KulupService kulupService;
    // private final EtkinlikService etkinlikService;

    // Dışarıdan nesne oluşturulmasını engeller
    private SistemYoneticisi() {
        kulupService = new KulupService();
        // etkinlikService = new EtkinlikService(kulupService);
    }

    // Sınıfın tek nesnesini döndürür
    public static synchronized SistemYoneticisi getInstance() {
        if (ornek == null) {
            ornek = new SistemYoneticisi();
        }
        return ornek;
    }

    // Kulüp servisini döndürür
    public KulupService getKulupService() {
        return kulupService;
    }

    // Etkinlik servisini döndürür
    // public EtkinlikService getEtkinlikService() {
    //     return etkinlikService;
    // }
}
