package util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// DosyaIslemleri sınıfının birim testleri, gerçek veri klasörüne dokunmaz
class DosyaIslemleriTest {

    // JUnit her test için geçici klasör açar ve sonunda siler
    @TempDir
    Path klasor;

    // Geçici klasördeki dosyanın yolunu döndürür
    private String yol(String dosyaAdi) {
        return klasor.resolve(dosyaAdi).toString();
    }

    // Yazılan Türkçe satırlar iki okuma yöntemiyle de aynı gelir
    @Test
    void yazVeIkiYontemleOku() throws IOException {
        List<String> satirlar = List.of("1;Şölen;ğüşıöç", "2;İĞÜŞÖÇ;Iğdır");
        DosyaIslemleri.satirlariYaz(yol("deneme.txt"), satirlar);
        assertEquals(satirlar, DosyaIslemleri.satirlariOku(yol("deneme.txt")));
        assertEquals(satirlar, DosyaIslemleri.satirlariTara(yol("deneme.txt")));
    }

    // İkinci yazma eski içeriğin üzerine yazar
    @Test
    void yenidenYazma() throws IOException {
        DosyaIslemleri.satirlariYaz(yol("deneme.txt"), List.of("eski 1", "eski 2"));
        DosyaIslemleri.satirlariYaz(yol("deneme.txt"), List.of("yeni"));
        assertEquals(List.of("yeni"), DosyaIslemleri.satirlariOku(yol("deneme.txt")));
    }

    // Klasör yoksa yazarken oluşturulur
    @Test
    void olmayanKlasoreYazma() throws IOException {
        String yol = klasor.resolve("yeni").resolve("deneme.txt").toString();
        DosyaIslemleri.satirlariYaz(yol, List.of("satır"));
        assertEquals(List.of("satır"), DosyaIslemleri.satirlariTara(yol));
    }

    // Dosya yoksa iki okuma yöntemi de boş liste döndürür
    @Test
    void olmayanDosya() throws IOException {
        assertTrue(DosyaIslemleri.satirlariOku(yol("yok.txt")).isEmpty());
        assertTrue(DosyaIslemleri.satirlariTara(yol("yok.txt")).isEmpty());
    }

    // JSON metninde tırnak ve ters bölü kaçırılır
    @Test
    void jsonKacirma() {
        assertEquals("\"Işık\"", DosyaIslemleri.jsonMetni("Işık"));
        assertEquals("\"\\\"Java\\\" gecesi\"", DosyaIslemleri.jsonMetni("\"Java\" gecesi"));
        assertEquals("\"C:\\\\veri\"", DosyaIslemleri.jsonMetni("C:\\veri"));
        assertEquals("\"\\\\\\\"\"", DosyaIslemleri.jsonMetni("\\\""));
    }

    // JSON dizisinde son nesneden sonra virgül olmaz
    @Test
    void jsonDizisi() {
        assertEquals(List.of("[", "  {},", "  {}", "]"), DosyaIslemleri.jsonDizisi(List.of("{}", "{}")));
        assertEquals(List.of("[", "]"), DosyaIslemleri.jsonDizisi(List.of()));
    }
}
