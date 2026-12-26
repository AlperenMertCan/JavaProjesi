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

    // Verilen aralıkta ondalıklı sayı alır, aralık dışındaysa yeniden sorar
    public static double ondalikAl(String mesaj, double enAz, double enCok) {
        double sayi = ondalikAl(mesaj);
        while (sayi < enAz || sayi > enCok) {
            System.out.println(String.format(TURKCE, "Lütfen %.2f ile %.2f arasında bir sayı girin.", enAz, enCok));
            sayi = ondalikAl(mesaj);
        }
        return sayi;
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

    // Sadece rakamlardan oluşan metin alır, baştaki 0 kaybolmasın diye String döndürür
    public static String rakamAl(String mesaj, int enAz, int enCok) {
        while (true) {
            String metin = satirOku(mesaj);
            if (metin.matches("[0-9]+") && metin.length() >= enAz && metin.length() <= enCok) {
                return metin;
            }
            System.out.println("Hatalı giriş! " + enAz + "-" + enCok + " rakam girin, başka karakter kullanmayın.");
        }
    }

    // E ya da H girilene kadar sorar, E ise true döndürür
    public static boolean onayAl(String soru) {
        while (true) {
            String cevap = metinAl(soru + " (E/H): ");
            if (cevap.equalsIgnoreCase("E")) {
                return true;
            }
            if (cevap.equalsIgnoreCase("H")) {
                return false;
            }
            System.out.println("Lütfen E ya da H girin.");
        }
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
