package thread;

import java.io.IOException;
import service.EtkinlikService;
import service.KulupService;
import util.DosyaIslemleri;

// Verileri belirli aralıklarla kaydeden thread
public class OtomatikKayitThread extends Thread {

    private static final long BEKLEME_MS = 30_000;

    private final KulupService kulupService;
    private final EtkinlikService etkinlikService;

    // Kaydedilecek verileri tutan servisleri alır
    public OtomatikKayitThread(KulupService kulupService, EtkinlikService etkinlikService) {
        this.kulupService = kulupService;
        this.etkinlikService = etkinlikService;
    }

    // interrupt() gelene kadar bekler ve kaydeder
    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(BEKLEME_MS);
                DosyaIslemleri.tumunuKaydet(kulupService, etkinlikService);
            } catch (InterruptedException e) {
                break;
            } catch (IOException e) {
                System.out.println("\nUyarı: Otomatik kayıt yapılamadı: " + e.getMessage());
            }
        }
    }
}
