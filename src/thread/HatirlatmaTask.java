package thread;

import java.util.HashSet;
import java.util.Set;
import model.Etkinlik;
import service.EtkinlikService;

// Yaklaşan etkinlikleri belirli aralıklarla hatırlatan görev
public class HatirlatmaTask implements Runnable {

    private static final long BEKLEME_MS = 60_000;

    private final EtkinlikService etkinlikService;
    private final Set<Integer> hatirlatilanlar;

    // Etkinlikleri tutan servisi alır
    public HatirlatmaTask(EtkinlikService etkinlikService) {
        this.etkinlikService = etkinlikService;
        this.hatirlatilanlar = new HashSet<>();
    }

    // interrupt() gelene kadar yaklaşan etkinlikleri kontrol eder
    @Override
    public void run() {
        while (true) {
            hatirlat();
            try {
                Thread.sleep(BEKLEME_MS);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    // Daha önce hatırlatılmamış yaklaşan etkinlikleri yazar
    private void hatirlat() {
        for (Etkinlik etkinlik : etkinlikService.yaklasanEtkinlikler()) {
            // add, numara kümede zaten varsa false döndürür
            if (hatirlatilanlar.add(etkinlik.getEtkinlikNo())) {
                long gun = etkinlik.kacGunKaldi();
                String zaman = gun == 0 ? " etkinliği bugün." : " etkinliğine " + gun + " gün kaldı.";
                System.out.println("\n[Hatırlatma] " + etkinlik.getAd() + zaman);
            }
        }
    }
}
