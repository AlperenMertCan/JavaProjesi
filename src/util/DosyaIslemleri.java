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
import model.Butce;
import model.Etkinlik;
import service.EtkinlikService;
import service.KulupService;

// Verileri dosyaya yazan ve dosyadan okuyan yardımcı sınıf
public final class DosyaIslemleri {

    private static final String KLASOR = "veri";
    private static final String KULUP_DOSYASI = KLASOR + File.separator + "kulup.txt";
    private static final String ETKINLIK_DOSYASI = KLASOR + File.separator + "etkinlik.txt";
    private static final String BUTCE_DOSYASI = KLASOR + File.separator + "butce.txt";
    private static final String ETKINLIK_JSON = KLASOR + File.separator + "etkinlik.json";
    private static final String BUTCE_JSON = KLASOR + File.separator + "butce.json";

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

    // Etkinliklerin ortak bilgilerini ve katılımcılarını JSON dosyasına yazar
    public static void etkinlikleriJsonYaz(List<Etkinlik> etkinlikler) throws IOException {
        List<String> nesneler = new ArrayList<>();
        for (Etkinlik etkinlik : etkinlikler) {
            List<String> katilimcilar = new ArrayList<>();
            for (String ogrenciNo : etkinlik.getKatilimcilar()) {
                katilimcilar.add(jsonMetni(ogrenciNo));
            }
            nesneler.add("{\"etkinlikNo\": " + etkinlik.getEtkinlikNo()
                    + ", \"tur\": " + jsonMetni(etkinlik.turAdi())
                    + ", \"kulupNo\": " + etkinlik.getKulupNo()
                    + ", \"ad\": " + jsonMetni(etkinlik.getAd())
                    + ", \"yer\": " + jsonMetni(etkinlik.getYer())
                    + ", \"tarih\": " + jsonMetni(etkinlik.getTarih().toString())
                    + ", \"kontenjan\": " + etkinlik.getKontenjan()
                    + ", \"iptalEdildi\": " + etkinlik.isIptalEdildi()
                    + ", \"katilimcilar\": [" + String.join(", ", katilimcilar) + "]}");
        }
        satirlariYaz(ETKINLIK_JSON, jsonDizisi(nesneler));
    }

    // Bütçe kayıtlarını JSON dosyasına yazar
    public static void butceyiJsonYaz(List<Butce> kayitlar) throws IOException {
        List<String> nesneler = new ArrayList<>();
        for (Butce kayit : kayitlar) {
            nesneler.add("{\"kayitNo\": " + kayit.getKayitNo()
                    + ", \"kulupNo\": " + kayit.getKulupNo()
                    + ", \"tur\": " + jsonMetni(String.valueOf(kayit.getTur()))
                    + ", \"tutar\": " + kayit.getTutar()
                    + ", \"aciklama\": " + jsonMetni(kayit.getAciklama())
                    + ", \"tarih\": " + jsonMetni(kayit.getTarih().toString()) + "}");
        }
        satirlariYaz(BUTCE_JSON, jsonDizisi(nesneler));
    }

    // Metni tırnak içine alır; önce \ sonra " kaçırılır, yoksa eklenen \ işaretleri de kaçırılırdı
    static String jsonMetni(String metin) {
        String kacirilmis = metin.replace("\\", "\\\\").replace("\"", "\\\"").replace("\t", "\\t");
        return "\"" + kacirilmis + "\"";
    }

    // JSON nesnelerini aralarına virgül koyarak bir dizinin satırlarına çevirir
    static List<String> jsonDizisi(List<String> nesneler) {
        List<String> satirlar = new ArrayList<>();
        satirlar.add("[");
        for (int i = 0; i < nesneler.size(); i++) {
            String virgul = i < nesneler.size() - 1 ? "," : "";
            satirlar.add("  " + nesneler.get(i) + virgul);
        }
        satirlar.add("]");
        return satirlar;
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

    // Satırları dosyaya yazar, klasör yoksa oluşturur; testler de kullandığı için paket içi erişimli
    static void satirlariYaz(String yol, List<String> satirlar) throws IOException {
        new File(yol).getAbsoluteFile().getParentFile().mkdirs();
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(yol, StandardCharsets.UTF_8))) {
            for (String satir : satirlar) {
                yazici.write(satir);
                yazici.newLine();
            }
        }
    }

    // Dosyayı BufferedReader ile okur, dosya yoksa boş liste döndürür
    static List<String> satirlariOku(String yol) throws IOException {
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
    static List<String> satirlariTara(String yol) throws IOException {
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
