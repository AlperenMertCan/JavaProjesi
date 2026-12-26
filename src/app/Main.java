package app;

import java.io.IOException;
import service.EtkinlikService;
import service.KulupService;
import service.SistemYoneticisi;
import thread.HatirlatmaTask;
import thread.OtomatikKayitThread;
import util.DosyaIslemleri;

// Programı başlatan sınıf
public class Main {

    // Verileri yükler, thread'leri başlatır ve menüyü açar
    public static void main(String[] args) {
        SistemYoneticisi sistem = SistemYoneticisi.getInstance();
        KulupService kulupService = sistem.getKulupService();
        EtkinlikService etkinlikService = sistem.getEtkinlikService();

        try {
            DosyaIslemleri.tumunuYukle(kulupService, etkinlikService);
        } catch (IOException e) {
            // Devam edilirse çıkıştaki kayıt, dosyaları boş veriyle ezer
            System.out.println("Veriler okunamadı, program kapatılıyor: " + e.getMessage());
            return;
        }

        Thread kayitThread = new OtomatikKayitThread(kulupService, etkinlikService);
        Thread hatirlatmaThread = new Thread(new HatirlatmaTask(etkinlikService));
        kayitThread.start();
        hatirlatmaThread.start();

        try {
            new Menu().baslat();
        } catch (Exception e) {
            System.out.println("Beklenmeyen hata: " + e);
        } finally {
            threadleriBitir(kayitThread, hatirlatmaThread);
            kaydet(kulupService, etkinlikService);
        }
    }

    // Thread'leri uyandırıp bitmelerini bekler
    private static void threadleriBitir(Thread kayitThread, Thread hatirlatmaThread) {
        kayitThread.interrupt();
        hatirlatmaThread.interrupt();
        try {
            kayitThread.join();
            hatirlatmaThread.join();
        } catch (InterruptedException e) {
            System.out.println("Thread'ler beklenirken program kesildi.");
        }
    }

    // Bütün verileri son kez kaydeder
    private static void kaydet(KulupService kulupService, EtkinlikService etkinlikService) {
        try {
            DosyaIslemleri.tumunuKaydet(kulupService, etkinlikService);
            System.out.println("Veriler kaydedildi.");
        } catch (IOException e) {
            System.out.println("Veriler kaydedilemedi: " + e.getMessage());
        }
    }
}
