package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.Scanner;

// Klavye girdilerini okuyan ve kontrol eden yardımcı sınıf
public final class GirdiKontrol {

    // STRICT, 31.02 gibi olmayan tarihlerin kabul edilmesini engeller
    public static final DateTimeFormatter TARIH_BICIMI =
            DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter GUN_BICIMI = DateTimeFormatter.ofPattern("dd.MM.uuuu");

    // Tutarların virgülle yazılması ve I/ı, İ/i harflerinin doğru çevrilmesi için
    public static final Locale TURKCE = Locale.forLanguageTag("tr");

    private static final Scanner TARAYICI = new Scanner(System.in);

    // Bu sınıftan nesne oluşturulmasını engeller
    private GirdiKontrol() {
    }

    // Mesajı yazar ve klavyeden bir satır okur
    private static String satirOku(String mesaj) {
        System.out.print(mesaj);
        return TARAYICI.nextLine().trim();
    }

    // Tam sayı alır, hatalı girişte yeniden sorar
    public static int sayiAl(String mesaj) {
        while (true) {
            try {
                return Integer.parseInt(satirOku(mesaj));
            } catch (NumberFormatException e) {
                System.out.println("Hatalı giriş! Lütfen bir tam sayı girin.");
            }
        }
    }

    // Verilen aralıkta tam sayı alır, aralık dışındaysa yeniden sorar
    public static int sayiAl(String mesaj, int enAz, int enCok) {
        int sayi;
        boolean gecerli;
        do {
            sayi = sayiAl(mesaj);
            gecerli = sayi >= enAz && sayi <= enCok;
            if (!gecerli) {
                System.out.println("Lütfen " + enAz + " ile " + enCok + " arasında bir sayı girin.");
            }
        } while (!gecerli);
        return sayi;
    }

    // Ondalıklı sayı alır, ayırıcı olarak sadece virgül kabul eder
    public static double ondalikAl(String mesaj) {
        while (true) {
            String metin = satirOku(mesaj);
            if (metin.contains(".")) {
                System.out.println("Hatalı giriş! Nokta kullanmayın (örnek: 1500,50).");
                continue;
            }
            try {
                double sayi = Double.parseDouble(metin.replace(',', '.'));
                if (!Double.isNaN(sayi) && !Double.isInfinite(sayi)) {
                    return sayi;
                }
                System.out.println("Hatalı giriş! Sayı çok büyük veya geçersiz.");
            } catch (NumberFormatException e) {
                System.out.println("Hatalı giriş! Lütfen bir sayı girin (örnek: 1500,50).");
            }
        }
    }

    // Boş olmayan metin alır, dosya ayırıcısı olan ; karakterini , yapar
    public static String metinAl(String mesaj) {
        String metin;
        do {
            metin = satirOku(mesaj).replace(';', ',');
            if (metin.isEmpty()) {
                System.out.println("Bu alan boş bırakılamaz.");
            }
        } while (metin.isEmpty());
        return metin;
    }

    // Tarih ve saat alır, hatalı girişte yeniden sorar
    public static LocalDateTime tarihAl(String mesaj) {
        while (true) {
            try {
                return LocalDateTime.parse(satirOku(mesaj), TARIH_BICIMI);
            } catch (DateTimeParseException e) {
                System.out.println("Hatalı tarih! Örnek: 25.12.2026 14:30");
            }
        }
    }
}
