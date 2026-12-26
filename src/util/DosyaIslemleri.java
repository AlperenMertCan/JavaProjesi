package util;

import exception.GecersizBilgiException;
import exception.KontenjanDoluException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import service.EtkinlikService;
import service.KulupService;

// Verileri dosyaya yazan ve dosyadan okuyan yardımcı sınıf
public final class DosyaIslemleri {

    private static final String KLASOR = "veri";
    private static final String KULUP_DOSYASI = KLASOR + File.separator + "kulup.txt";
    private static final String ETKINLIK_DOSYASI = KLASOR + File.separator + "etkinlik.txt";
    private static final String BUTCE_DOSYASI = KLASOR + File.separator + "butce.txt";

    // Bu sınıftan nesne oluşturulmasını engeller
    private DosyaIslemleri() {
    }

    // Bütün dosyaları yükler; etkinlikler kulüplere bağlı olduğu için önce kulüpler okunur
    public static void tumunuYukle(KulupService kulupService, EtkinlikService etkinlikService) throws IOException {
        satirlariYukle(KULUP_DOSYASI, satirlariOku(KULUP_DOSYASI), kulupService, etkinlikService);
        satirlariYukle(ETKINLIK_DOSYASI, satirlariOku(ETKINLIK_DOSYASI), kulupService, etkinlikService);
        satirlariYukle(BUTCE_DOSYASI, satirlariTara(BUTCE_DOSYASI), kulupService, etkinlikService);
    }

    // Bütün verileri kaydeder; synchronized, çünkü iki thread aynı anda aynı dosyaya yazmamalı
    public static synchronized void tumunuKaydet(KulupService kulupService, EtkinlikService etkinlikService)
            throws IOException {
        satirlariYaz(KULUP_DOSYASI, kulupService.kayitSatirlari());
        satirlariYaz(ETKINLIK_DOSYASI, etkinlikService.etkinlikSatirlari());
        satirlariYaz(BUTCE_DOSYASI, etkinlikService.butceSatirlari());
    }

    // Satırları ilgili servise yükler, bozuk satırı atlar ve dosyanın yedeğini alır
    private static void satirlariYukle(String yol, List<String> satirlar, KulupService kulupService,
                                       EtkinlikService etkinlikService) throws IOException {
        boolean atlananVar = false;
        for (String satir : satirlar) {
            try {
                if (yol.equals(KULUP_DOSYASI)) {
                    kulupService.satirYukle(satir);
                } else if (yol.equals(ETKINLIK_DOSYASI)) {
                    etkinlikService.etkinlikYukle(satir);
                } else {
                    etkinlikService.butceYukle(satir);
                }
            } catch (GecersizBilgiException | KontenjanDoluException e) {
                atlananVar = true;
                System.out.println("Uyarı: " + yol + " içinde geçersiz satır atlandı: " + satir
                        + " (" + e.getMessage() + ")");
            } catch (RuntimeException e) {
                atlananVar = true;
                System.out.println("Uyarı: " + yol + " içinde bozuk satır atlandı: " + satir);
            }
        }
        if (atlananVar) {
            // Sonraki kayıt dosyayı baştan yazar, atlanan satırlar yedekte kalsın
            Files.copy(Path.of(yol), Path.of(yol + ".yedek"), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Dosyanın eski hali saklandı: " + yol + ".yedek");
        }
    }

    // Satırları dosyaya yazar, dosyanın eski içeriği silinir
    private static void satirlariYaz(String yol, List<String> satirlar) throws IOException {
        new File(KLASOR).mkdirs();
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(yol, StandardCharsets.UTF_8))) {
            for (String satir : satirlar) {
                yazici.write(satir);
                yazici.newLine();
            }
        }
    }

    // Dosyayı BufferedReader ile okur, dosya yoksa boş liste döndürür
    private static List<String> satirlariOku(String yol) throws IOException {
        List<String> satirlar = new ArrayList<>();
        if (!new File(yol).exists()) {
            return satirlar;
        }
        try (BufferedReader okuyucu = new BufferedReader(new FileReader(yol, StandardCharsets.UTF_8))) {
            String satir = okuyucu.readLine();
            while (satir != null) {
                if (!satir.isBlank()) {
                    satirlar.add(satir);
                }
                satir = okuyucu.readLine();
            }
        }
        return satirlar;
    }

    // Dosyayı Scanner ile okur, dosya yoksa boş liste döndürür
    private static List<String> satirlariTara(String yol) throws IOException {
        List<String> satirlar = new ArrayList<>();
        File dosya = new File(yol);
        if (!dosya.exists()) {
            return satirlar;
        }
        try (Scanner tarayici = new Scanner(dosya, StandardCharsets.UTF_8)) {
            while (tarayici.hasNextLine()) {
                String satir = tarayici.nextLine();
                if (!satir.isBlank()) {
                    satirlar.add(satir);
                }
            }
            // Scanner okuma hatasını kendisi fırlatmaz, sorulması gerekir
            if (tarayici.ioException() != null) {
                throw tarayici.ioException();
            }
        }
        return satirlar;
    }
}
