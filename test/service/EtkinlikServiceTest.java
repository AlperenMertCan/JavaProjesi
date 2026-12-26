package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import exception.GecersizBilgiException;
import exception.KontenjanDoluException;
import java.time.LocalDateTime;
import java.util.List;
import model.AkademikEtkinlik;
import model.Butce;
import model.Etkinlik;
import model.SosyalEtkinlik;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// EtkinlikService sınıfının birim testleri
class EtkinlikServiceTest {

    private EtkinlikService servis;

    // Her testten önce boş bir servis hazırlar
    @BeforeEach
    void hazirla() {
        servis = new EtkinlikService(new KulupService());
    }

    // Verilen ad, gün ve kontenjanla sosyal etkinlik ekler
    private Etkinlik sosyalEkle(String ad, int gunSonra, int kontenjan) {
        Etkinlik etkinlik = new SosyalEtkinlik(1, ad, "Bahçe", LocalDateTime.now().plusDays(gunSonra),
                kontenjan, "Tema", 0, 0, false);
        servis.etkinlikEkle(etkinlik);
        return etkinlik;
    }

    // Verilen ad ve günle akademik etkinlik ekler
    private Etkinlik akademikEkle(String ad, int gunSonra) {
        Etkinlik etkinlik = new AkademikEtkinlik(1, ad, "Salon", LocalDateTime.now().plusDays(gunSonra),
                10, "Konuşmacı", "Konu", 60, true);
        servis.etkinlikEkle(etkinlik);
        return etkinlik;
    }

    // Etkinlik numarasıyla bulunur, olmayan numarada null döner
    @Test
    void numaraylaArama() {
        Etkinlik etkinlik = sosyalEkle("Konser", 10, 5);
        assertSame(etkinlik, servis.etkinlikBul(etkinlik.getEtkinlikNo()));
        assertNull(servis.etkinlikBul(-1));
    }

    // Arama Türkçe büyük küçük harf ayırmaz; ad, yer ve türe bakar
    @Test
    void kelimeyleArama() {
        Etkinlik isik = sosyalEkle("Bahar ışık gösterisi", 10, 5);
        Etkinlik seminer = akademikEkle("Seminer", 10);
        assertEquals(List.of(isik), servis.etkinlikBul("IŞIK"));
        assertEquals(List.of(isik), servis.etkinlikBul("bahçe"));
        assertEquals(List.of(seminer), servis.etkinlikBul("AKADEMİK"));
        assertTrue(servis.etkinlikBul("yokböyle").isEmpty());
    }

    // Bakiyeyi aşan gider reddedilir ve bakiye değişmez
    @Test
    void yetersizButce() {
        servis.butceEkle(new Butce(1, Butce.GELIR, 100, "Aidat"));
        assertThrows(GecersizBilgiException.class,
                () -> servis.butceEkle(new Butce(1, Butce.GIDER, 100.01, "Afiş")));
        assertEquals(100, servis.butceToplami(1));
    }

    // Bakiye kulübe göre ve kuruşa yuvarlanarak hesaplanır
    @Test
    void bakiye() {
        servis.butceEkle(new Butce(1, Butce.GELIR, 0.1, "Bağış"));
        servis.butceEkle(new Butce(1, Butce.GELIR, 0.2, "Bağış"));
        servis.butceEkle(new Butce(2, Butce.GELIR, 500, "Sponsor"));
        assertEquals(0.3, servis.butceToplami(1));
        servis.butceEkle(new Butce(1, Butce.GIDER, 0.3, "Kırtasiye"));
        assertEquals(0, servis.butceToplami(1));
        assertEquals(0.3, servis.butceToplami(1, Butce.GIDER));
        assertEquals(500, servis.butceToplami(2));
        assertEquals(3, servis.kulubunButceKayitlari(1).size());
    }

    // Kontenjan dolunca checked exception fırlatılır, liste büyümez
    @Test
    void doluKontenjan() throws KontenjanDoluException {
        Etkinlik etkinlik = sosyalEkle("Gezi", 10, 1);
        etkinlik.katilimciEkle("101");
        assertThrows(KontenjanDoluException.class, () -> etkinlik.katilimciEkle("102"));
        assertEquals(List.of("101"), etkinlik.getKatilimcilar());
    }

    // Kayıtlı olmayan öğrenci etkinliğe eklenemez
    @Test
    void olmayanOgrenci() {
        Etkinlik etkinlik = sosyalEkle("Gezi", 10, 5);
        assertThrows(GecersizBilgiException.class,
                () -> servis.katilimEkle(etkinlik.getEtkinlikNo(), "olmayan"));
        assertTrue(etkinlik.getKatilimcilar().isEmpty());
    }

    // Sosyal 1, akademik 3 gün önceden hatırlatılır; iptal ve geçmiş etkinlik hatırlatılmaz
    @Test
    void yaklasanEtkinlikler() {
        Etkinlik sosyalYakin = sosyalEkle("Yakın", 1, 5);
        sosyalEkle("Uzak", 2, 5);
        Etkinlik akademikYakin = akademikEkle("Yakın", 3);
        akademikEkle("Uzak", 4);
        sosyalEkle("Geçmiş", -1, 5);
        sosyalEkle("İptal", 1, 5).setIptalEdildi(true);
        assertEquals(List.of(sosyalYakin, akademikYakin), servis.yaklasanEtkinlikler());
    }

    // Satıra yazılan kayıtlar yeni servise yüklenince aynı kalır
    @Test
    void satiraYazipYukleme() throws KontenjanDoluException {
        Etkinlik gecmis = sosyalEkle("Şölen", -30, 5);
        gecmis.katilimciEkle("101");
        gecmis.katilimciEkle("102");
        akademikEkle("Seminer", 10).setIptalEdildi(true);
        servis.butceEkle(new Butce(1, Butce.GELIR, 1250.5, "Sponsor"));

        EtkinlikService yeni = new EtkinlikService(new KulupService());
        for (String satir : servis.etkinlikSatirlari()) {
            yeni.etkinlikYukle(satir);
        }
        for (String satir : servis.butceSatirlari()) {
            yeni.butceYukle(satir);
        }
        assertEquals(servis.etkinlikSatirlari(), yeni.etkinlikSatirlari());
        assertEquals(servis.butceSatirlari(), yeni.butceSatirlari());
        assertTrue(yeni.getEtkinlikler().get(1).isIptalEdildi());
        assertFalse(yeni.getEtkinlikler().get(0).isIptalEdildi());
    }
}
