package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import exception.GecersizBilgiException;
import java.time.LocalDate;
import java.util.List;
import model.BasvuruDurumu;
import model.Kulup;
import model.Ogrenci;
import model.UyelikRolu;
import model.YonetimKuruluUyesi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// KulupService sınıfının birim testleri
class KulupServiceTest {

    private static final LocalDate TARIH = LocalDate.of(2020, 5, 14);

    private KulupService servis;
    private int kulupNo;

    // Her testten önce bir kulüp ve iki öğrenci hazırlar
    @BeforeEach
    void hazirla() {
        servis = new KulupService();
        kulupNo = servis.kulupOlustur("Işık Kulübü", 'K', TARIH).getKulupNo();
        ogrenciEkle("100");
        ogrenciEkle("200");
    }

    // Verilen numarayla öğrenci kaydeder
    private void ogrenciEkle(String ogrenciNo) {
        servis.ogrenciEkle(new Ogrenci(ogrenciNo, "Ayşe", "Yılmaz", "ayse@ornek.com", "5551112233",
                "Bilgisayar", (byte) 2, 3.25f));
    }

    // Öğrenciyi kulübe onaylı üye yapar
    private void onayliUyeYap(String ogrenciNo) {
        servis.basvuruYap(kulupNo, ogrenciNo);
        servis.basvuruSonuclandir(kulupNo, ogrenciNo, true);
    }

    // Üyeye 12 aylık başkanlık görevi verir
    private void baskanYap(String ogrenciNo) {
        servis.gorevAta(kulupNo, ogrenciNo, UyelikRolu.BASKAN, "Başkan", LocalDate.now(), (short) 12, true);
    }

    // Kulüp ve öğrenci numarasıyla bulunur, olmayan numarada null döner
    @Test
    void numaraylaArama() {
        assertEquals("Işık Kulübü", servis.kulupBul(kulupNo).getAd());
        assertNull(servis.kulupBul(-1));
        assertEquals("100", servis.ogrenciBul("100").getOgrenciNo());
        assertNull(servis.ogrenciBul("999"));
    }

    // Aynı adda ikinci kulüp açılamaz, Türkçe büyük küçük harf ayrılmaz
    @Test
    void ayniAdliKulup() {
        assertThrows(GecersizBilgiException.class, () -> servis.kulupOlustur("IŞIK KULÜBÜ", 'B', TARIH));
    }

    // Hatalı güncellemede kulübün hiçbir bilgisi değişmez
    @Test
    void hataliGuncelleme() {
        assertThrows(GecersizBilgiException.class, () -> servis.kulupGuncelle(kulupNo, "Yeni Ad", 'X', TARIH));
        assertEquals("Işık Kulübü", servis.kulupBul(kulupNo).getAd());
    }

    // Arama kelimeye ve kategoriye göre çalışır
    @Test
    void kulupArama() {
        Kulup satranc = servis.kulupOlustur("Satranç", 'S', TARIH);
        assertEquals(List.of(satranc), servis.kulupAra("SATR"));
        assertEquals(List.of(satranc), servis.kulupAra('s'));
        assertTrue(servis.kulupAra("yokböyle").isEmpty());
    }

    // Kulüpler ada, üye sayısına ve kuruluş tarihine göre sıralanır
    @Test
    void siralama() {
        Kulup isik = servis.kulupBul(kulupNo);
        Kulup cevre = servis.kulupOlustur("Çevre", 'B', TARIH.plusYears(1));
        Kulup dans = servis.kulupOlustur("Dans", 'S', TARIH.minusYears(1));
        onayliUyeYap("100");
        assertEquals(List.of(cevre, dans, isik), servis.siraliKulupler(1));
        assertEquals(isik, servis.siraliKulupler(2).get(0));
        assertEquals(List.of(dans, isik, cevre), servis.siraliKulupler(3));
    }

    // Başvuru önce bekler, onaylanınca üye sayısı artar ve tekrar sonuçlandırılamaz
    @Test
    void basvuruOnayi() {
        servis.basvuruYap(kulupNo, "100");
        assertTrue(servis.uyeBul(kulupNo, "100").onayBekliyorMu());
        assertEquals(0, servis.uyeSayisi(kulupNo));
        servis.basvuruSonuclandir(kulupNo, "100", true);
        assertEquals(1, servis.uyeSayisi(kulupNo));
        assertThrows(GecersizBilgiException.class, () -> servis.basvuruSonuclandir(kulupNo, "100", false));
    }

    // Bekleyen veya onaylı üye tekrar başvuramaz, reddedilen başvurabilir
    @Test
    void tekrarBasvuru() {
        servis.basvuruYap(kulupNo, "100");
        assertThrows(GecersizBilgiException.class, () -> servis.basvuruYap(kulupNo, "100"));
        servis.basvuruSonuclandir(kulupNo, "100", false);
        servis.basvuruYap(kulupNo, "100");
        assertEquals(1, servis.uyeleriGetir(kulupNo).size());
        assertEquals(1, servis.uyeleriGetir(kulupNo, BasvuruDurumu.BEKLEMEDE).size());
    }

    // Onay oranı bekleyen başvuruları saymaz
    @Test
    void onayOrani() {
        assertEquals(0, servis.onayOrani(kulupNo));
        ogrenciEkle("300");
        onayliUyeYap("100");
        servis.basvuruYap(kulupNo, "200");
        servis.basvuruSonuclandir(kulupNo, "200", false);
        servis.basvuruYap(kulupNo, "300");
        assertEquals(50, servis.onayOrani(kulupNo));
    }

    // Görev onaysız üyeye verilemez ve kulüpte tek başkan olur
    @Test
    void tekBaskan() {
        servis.basvuruYap(kulupNo, "100");
        assertThrows(GecersizBilgiException.class, () -> baskanYap("100"));
        servis.basvuruSonuclandir(kulupNo, "100", true);
        onayliUyeYap("200");
        baskanYap("100");
        assertThrows(GecersizBilgiException.class, () -> baskanYap("200"));
        assertEquals("100", servis.baskanBul(kulupNo).getOgrenciNo());
    }

    // Yönetici görevden alınmadan çıkarılamaz, çıkarılınca öğrenci kaydı kalır
    @Test
    void yoneticiyiCikarma() {
        onayliUyeYap("100");
        baskanYap("100");
        assertThrows(GecersizBilgiException.class, () -> servis.uyeCikar(kulupNo, "100"));
        servis.gorevdenAl(kulupNo, "100");
        assertFalse(servis.uyeBul(kulupNo, "100") instanceof YonetimKuruluUyesi);
        servis.uyeCikar(kulupNo, "100");
        assertNull(servis.uyeBul(kulupNo, "100"));
        assertNotNull(servis.ogrenciBul("100"));
    }

    // İki kulübe üye olan öğrenci bir kez sayılır
    @Test
    void farkliUyeSayisi() {
        onayliUyeYap("100");
        int ikinciNo = servis.kulupOlustur("Satranç", 'S', TARIH).getKulupNo();
        servis.basvuruYap(ikinciNo, "100");
        servis.basvuruSonuclandir(ikinciNo, "100", true);
        assertEquals(1, servis.farkliUyeSayisi());
    }

    // Kayıt satırları yüklenince aynı veriler geri gelir
    @Test
    void kaydetVeYukle() {
        onayliUyeYap("100");
        baskanYap("100");
        servis.basvuruYap(kulupNo, "200");
        KulupService yeni = new KulupService();
        for (String satir : servis.kayitSatirlari()) {
            yeni.satirYukle(satir);
        }
        assertEquals(servis.kayitSatirlari(), yeni.kayitSatirlari());
        assertTrue(yeni.baskanBul(kulupNo) instanceof YonetimKuruluUyesi);
    }

    // Bozuk satırlar GecersizBilgiException fırlatır ve kayıt eklemez
    @Test
    void bozukSatirlar() {
        List<String> oncekiler = servis.kayitSatirlari();
        String[] bozuklar = {"ABC;1", "KULUP;1", "KULUP;x;Ad Soyad;K;2020-01-01", "KULUP;9999;Deneme;K;01.01.2020",
                "UYE;" + kulupNo + ";100;KRAL;ONAYLANDI;2020-01-01", "UYE;" + kulupNo + ";999;UYE;ONAYLANDI;2020-01-01"};
        for (String satir : bozuklar) {
            assertThrows(GecersizBilgiException.class, () -> servis.satirYukle(satir), satir);
        }
        assertEquals(oncekiler, servis.kayitSatirlari());
    }
}
