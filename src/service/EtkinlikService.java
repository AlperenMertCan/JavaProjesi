package service;

import exception.GecersizBilgiException;
import exception.KontenjanDoluException;
import java.text.Collator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import model.AkademikEtkinlik;
import model.Butce;
import model.Etkinlik;
import model.Kulup;
import model.Ogrenci;
import model.Raporlanabilir;
import model.SosyalEtkinlik;
import util.DosyaIslemleri;
import util.GirdiKontrol;

// Etkinlik, katılım ve bütçe işlemleri
public class EtkinlikService {

    private static final int ETKINLIK_ALAN_SAYISI = 13;
    private static final int BUTCE_ALAN_SAYISI = 6;
    private static final String[] AYLAR =
            {"Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"};
    private static final Collator TURKCE_SIRA = Collator.getInstance(GirdiKontrol.TURKCE);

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
        return etkinlikler.stream()
                .filter(e -> (e.getAd() + " " + e.getYer() + " " + e.turAdi())
                        .toLowerCase(GirdiKontrol.TURKCE).contains(aranan))
                .collect(Collectors.toList());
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

    // Bütçe kayıtlarının kopyasını döndürür
    public synchronized List<Butce> getButceKayitlari() {
        return new ArrayList<>(butceKayitlari);
    }

    // Kulübün bütçe kayıtlarını yeni bir listede döndürür
    public synchronized List<Butce> kulubunButceKayitlari(int kulupNo) {
        return butceKayitlari.stream()
                .filter(kayit -> kayit.getKulupNo() == kulupNo)
                .collect(Collectors.toList());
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

    // ===== Dosya satırları =====

    // Etkinlikleri dosyaya yazılacak satırlara çevirir
    public synchronized List<String> etkinlikSatirlari() {
        List<String> satirlar = new ArrayList<>();
        for (Etkinlik etkinlik : etkinlikler) {
            satirlar.add(etkinlik.dosyaSatiri());
        }
        return satirlar;
    }

    // Bütçe kayıtlarını dosyaya yazılacak satırlara çevirir
    public synchronized List<String> butceSatirlari() {
        List<String> satirlar = new ArrayList<>();
        for (Butce kayit : butceKayitlari) {
            satirlar.add(kayit.dosyaSatiri());
        }
        return satirlar;
    }

    // Dosyadan okunan etkinlik satırını sisteme yükler
    public synchronized void etkinlikYukle(String satir) throws KontenjanDoluException {
        // Sıra: tür;no;kulüp no;ad;yer;tarih;kontenjan;iptal;katılımcılar;türe özel 4 alan
        String[] alanlar = satir.split(";", -1);
        if (alanlar.length != ETKINLIK_ALAN_SAYISI) {
            throw new GecersizBilgiException("Etkinlik satırındaki alan sayısı yanlış.");
        }
        int etkinlikNo = Integer.parseInt(alanlar[1]);
        int kulupNo = Integer.parseInt(alanlar[2]);
        LocalDateTime tarih = LocalDateTime.parse(alanlar[5]);
        int kontenjan = Integer.parseInt(alanlar[6]);
        if (etkinlikBul(etkinlikNo) != null) {
            throw new GecersizBilgiException(etkinlikNo + " numaralı etkinlik dosyada birden fazla.");
        }

        Etkinlik etkinlik;
        if (alanlar[0].equals("Akademik")) {
            etkinlik = new AkademikEtkinlik(etkinlikNo, kulupNo, alanlar[3], alanlar[4], tarih, kontenjan,
                    alanlar[9], alanlar[10], Integer.parseInt(alanlar[11]), Boolean.parseBoolean(alanlar[12]));
        } else if (alanlar[0].equals("Sosyal")) {
            etkinlik = new SosyalEtkinlik(etkinlikNo, kulupNo, alanlar[3], alanlar[4], tarih, kontenjan,
                    alanlar[9], Double.parseDouble(alanlar[10]), Integer.parseInt(alanlar[11]),
                    Boolean.parseBoolean(alanlar[12]));
        } else {
            throw new GecersizBilgiException("Bilinmeyen etkinlik türü: " + alanlar[0]);
        }
        etkinlik.setIptalEdildi(Boolean.parseBoolean(alanlar[7]));
        if (!alanlar[8].isEmpty()) {
            for (String ogrenciNo : alanlar[8].split(",")) {
                etkinlik.katilimciEkle(ogrenciNo);
            }
        }
        etkinlikler.add(etkinlik);
    }

    // Dosyadan okunan bütçe satırını sisteme yükler, bakiye kontrolü yapmaz
    public synchronized void butceYukle(String satir) {
        // Sıra: no;kulüp no;tür;tutar;açıklama;tarih
        String[] alanlar = satir.split(";", -1);
        if (alanlar.length != BUTCE_ALAN_SAYISI || alanlar[2].length() != 1) {
            throw new GecersizBilgiException("Bütçe satırı hatalı.");
        }
        butceKayitlari.add(new Butce(Integer.parseInt(alanlar[0]), Integer.parseInt(alanlar[1]),
                alanlar[2].charAt(0), Double.parseDouble(alanlar[3]), alanlar[4], LocalDate.parse(alanlar[5])));
    }

    // ===== Menüler: klavye beklerken kilit tutmamak için synchronized değil =====

    // Etkinlik oluşturma, düzenleme ve iptal menüsü
    public void etkinlikMenusu() {
        int secim;
        do {
            System.out.println("\n--- Etkinlik İşlemleri ---");
            System.out.println("1. Etkinlik oluştur");
            System.out.println("2. Etkinlik düzenle");
            System.out.println("3. Etkinlik iptal et");
            System.out.println("4. Etkinlikleri listele");
            System.out.println("5. Kulüplere göre listele");
            System.out.println("6. Aylık etkinlik tablosu");
            System.out.println("7. JSON olarak dışa aktar");
            System.out.println("0. Geri");
            secim = GirdiKontrol.sayiAl("Seçiminiz: ", 0, 7);
            try {
                switch (secim) {
                    case 1:
                        etkinlikOlustur();
                        break;
                    case 2:
                        etkinlikDuzenle();
                        break;
                    case 3:
                        etkinlikIptalEt();
                        break;
                    case 4:
                        etkinlikListele();
                        break;
                    case 5:
                        kulupleriListele();
                        break;
                    case 6:
                        aylikTabloGoster();
                        break;
                    case 7:
                        jsonDisaAktar();
                        break;
                    default:
                        break;
                }
            } catch (GecersizBilgiException e) {
                System.out.println("Hata: " + e.getMessage());
            }
        } while (secim != 0);
    }

    // Klavyeden alınan bilgilerle yeni etkinlik oluşturur
    private void etkinlikOlustur() {
        int kulupNo = kulupSec();
        int tur = GirdiKontrol.sayiAl("Tür (1: Akademik, 2: Sosyal): ", 1, 2);
        String ad = GirdiKontrol.metinAl("Etkinlik adı: ");
        String yer = GirdiKontrol.metinAl("Yer: ");
        LocalDateTime tarih = gelecekTarihAl();
        int kontenjan = GirdiKontrol.sayiAl("Kontenjan: ", 1, Etkinlik.MAKS_KONTENJAN);

        Etkinlik etkinlik;
        if (tur == 1) {
            String konusmaci = GirdiKontrol.metinAl("Konuşmacı: ");
            String konu = GirdiKontrol.metinAl("Konu: ");
            int sure = GirdiKontrol.sayiAl("Süre (dakika): ", 1, AkademikEtkinlik.MAKS_SURE);
            boolean sertifikali = GirdiKontrol.onayAl("Sertifika verilecek mi?");
            etkinlik = new AkademikEtkinlik(kulupNo, ad, yer, tarih, kontenjan, konusmaci, konu, sure, sertifikali);
        } else {
            String tema = GirdiKontrol.metinAl("Tema: ");
            double ucret = tutarAl("Bilet ücreti (ücretsizse 0): ");
            int yasSiniri = GirdiKontrol.sayiAl("Yaş sınırı (yoksa 0): ", 0, SosyalEtkinlik.MAKS_YAS_SINIRI);
            boolean ikramli = GirdiKontrol.onayAl("İkram olacak mı?");
            etkinlik = new SosyalEtkinlik(kulupNo, ad, yer, tarih, kontenjan, tema, ucret, yasSiniri, ikramli);
        }
        etkinlikEkle(etkinlik);
        System.out.println("Etkinlik oluşturuldu: " + etkinlik);
    }

    // Etkinliğin seçilen tek bir bilgisini değiştirir
    private void etkinlikDuzenle() {
        Etkinlik etkinlik = etkinlikGetir(GirdiKontrol.sayiAl("Etkinlik no: "));
        System.out.println(etkinlik);
        System.out.println("1. Ad  2. Yer  3. Tarih  4. Kontenjan  5. Türe özel bilgi  0. Vazgeç");
        switch (GirdiKontrol.sayiAl("Değişecek bilgi: ", 0, 5)) {
            case 1:
                etkinlik.setAd(GirdiKontrol.metinAl("Yeni ad: "));
                break;
            case 2:
                etkinlik.setYer(GirdiKontrol.metinAl("Yeni yer: "));
                break;
            case 3:
                etkinlik.setTarih(gelecekTarihAl());
                break;
            case 4:
                etkinlik.setKontenjan(GirdiKontrol.sayiAl("Yeni kontenjan: "));
                break;
            case 5:
                ozelBilgiDuzenle(etkinlik);
                break;
            default:
                return;
        }
        System.out.println("Güncel bilgi: " + etkinlik);
    }

    // Etkinliğin türünü denetler ve o türe özel bilgiyi değiştirir
    private void ozelBilgiDuzenle(Etkinlik etkinlik) {
        if (etkinlik instanceof AkademikEtkinlik) {
            AkademikEtkinlik akademik = (AkademikEtkinlik) etkinlik;
            int secim = GirdiKontrol.sayiAl("1. Konuşmacı  2. Konu  3. Süre  4. Sertifika: ", 1, 4);
            if (secim == 1) {
                akademik.setKonusmaci(GirdiKontrol.metinAl("Yeni konuşmacı: "));
            } else if (secim == 2) {
                akademik.setKonu(GirdiKontrol.metinAl("Yeni konu: "));
            } else if (secim == 3) {
                akademik.setSureDakika(GirdiKontrol.sayiAl("Yeni süre (dakika): "));
            } else {
                akademik.setSertifikali(GirdiKontrol.onayAl("Sertifika verilecek mi?"));
            }
        } else if (etkinlik instanceof SosyalEtkinlik) {
            SosyalEtkinlik sosyal = (SosyalEtkinlik) etkinlik;
            int secim = GirdiKontrol.sayiAl("1. Tema  2. Bilet ücreti  3. Yaş sınırı  4. İkram: ", 1, 4);
            if (secim == 1) {
                sosyal.setTema(GirdiKontrol.metinAl("Yeni tema: "));
            } else if (secim == 2) {
                sosyal.setBiletUcreti(tutarAl("Yeni bilet ücreti: "));
            } else if (secim == 3) {
                sosyal.setYasSiniri(GirdiKontrol.sayiAl("Yeni yaş sınırı: "));
            } else {
                sosyal.setIkramli(GirdiKontrol.onayAl("İkram olacak mı?"));
            }
        }
    }

    // Onay alarak etkinliği iptal eder, kayıt silinmez
    private void etkinlikIptalEt() {
        Etkinlik etkinlik = etkinlikGetir(GirdiKontrol.sayiAl("Etkinlik no: "));
        if (etkinlik.isIptalEdildi()) {
            throw new GecersizBilgiException("Bu etkinlik zaten iptal edilmiş.");
        }
        System.out.println(etkinlik);
        if (GirdiKontrol.onayAl("Etkinlik iptal edilsin mi?")) {
            etkinlik.setIptalEdildi(true);
            System.out.println("Etkinlik iptal edildi.");
        } else {
            System.out.println("İşlemden vazgeçildi.");
        }
    }

    // Etkinlikleri seçilen ölçüte göre sıralayıp listeler
    private void etkinlikListele() {
        List<Etkinlik> liste = getEtkinlikler();
        int olcut = GirdiKontrol.sayiAl("Sıralama (1: Tarih, 2: Ad, 3: Doluluk, 4: Kontenjan): ", 1, 4);
        if (olcut == 1) {
            Collections.sort(liste);
        } else if (olcut == 2) {
            // Anonim sınıf: ada göre Türkçe alfabe sırası
            liste.sort(new Comparator<Etkinlik>() {
                // İki etkinliğin adını Türkçe harf sırasıyla karşılaştırır
                @Override
                public int compare(Etkinlik birinci, Etkinlik ikinci) {
                    return TURKCE_SIRA.compare(birinci.getAd(), ikinci.getAd());
                }
            });
        } else if (olcut == 3) {
            liste.sort(new DolulukKarsilastirici());
        } else {
            // Lambda: kontenjana göre çoktan aza
            liste.sort((birinci, ikinci) -> ikinci.getKontenjan() - birinci.getKontenjan());
        }
        listeYaz(liste);
    }

    // Etkinlikleri düzenleyen kulübe göre gruplayıp listeler
    private void kulupleriListele() {
        Map<String, List<Etkinlik>> gruplar = new TreeMap<>(TURKCE_SIRA);
        for (Etkinlik etkinlik : getEtkinlikler()) {
            String kulupAdi = kulupAdi(etkinlik.getKulupNo());
            if (!gruplar.containsKey(kulupAdi)) {
                gruplar.put(kulupAdi, new ArrayList<>());
            }
            gruplar.get(kulupAdi).add(etkinlik);
        }
        for (Map.Entry<String, List<Etkinlik>> grup : gruplar.entrySet()) {
            System.out.println("\n" + grup.getKey() + " (" + grup.getValue().size() + " etkinlik)");
            Collections.sort(grup.getValue());
            listeYaz(grup.getValue());
        }
        if (gruplar.isEmpty()) {
            System.out.println("Kayıt bulunamadı.");
        }
    }

    // Seçilen yılın etkinlik sayılarını tür ve ay tablosu olarak gösterir
    private void aylikTabloGoster() {
        int yil = GirdiKontrol.sayiAl("Yıl: ", 2000, 2100);
        String[] turler = {"Akademik", "Sosyal"};
        int[][] tablo = new int[turler.length][AYLAR.length];
        Map<String, Integer> toplamlar = new HashMap<>();
        for (String tur : turler) {
            toplamlar.put(tur, 0);
        }
        for (Etkinlik etkinlik : getEtkinlikler()) {
            if (etkinlik.isIptalEdildi() || etkinlik.getTarih().getYear() != yil) {
                continue;
            }
            int satir = etkinlik instanceof AkademikEtkinlik ? 0 : 1;
            tablo[satir][etkinlik.getTarih().getMonthValue() - 1]++;
            toplamlar.replace(etkinlik.turAdi(), toplamlar.get(etkinlik.turAdi()) + 1);
        }

        System.out.print(String.format("%-9s", yil));
        for (String ay : AYLAR) {
            System.out.print(String.format("%5s", ay));
        }
        System.out.println();
        for (int i = 0; i < tablo.length; i++) {
            System.out.print(String.format("%-9s", turler[i]));
            for (int j = 0; j < tablo[i].length; j++) {
                System.out.print(String.format("%5d", tablo[i][j]));
            }
            System.out.println();
        }
        for (String tur : turler) {
            System.out.println(tur + " toplamı: " + toplamlar.get(tur));
        }
    }

    // Etkinlik ve bütçe dosyalarını iki thread'li havuzda aynı anda JSON olarak yazar
    private void jsonDisaAktar() {
        List<Etkinlik> etkinlikListesi = getEtkinlikler();
        List<Butce> butceListesi = getButceKayitlari();
        ExecutorService havuz = Executors.newFixedThreadPool(2);
        try {
            Future<Integer> etkinlikSonucu = havuz.submit(() -> {
                DosyaIslemleri.etkinlikleriJsonYaz(etkinlikListesi);
                return etkinlikListesi.size();
            });
            Future<Integer> butceSonucu = havuz.submit(() -> {
                DosyaIslemleri.butceyiJsonYaz(butceListesi);
                return butceListesi.size();
            });
            System.out.println("JSON dosyaları yazıldı: " + etkinlikSonucu.get() + " etkinlik, "
                    + butceSonucu.get() + " bütçe kaydı.");
        } catch (ExecutionException e) {
            System.out.println("Hata: JSON dosyası yazılamadı: " + e.getCause().getMessage());
        } catch (InterruptedException e) {
            System.out.println("Dışa aktarma yarıda kesildi.");
        } finally {
            havuz.shutdown();
        }
    }

    // Etkinlik katılımı ve kontenjan menüsü
    public void katilimMenusu() {
        int secim;
        do {
            System.out.println("\n--- Etkinlik Katılımı ---");
            System.out.println("1. Etkinliğe katıl");
            System.out.println("2. Katılımı iptal et");
            System.out.println("3. Katılımcıları göster");
            System.out.println("0. Geri");
            secim = GirdiKontrol.sayiAl("Seçiminiz: ", 0, 3);
            if (secim == 0) {
                break;
            }
            int etkinlikNo = GirdiKontrol.sayiAl("Etkinlik no: ");
            try {
                if (secim == 1) {
                    katilimEkle(etkinlikNo, GirdiKontrol.metinAl("Öğrenci no: "));
                    System.out.println("Kayıt yapıldı. Kalan yer: " + etkinlikGetir(etkinlikNo).bosKontenjan());
                } else if (secim == 2) {
                    katilimSil(etkinlikNo, GirdiKontrol.metinAl("Öğrenci no: "));
                    System.out.println("Katılım iptal edildi.");
                } else {
                    katilimcilariGoster(etkinlikNo);
                }
            } catch (KontenjanDoluException e) {
                System.out.println("Kontenjan dolu: " + e.getMessage());
            } catch (GecersizBilgiException e) {
                System.out.println("Hata: " + e.getMessage());
            }
        } while (secim != 0);
    }

    // Etkinliğin katılımcılarını numara ve ad soyad ile yazar
    private void katilimcilariGoster(int etkinlikNo) {
        Etkinlik etkinlik = etkinlikGetir(etkinlikNo);
        System.out.println(etkinlik.raporBasligi() + " | " + etkinlik.raporDetayi());
        for (String ogrenciNo : etkinlik.getKatilimcilar()) {
            Ogrenci ogrenci = kulupService.ogrenciBul(ogrenciNo);
            String adSoyad = ogrenci == null ? "(öğrenci kaydı yok)" : ogrenci.getAd() + " " + ogrenci.getSoyad();
            System.out.println(ogrenciNo + " - " + adSoyad);
        }
    }

    // Kulüp bütçesi menüsü
    public void butceMenusu() {
        int secim;
        do {
            System.out.println("\n--- Kulüp Bütçesi ---");
            System.out.println("1. Gelir ekle");
            System.out.println("2. Gider ekle");
            System.out.println("3. Bütçe durumu");
            System.out.println("4. Kulüp raporu");
            System.out.println("0. Geri");
            secim = GirdiKontrol.sayiAl("Seçiminiz: ", 0, 4);
            try {
                switch (secim) {
                    case 1:
                        butceKaydiAl(Butce.GELIR);
                        break;
                    case 2:
                        butceKaydiAl(Butce.GIDER);
                        break;
                    case 3:
                        butceDurumuGoster();
                        break;
                    case 4:
                        kulupRaporuGoster();
                        break;
                    default:
                        break;
                }
            } catch (GecersizBilgiException e) {
                System.out.println("Hata: " + e.getMessage());
            }
        } while (secim != 0);
    }

    // Klavyeden gelir ya da gider bilgisi alıp bütçeye ekler
    private void butceKaydiAl(char tur) {
        int kulupNo = kulupSec();
        double tutar = tutarAl("Tutar (örnek: 1500,50): ");
        String aciklama = GirdiKontrol.metinAl("Açıklama: ");
        butceEkle(new Butce(kulupNo, tur, tutar, aciklama));
        System.out.println("Kayıt eklendi. Yeni bakiye: " + tutarYaz(butceToplami(kulupNo)));
    }

    // Kulübün gelir, gider ve bakiyesini gösterir
    private void butceDurumuGoster() {
        int kulupNo = kulupSec();
        System.out.println(kulupAdi(kulupNo));
        System.out.println("Toplam gelir: " + tutarYaz(butceToplami(kulupNo, Butce.GELIR)));
        System.out.println("Toplam gider: " + tutarYaz(butceToplami(kulupNo, Butce.GIDER)));
        System.out.println("Bakiye: " + tutarYaz(butceToplami(kulupNo)));
    }

    // Kulübün etkinlik ve bütçe kayıtlarını tek listede raporlar
    private void kulupRaporuGoster() {
        int kulupNo = kulupSec();
        List<Raporlanabilir> rapor = new ArrayList<>();
        Set<String> farkliKatilimcilar = new HashSet<>();
        for (Etkinlik etkinlik : getEtkinlikler()) {
            if (etkinlik.getKulupNo() == kulupNo) {
                rapor.add(etkinlik);
                // İptal edilen etkinliğin katılımcıları sayılmaz
                if (!etkinlik.isIptalEdildi()) {
                    farkliKatilimcilar.addAll(etkinlik.getKatilimcilar());
                }
            }
        }
        rapor.addAll(kulubunButceKayitlari(kulupNo));

        System.out.println(kulupAdi(kulupNo) + " Raporu");
        for (Raporlanabilir kayit : rapor) {
            System.out.println(kayit.raporTarihi().format(GirdiKontrol.GUN_BICIMI) + " | "
                    + kayit.raporBasligi() + " | " + kayit.raporDetayi());
        }
        System.out.println("Bakiye: " + tutarYaz(butceToplami(kulupNo)));
        System.out.println("Farklı katılımcı sayısı: " + farkliKatilimcilar.size());
    }

    // Etkinliklerde arama yapar
    public void etkinlikAra() {
        listeYaz(etkinlikBul(GirdiKontrol.metinAl("Aranacak kelime (ad, yer veya tür): ")));
    }

    // Öğrencinin etkinlik katılım geçmişini gösterir, iptal edilenler toplama girmez
    public void katilimGecmisiGoster() {
        String ogrenciNo = GirdiKontrol.metinAl("Öğrenci no: ");
        if (kulupService.ogrenciBul(ogrenciNo) == null) {
            System.out.println("Hata: " + ogrenciNo + " numaralı öğrenci bulunamadı.");
            return;
        }
        List<Etkinlik> liste = getEtkinlikler();
        Collections.sort(liste);
        int sayi = 0;
        for (Etkinlik etkinlik : liste) {
            if (!etkinlik.getKatilimcilar().contains(ogrenciNo)) {
                continue;
            }
            if (etkinlik.isIptalEdildi()) {
                System.out.println("(iptal) " + etkinlik);
                continue;
            }
            String durum = etkinlik.getTarih().isBefore(LocalDateTime.now()) ? "geçmiş" : "yaklaşan";
            System.out.println("(" + durum + ") " + etkinlik);
            sayi++;
        }
        System.out.println("Toplam katılım: " + sayi);
    }

    // ===== Yardımcı metotlar =====

    // Kulüp numarası sorar, kulüp yoksa exception fırlatır
    private int kulupSec() {
        int kulupNo = GirdiKontrol.sayiAl("Kulüp no: ");
        if (kulupService.kulupBul(kulupNo) == null) {
            throw new GecersizBilgiException(kulupNo + " numaralı kulüp bulunamadı.");
        }
        return kulupNo;
    }

    // Kulübün adını döndürür, kulüp artık yoksa numarasını yazar
    private String kulupAdi(int kulupNo) {
        Kulup kulup = kulupService.kulupBul(kulupNo);
        return kulup == null ? "Bilinmeyen kulüp (" + kulupNo + ")" : kulup.getAd();
    }

    // Gelecekte bir tarih girilene kadar yeniden sorar
    private LocalDateTime gelecekTarihAl() {
        LocalDateTime tarih = GirdiKontrol.tarihAl("Tarih (gg.aa.yyyy ss:dd): ");
        while (!tarih.isAfter(LocalDateTime.now())) {
            System.out.println("Etkinlik tarihi gelecekte olmalı.");
            tarih = GirdiKontrol.tarihAl("Tarih (gg.aa.yyyy ss:dd): ");
        }
        return tarih;
    }

    // Klavyeden tutar alır ve kuruşa yuvarlar
    private double tutarAl(String mesaj) {
        return kurusaYuvarla(GirdiKontrol.ondalikAl(mesaj));
    }

    // Etkinlikleri alt alta yazar
    private void listeYaz(List<Etkinlik> liste) {
        if (liste.isEmpty()) {
            System.out.println("Kayıt bulunamadı.");
        }
        for (Etkinlik etkinlik : liste) {
            System.out.println(etkinlik);
        }
    }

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

    // Etkinlikleri doluluk yüzdesine göre çoktan aza sıralar
    private static class DolulukKarsilastirici implements Comparator<Etkinlik> {

        // İki etkinliğin doluluk yüzdesini karşılaştırır
        @Override
        public int compare(Etkinlik birinci, Etkinlik ikinci) {
            return Float.compare(ikinci.dolulukYuzdesi(), birinci.dolulukYuzdesi());
        }
    }
}
