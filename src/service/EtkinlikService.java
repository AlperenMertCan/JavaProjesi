package service;

import exception.GecersizBilgiException;
import exception.KontenjanDoluException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Butce;
import model.Etkinlik;
import util.GirdiKontrol;

// Etkinlik, katılım ve bütçe işlemleri
public class EtkinlikService {

    private final KulupService kulupService;
    private final List<Etkinlik> etkinlikler;
    private final List<Butce> butceKayitlari;

    // Kulüp ve öğrenci bilgilerine ulaşmak için kulüp servisini alır
    public EtkinlikService(KulupService kulupService) {
        this.kulupService = kulupService;
        this.etkinlikler = new ArrayList<>();
        this.butceKayitlari = new ArrayList<>();
    }

    // ===== Ortak işlemler: listelere thread'ler de eriştiği için synchronized =====

    // Yeni etkinliği listeye ekler
    public synchronized void etkinlikEkle(Etkinlik etkinlik) {
        etkinlikler.add(etkinlik);
    }

    // Etkinlik listesinin kopyasını döndürür
    public synchronized List<Etkinlik> getEtkinlikler() {
        return new ArrayList<>(etkinlikler);
    }

    // Numarası verilen etkinliği bulur, yoksa null döndürür
    public synchronized Etkinlik etkinlikBul(int etkinlikNo) {
        for (Etkinlik etkinlik : etkinlikler) {
            if (etkinlik.getEtkinlikNo() == etkinlikNo) {
                return etkinlik;
            }
        }
        return null;
    }

    // Kelimeyi ad, yer ve türde arar, büyük küçük harf ayırmaz
    public synchronized List<Etkinlik> etkinlikBul(String kelime) {
        String aranan = kelime.toLowerCase(GirdiKontrol.TURKCE);
        List<Etkinlik> bulunanlar = new ArrayList<>();
        for (Etkinlik etkinlik : etkinlikler) {
            String metin = etkinlik.getAd() + " " + etkinlik.getYer() + " " + etkinlik.turAdi();
            if (metin.toLowerCase(GirdiKontrol.TURKCE).contains(aranan)) {
                bulunanlar.add(etkinlik);
            }
        }
        return bulunanlar;
    }

    // Öğrenciyi etkinliğe kaydeder, kural dışı durumda exception fırlatır
    public synchronized void katilimEkle(int etkinlikNo, String ogrenciNo) throws KontenjanDoluException {
        Etkinlik etkinlik = etkinlikGetir(etkinlikNo);
        if (kulupService.ogrenciBul(ogrenciNo) == null) {
            throw new GecersizBilgiException(ogrenciNo + " numaralı öğrenci bulunamadı.");
        }
        if (etkinlik.isIptalEdildi()) {
            throw new GecersizBilgiException("İptal edilmiş etkinliğe kayıt yapılamaz.");
        }
        if (etkinlik.getTarih().isBefore(LocalDateTime.now())) {
            throw new GecersizBilgiException("Tarihi geçmiş etkinliğe kayıt yapılamaz.");
        }
        etkinlik.katilimciEkle(ogrenciNo);
    }

    // Öğrencinin etkinlik kaydını siler
    public synchronized void katilimSil(int etkinlikNo, String ogrenciNo) {
        if (!etkinlikGetir(etkinlikNo).katilimciCikar(ogrenciNo)) {
            throw new GecersizBilgiException(ogrenciNo + " numaralı öğrenci bu etkinliğe kayıtlı değil.");
        }
    }

    // Bütçe kaydı ekler, gider kulübün bakiyesini aşamaz
    public synchronized void butceEkle(Butce kayit) {
        double bakiye = butceToplami(kayit.getKulupNo());
        if (kayit.getTur() == Butce.GIDER && kayit.getTutar() > bakiye) {
            throw new GecersizBilgiException("Bütçe yetersiz. Bakiye: " + tutarYaz(bakiye));
        }
        butceKayitlari.add(kayit);
    }

    // Kulübün bakiyesini hesaplar
    public synchronized double butceToplami(int kulupNo) {
        double toplam = 0;
        for (Butce kayit : butceKayitlari) {
            if (kayit.getKulupNo() == kulupNo) {
                toplam += kayit.isaretliTutar();
            }
        }
        return kurusaYuvarla(toplam);
    }

    // Kulübün sadece gelir ya da sadece gider toplamını hesaplar
    public synchronized double butceToplami(int kulupNo, char tur) {
        double toplam = 0;
        for (Butce kayit : butceKayitlari) {
            if (kayit.getKulupNo() == kulupNo && kayit.getTur() == tur) {
                toplam += kayit.getTutar();
            }
        }
        return kurusaYuvarla(toplam);
    }

    // Hatırlatma günü gelmiş, iptal edilmemiş ve geçmemiş etkinlikleri döndürür
    public synchronized List<Etkinlik> yaklasanEtkinlikler() {
        List<Etkinlik> yaklasanlar = new ArrayList<>();
        for (Etkinlik etkinlik : etkinlikler) {
            if (etkinlik.isIptalEdildi() || etkinlik.getTarih().isBefore(LocalDateTime.now())) {
                continue;
            }
            LocalDate sonGun = LocalDate.now().plusDays(etkinlik.hatirlatmaGunu());
            if (!etkinlik.getTarih().toLocalDate().isAfter(sonGun)) {
                yaklasanlar.add(etkinlik);
            }
        }
        return yaklasanlar;
    }

    // ===== Menüler: klavye beklerken kilit tutmamak için synchronized değil =====

    // Etkinlik oluşturma, düzenleme ve iptal menüsü
    public void etkinlikMenusu() {
    }

    // Etkinlik katılımı ve kontenjan menüsü
    public void katilimMenusu() {
    }

    // Kulüp bütçesi menüsü
    public void butceMenusu() {
    }

    // Etkinliklerde arama yapar
    public void etkinlikAra() {
    }

    // Öğrencinin etkinlik katılım geçmişini gösterir
    public void katilimGecmisiGoster() {
    }

    // ===== Yardımcı metotlar =====

    // Numarası verilen etkinliği bulur, yoksa exception fırlatır
    private Etkinlik etkinlikGetir(int etkinlikNo) {
        Etkinlik etkinlik = etkinlikBul(etkinlikNo);
        if (etkinlik == null) {
            throw new GecersizBilgiException(etkinlikNo + " numaralı etkinlik bulunamadı.");
        }
        return etkinlik;
    }

    // Tutarı iki ondalık basamağa yuvarlar
    private static double kurusaYuvarla(double tutar) {
        return Math.round(tutar * 100) / 100.0;
    }

    // Tutarı Türkçe biçimde yazar (1250,50 TL)
    private static String tutarYaz(double tutar) {
        return String.format(GirdiKontrol.TURKCE, "%.2f TL", tutar);
    }
}
