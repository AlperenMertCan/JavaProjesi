package util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import exception.GecersizBilgiException;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Depo sınıfının birim testleri
class DepoTest {

    private Depo<String> depo;

    // Her testten önce üç kayıtlı bir depo hazırlar
    @BeforeEach
    void hazirla() {
        depo = new Depo<>();
        depo.ekle("elma");
        depo.ekle("muz");
        depo.ekle("armut");
    }

    // Kayıtlar eklendikleri sırayla durur
    @Test
    void ekleme() {
        assertEquals(3, depo.boyut());
        assertEquals(List.of("elma", "muz", "armut"), depo.hepsi());
    }

    // Boş kayıt kabul edilmez
    @Test
    void bosKayit() {
        assertThrows(GecersizBilgiException.class, () -> depo.ekle(null));
        assertEquals(3, depo.boyut());
    }

    // Dönen liste kopyadır, değişmesi depoyu etkilemez
    @Test
    void listeKopyasi() {
        depo.hepsi().clear();
        assertEquals(3, depo.boyut());
    }

    // Doğal sıralama yeni liste döndürür, asıl liste değişmez
    @Test
    void dogalSiralama() {
        List<String> liste = depo.hepsi();
        assertEquals(List.of("armut", "elma", "muz"), Depo.siraliKopya(liste));
        assertEquals(List.of("elma", "muz", "armut"), liste);
    }

    // Verilen ölçüte göre sıralar
    @Test
    void olcuteGoreSiralama() {
        Comparator<String> uzunluk = (birinci, ikinci) -> Integer.compare(birinci.length(), ikinci.length());
        assertEquals(List.of("muz", "elma", "armut"), Depo.siraliKopya(depo.hepsi(), uzunluk));
    }
}
