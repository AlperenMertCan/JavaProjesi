package app;

import exception.GecersizBilgiException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.NoSuchElementException;
import model.AkademikDanisman;
import model.BasvuruDurumu;
import model.Kisi;
import model.Kulup;
import model.KulupUyesi;
import model.Ogrenci;
import model.UyelikRolu;
import model.YonetimKuruluUyesi;
import service.EtkinlikService;
import service.KulupService;
import service.SistemYoneticisi;
import util.Depo;
import util.GirdiKontrol;

// Konsoldaki ana menü
public class Menu {

    private static final String[] ANA_MENU = {"Çıkış", "Kulüp işlemleri", "Üyelik işlemleri", "Etkinlik işlemleri",
            "Etkinlik katılımı", "Kulüp bütçesi", "Görev ve yönetim kurulu", "Arama", "Etkinlik katılım geçmişi"};
    private static final String[] KULUP_MENUSU = {"Geri", "Kulüp oluştur", "Kulüp güncelle", "Danışman ata",
            "Kulüpleri listele"};
    private static final String[] UYELIK_MENUSU = {"Geri", "Başvuru al", "Başvuruyu sonuçlandır", "Üye çıkar",
            "Üyeleri listele"};
    private static final String[] GOREV_MENUSU = {"Geri", "Görev ata", "Görevden al", "Kulüp kadrosu",
            "Süresi dolan görevler"};
    private static final String[] ARAMA_MENUSU = {"Geri", "Kulüp adına göre", "Kulüp kategorisine göre", "Etkinlik"};

    // Konsol renkleri için ANSI kodları
    private static final String CAMGOBEGI = "\u001B[36m";
    private static final String KIRMIZI = "\u001B[31m";
    private static final String YESIL = "\u001B[32m";
    private static final String RENK_SIFIRLA = "\u001B[0m";

    // STRICT, 31.02 gibi olmayan tarihlerin kabul edilmesini engeller
    private static final DateTimeFormatter GUN_BICIMI = GirdiKontrol.GUN_BICIMI.withResolverStyle(ResolverStyle.STRICT);

    private final KulupService kulupService;
    private final EtkinlikService etkinlikService;

    // Servisleri sistem yöneticisinden alır
    public Menu() {
        this.kulupService = SistemYoneticisi.getInstance().getKulupService();
        this.etkinlikService = SistemYoneticisi.getInstance().getEtkinlikService();
    }

    // Menüyü başlatır, 0 seçilince döner
    void baslat() {
        boolean devam = true;
        do {
            try {
                int secim = secimAl("Üniversite Topluluk Yönetim Sistemi", ANA_MENU);
                devam = secim != 0;
                secimiCalistir(secim);
            } catch (GecersizBilgiException e) {
                hataYaz("Hata: " + e.getMessage());
            } catch (NoSuchElementException e) {
                System.out.println("\nKlavye girdisi sona erdi.");
                devam = false;
            } finally {
                System.out.println("----------------------------------------");
            }
        } while (devam);
    }

    // Ana menüde seçilen işlemi çalıştırır
    private void secimiCalistir(int secim) {
        switch (secim) {
            case 1:
                kulupMenusu();
                break;
            case 2:
                uyelikMenusu();
                break;
            case 3:
                etkinlikService.etkinlikMenusu();
                break;
            case 4:
                etkinlikService.katilimMenusu();
                break;
            case 5:
                etkinlikService.butceMenusu();
                break;
            case 6:
                gorevMenusu();
                break;
            case 7:
                aramaMenusu();
                break;
            case 8:
                etkinlikService.katilimGecmisiGoster();
                break;
            default:
                System.out.println("Programdan çıkılıyor.");
                break;
        }
    }

    // Seçenekleri yazar ve kullanıcının seçimini alır, 0. seçenek en sona yazılır
    private int secimAl(String baslik, String[] secenekler) {
        baslikYaz("--- " + baslik + " ---");
        for (int i = 1; i < secenekler.length; i++) {
            System.out.println(i + ". " + secenekler[i]);
        }
        System.out.println("0. " + secenekler[0]);
        return GirdiKontrol.sayiAl("Seçiminiz: ", 0, secenekler.length - 1);
    }

    // ===== 1. Kulüp işlemleri =====

    // Kulüp alt menüsü
    private void kulupMenusu() {
        int secim;
        do {
            secim = secimAl("Kulüp İşlemleri", KULUP_MENUSU);
            try {
                if (secim == 1) {
                    kulupOlustur();
                } else if (secim == 2) {
                    kulupGuncelle();
                } else if (secim == 3) {
                    danismanAta();
                } else if (secim == 4) {
                    kulupListele();
                }
            } catch (GecersizBilgiException e) {
                hataYaz("Hata: " + e.getMessage());
            }
        } while (secim != 0);
    }

    // Klavyeden alınan bilgilerle kulüp oluşturur
    private void kulupOlustur() {
        String ad = GirdiKontrol.metinAl("Kulüp adı (3-50 karakter): ");
        char kategori = kategoriAl();
        LocalDate tarih = tarihAl("Kuruluş tarihi (gg.aa.yyyy): ");
        basariYaz("Kulüp oluşturuldu: " + kulupService.kulupOlustur(ad, kategori, tarih));
    }

    // Kulübün seçilen tek bir bilgisini değiştirir
    private void kulupGuncelle() {
        Kulup kulup = kulupSec();
        System.out.println(kulup);
        String ad = kulup.getAd();
        char kategori = kulup.getKategori();
        LocalDate tarih = kulup.getKurulusTarihi();
        switch (GirdiKontrol.sayiAl("1. Ad  2. Kategori  3. Kuruluş tarihi  0. Vazgeç: ", 0, 3)) {
            case 1:
                ad = GirdiKontrol.metinAl("Yeni ad: ");
                break;
            case 2:
                kategori = kategoriAl();
                break;
            case 3:
                tarih = tarihAl("Yeni kuruluş tarihi (gg.aa.yyyy): ");
                break;
            default:
                return;
        }
        kulupService.kulupGuncelle(kulup.getKulupNo(), ad, kategori, tarih);
        basariYaz("Güncel bilgi: " + kulup);
    }

    // Klavyeden alınan danışmanı kulübe atar
    private void danismanAta() {
        Kulup kulup = kulupSec();
        String sicilNo = GirdiKontrol.metinAl("Sicil no: ");
        String ad = GirdiKontrol.metinAl("Ad: ");
        String soyad = GirdiKontrol.metinAl("Soyad: ");
        String eposta = epostaAl();
        String telefon = GirdiKontrol.rakamAl("Telefon (10-11 rakam): ", 10, 11);
        String unvan = GirdiKontrol.metinAl("Unvan (örnek: Dr.): ");
        String bolum = GirdiKontrol.metinAl("Bölüm: ");
        String odaNo = GirdiKontrol.metinAl("Oda no: ");
        kulupService.danismanAta(kulup.getKulupNo(),
                new AkademikDanisman(sicilNo, ad, soyad, eposta, telefon, unvan, bolum, odaNo));
        basariYaz("Danışman atandı: " + kulup);
    }

    // Kulüpleri seçilen ölçüte göre listeler
    private void kulupListele() {
        int olcut = GirdiKontrol.sayiAl("Sıralama (1: Ad, 2: Üye sayısı, 3: Kuruluş tarihi): ", 1, 3);
        Depo.yazdir("Kulüpler", kulupService.siraliKulupler(olcut));
        System.out.println("Kulüplere üye farklı öğrenci sayısı: " + kulupService.farkliUyeSayisi());
    }

    // ===== 2. Üyelik işlemleri =====

    // Üyelik alt menüsü
    private void uyelikMenusu() {
        int secim;
        do {
            secim = secimAl("Üyelik İşlemleri", UYELIK_MENUSU);
            try {
                if (secim == 1) {
                    basvuruAl();
                } else if (secim == 2) {
                    basvuruSonuclandir();
                } else if (secim == 3) {
                    uyeCikar();
                } else if (secim == 4) {
                    uyeListele();
                }
            } catch (GecersizBilgiException e) {
                hataYaz("Hata: " + e.getMessage());
            }
        } while (secim != 0);
    }

    // Üyelik başvurusu alır, öğrenci kayıtlı değilse önce kaydeder
    private void basvuruAl() {
        int kulupNo = kulupSec().getKulupNo();
        String ogrenciNo = GirdiKontrol.rakamAl("Öğrenci no (yalnızca rakam): ", 1, 15);
        if (kulupService.ogrenciBul(ogrenciNo) == null) {
            System.out.println("Öğrenci kayıtlı değil, bilgilerini girin.");
            kulupService.ogrenciEkle(ogrenciAl(ogrenciNo));
        }
        kulupService.basvuruYap(kulupNo, ogrenciNo);
        basariYaz("Başvuru alındı, onay bekliyor.");
    }

    // Klavyeden öğrenci bilgilerini alır
    private Ogrenci ogrenciAl(String ogrenciNo) {
        String ad = GirdiKontrol.metinAl("Ad: ");
        String soyad = GirdiKontrol.metinAl("Soyad: ");
        String eposta = epostaAl();
        String telefon = GirdiKontrol.rakamAl("Telefon (10-11 rakam): ", 10, 11);
        String bolum = GirdiKontrol.metinAl("Bölüm: ");
        byte sinif = (byte) GirdiKontrol.sayiAl("Sınıf (1-6): ", 1, 6);
        float ortalama = (float) GirdiKontrol.ondalikAl("Not ortalaması (0-4, örnek: 3,25): ", 0, 4);
        return new Ogrenci(ogrenciNo, ad, soyad, eposta, telefon, bolum, sinif, ortalama);
    }

    // Bekleyen başvuruyu onaylar veya reddeder
    private void basvuruSonuclandir() {
        int kulupNo = kulupSec().getKulupNo();
        List<KulupUyesi> bekleyenler = kulupService.uyeleriGetir(kulupNo, BasvuruDurumu.BEKLEMEDE);
        Depo.yazdir("Bekleyen Başvurular", bekleyenler);
        if (bekleyenler.isEmpty()) {
            return;
        }
        String ogrenciNo = GirdiKontrol.metinAl("Öğrenci no: ");
        boolean onay = GirdiKontrol.sayiAl("Karar (1: Onayla, 2: Reddet): ", 1, 2) == 1;
        kulupService.basvuruSonuclandir(kulupNo, ogrenciNo, onay);
        basariYaz(onay ? "Başvuru onaylandı." : "Başvuru reddedildi.");
    }

    // Onay alarak üyeyi kulüpten çıkarır
    private void uyeCikar() {
        int kulupNo = kulupSec().getKulupNo();
        String ogrenciNo = GirdiKontrol.metinAl("Öğrenci no: ");
        if (GirdiKontrol.onayAl("Üye kulüpten çıkarılsın mı?")) {
            kulupService.uyeCikar(kulupNo, ogrenciNo);
            basariYaz("Üye çıkarıldı.");
        }
    }

    // Kulübün üyelik kayıtlarını duruma göre listeler
    private void uyeListele() {
        int kulupNo = kulupSec().getKulupNo();
        int secim = GirdiKontrol.sayiAl("0: Hepsi, 1: Bekleyen, 2: Onaylanan, 3: Reddedilen: ", 0, 3);
        List<KulupUyesi> uyeler = secim == 0 ? kulupService.uyeleriGetir(kulupNo)
                : kulupService.uyeleriGetir(kulupNo, BasvuruDurumu.values()[secim - 1]);
        Depo.yazdir("Üyelik Kayıtları", uyeler);
        System.out.println("Onay oranı: "
                + String.format(GirdiKontrol.TURKCE, "%%%.1f", kulupService.onayOrani(kulupNo)));
    }

    // ===== 6. Görev ve yönetim kurulu =====

    // Görev alt menüsü
    private void gorevMenusu() {
        int secim;
        do {
            secim = secimAl("Görev ve Yönetim Kurulu", GOREV_MENUSU);
            try {
                if (secim == 1) {
                    gorevAta();
                } else if (secim == 2) {
                    int kulupNo = kulupSec().getKulupNo();
                    kulupService.gorevdenAl(kulupNo, GirdiKontrol.metinAl("Öğrenci no: "));
                    basariYaz("Üye görevden alındı, üyeliği devam ediyor.");
                } else if (secim == 3) {
                    kadroGoster();
                } else if (secim == 4) {
                    suresiDolanlariGoster();
                }
            } catch (GecersizBilgiException e) {
                hataYaz("Hata: " + e.getMessage());
            }
        } while (secim != 0);
    }

    // Onaylı üyeye başkanlık veya yönetim kurulu görevi verir
    private void gorevAta() {
        int kulupNo = kulupSec().getKulupNo();
        List<KulupUyesi> uyeler = kulupService.uyeleriGetir(kulupNo, BasvuruDurumu.ONAYLANDI);
        Depo.yazdir("Onaylı Üyeler", uyeler);
        if (uyeler.isEmpty()) {
            return;
        }
        String ogrenciNo = GirdiKontrol.metinAl("Öğrenci no: ");
        boolean baskan = GirdiKontrol.sayiAl("Rol (1: Başkan, 2: Yönetim kurulu üyesi): ", 1, 2) == 1;
        UyelikRolu rol = baskan ? UyelikRolu.BASKAN : UyelikRolu.YONETIM_KURULU_UYESI;
        String gorev = baskan ? "Başkan" : GirdiKontrol.metinAl("Görev (örnek: Sayman): ");
        LocalDate baslangic = tarihAl("Başlangıç tarihi (gg.aa.yyyy): ");
        short sure = (short) GirdiKontrol.sayiAl("Görev süresi (ay): ", 1, YonetimKuruluUyesi.MAKS_GOREV_SURESI);
        kulupService.gorevAta(kulupNo, ogrenciNo, rol, gorev, baslangic, sure, GirdiKontrol.onayAl("İmza yetkisi olsun mu?"));
        basariYaz("Görev atandı.");
    }

    // Danışmanı ve üyeleri yetkileriyle birlikte yazar
    private void kadroGoster() {
        Kulup kulup = kulupSec();
        baslikYaz(kulup.getAd() + " kadrosu");
        for (Kisi kisi : kulupService.kulupKisileri(kulup.getKulupNo())) {
            String satir = kisi.kisiTuru() + ": " + kisi.getTamAd() + " - " + kisi.yetkiAciklamasi();
            if (kisi instanceof KulupUyesi) {
                KulupUyesi uye = (KulupUyesi) kisi;
                satir += " (" + uye.uyelikGunu() + " gündür kayıtlı)";
            }
            System.out.println(satir);
        }
    }

    // Görev süresi dolmak üzere olan yöneticileri kulüpleriyle birlikte yazar
    private void suresiDolanlariGoster() {
        List<YonetimKuruluUyesi> dolanlar = kulupService.suresiDolanlar();
        if (dolanlar.isEmpty()) {
            System.out.println("Süresi dolan görev yok.");
        }
        for (YonetimKuruluUyesi yonetici : dolanlar) {
            System.out.println(kulupService.kulupBul(yonetici.getKulupNo()).getAd() + " - " + yonetici);
        }
    }

    // ===== 7. Arama =====

    // Kulüp veya etkinlik araması yapar
    private void aramaMenusu() {
        int secim = secimAl("Arama", ARAMA_MENUSU);
        if (secim == 1) {
            Depo.yazdir("Bulunan Kulüpler", kulupService.kulupAra(GirdiKontrol.metinAl("Aranacak kelime: ")));
        } else if (secim == 2) {
            Depo.yazdir("Bulunan Kulüpler", kulupService.kulupAra(kategoriAl()));
        } else if (secim == 3) {
            etkinlikService.etkinlikAra();
        }
    }

    // ===== Yardımcı metotlar =====

    // Başlığı camgöbeği renkte yazar
    private void baslikYaz(String baslik) {
        System.out.println("\n" + CAMGOBEGI + baslik + RENK_SIFIRLA);
    }

    // Hata mesajını kırmızı renkte yazar
    private void hataYaz(String mesaj) {
        System.out.println(KIRMIZI + mesaj + RENK_SIFIRLA);
    }

    // Başarı mesajını yeşil renkte yazar
    private void basariYaz(String mesaj) {
        System.out.println(YESIL + mesaj + RENK_SIFIRLA);
    }

    // Kulüp numarası sorar, kulüp yoksa exception fırlatır
    private Kulup kulupSec() {
        int kulupNo = GirdiKontrol.sayiAl("Kulüp no: ");
        Kulup kulup = kulupService.kulupBul(kulupNo);
        if (kulup == null) {
            throw new GecersizBilgiException(kulupNo + " numaralı kulüp bulunamadı.");
        }
        return kulup;
    }

    // Tabloda olan bir kategori kodu girilene kadar sorar
    private char kategoriAl() {
        while (true) {
            String metin = GirdiKontrol.metinAl("Kategori (" + Kulup.kategoriListesi() + "): ").toUpperCase();
            if (metin.length() == 1 && Kulup.kategoriAdiBul(metin.charAt(0)) != null) {
                return metin.charAt(0);
            }
            hataYaz("Hatalı giriş! Kategorinin tek harfli kodunu girin.");
        }
    }

    // Geçerli bir tarih girilene kadar yeniden sorar
    private LocalDate tarihAl(String mesaj) {
        while (true) {
            try {
                return tariheCevir(GirdiKontrol.metinAl(mesaj));
            } catch (DateTimeParseException e) {
                hataYaz("Hatalı tarih! Örnek: 25.12.2026");
            }
        }
    }

    // Metni tarihe çevirir, biçim hatalıysa exception'ı çağırana iletir
    private LocalDate tariheCevir(String metin) throws DateTimeParseException {
        return LocalDate.parse(metin, GUN_BICIMI);
    }

    // İçinde @ olan bir e-posta girilene kadar yeniden sorar
    private String epostaAl() {
        String eposta = GirdiKontrol.metinAl("E-posta: ");
        while (!eposta.contains("@")) {
            hataYaz("Hatalı giriş! E-posta @ içermeli.");
            eposta = GirdiKontrol.metinAl("E-posta: ");
        }
        return eposta;
    }
}
