package service;

import exception.GecersizBilgiException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.AkademikDanisman;
import model.BasvuruDurumu;
import model.BildirimGonderilebilir;
import model.Kisi;
import model.Kulup;
import model.KulupUyesi;
import model.Ogrenci;
import model.Onaylanabilir;
import model.UyelikRolu;
import model.YonetimKuruluUyesi;
import util.Depo;
import util.GirdiKontrol;

// Kulüp, üyelik ve başvuru işlemleri; verilere kayıt thread'i de eriştiği için metotlar synchronized
public class KulupService {

    private static final String AYIRICI = ";";

    private final Depo<Kulup> kulupler;
    private final Map<String, Ogrenci> ogrenciler;
    private final Map<Integer, List<KulupUyesi>> uyelikler;

    // Boş kayıt listelerini oluşturur
    public KulupService() {
        this.kulupler = new Depo<>();
        this.ogrenciler = new HashMap<>();
        this.uyelikler = new HashMap<>();
    }

    // ===== Kulüp işlemleri =====

    // Yeni kulüp oluşturur, aynı adda kulüp varsa kabul etmez
    public synchronized Kulup kulupOlustur(String ad, char kategori, LocalDate kurulusTarihi) {
        kulupAdiKontrol(ad, 0);
        Kulup kulup = new Kulup(ad, kategori, kurulusTarihi);
        kulupEkle(kulup);
        return kulup;
    }

    // Kulübü depoya ekler ve boş üye listesini açar
    private void kulupEkle(Kulup kulup) {
        kulupler.ekle(kulup);
        uyelikler.put(kulup.getKulupNo(), new ArrayList<>());
    }

    // Kulübün bilgilerini değiştirir
    public synchronized void kulupGuncelle(int kulupNo, String ad, char kategori, LocalDate kurulusTarihi) {
        Kulup kulup = kulupGetir(kulupNo);
        kulupAdiKontrol(ad, kulupNo);
        // Bilgilerden biri hatalıysa burada exception oluşur, kulüp yarım güncellenmez
        new Kulup(kulupNo, ad, kategori, kurulusTarihi);
        kulup.setAd(ad);
        kulup.setKategori(kategori);
        kulup.setKurulusTarihi(kurulusTarihi);
    }

    // Kulübe akademik danışman atar
    public synchronized void danismanAta(int kulupNo, AkademikDanisman danisman) {
        kulupGetir(kulupNo).setDanisman(danisman);
    }

    // Numarası verilen kulübü bulur, yoksa null döndürür
    public synchronized Kulup kulupBul(int kulupNo) {
        Kulup bulunan = null;
        for (Kulup kulup : kulupler.hepsi()) {
            if (kulup.getKulupNo() == kulupNo) {
                bulunan = kulup;
                break;
            }
        }
        return bulunan;
    }

    // Kulüpleri ölçüte göre sıralar (1: ad, 2: üye sayısı, 3: kuruluş tarihi)
    public synchronized List<Kulup> siraliKulupler(int olcut) {
        switch (olcut) {
            case 2:
                // Anonim sınıf: üye sayısına göre çoktan aza
                return Depo.siraliKopya(kulupler.hepsi(), new Comparator<Kulup>() {
                    @Override
                    public int compare(Kulup birinci, Kulup ikinci) {
                        return Integer.compare(uyeSayisi(ikinci.getKulupNo()), uyeSayisi(birinci.getKulupNo()));
                    }
                });
            case 3:
                // Anonim sınıf: kuruluş tarihine göre eskiden yeniye
                return Depo.siraliKopya(kulupler.hepsi(), new Comparator<Kulup>() {
                    @Override
                    public int compare(Kulup birinci, Kulup ikinci) {
                        return birinci.getKurulusTarihi().compareTo(ikinci.getKurulusTarihi());
                    }
                });
            default:
                return Depo.siraliKopya(kulupler.hepsi());
        }
    }

    // Kelimeyi kulüp adında arar, büyük küçük harf ayırmaz
    public synchronized List<Kulup> kulupAra(String kelime) {
        List<Kulup> bulunanlar = new ArrayList<>();
        for (Kulup kulup : siraliKulupler(1)) {
            if (kucukHarf(kulup.getAd()).contains(kucukHarf(kelime))) {
                bulunanlar.add(kulup);
            }
        }
        return bulunanlar;
    }

    // Verilen kategorideki kulüpleri bulur
    public synchronized List<Kulup> kulupAra(char kategori) {
        List<Kulup> bulunanlar = new ArrayList<>();
        for (Kulup kulup : siraliKulupler(1)) {
            if (kulup.getKategori() == Character.toUpperCase(kategori)) {
                bulunanlar.add(kulup);
            }
        }
        return bulunanlar;
    }

    // ===== Öğrenci ve üyelik işlemleri =====

    // Yeni öğrenciyi kaydeder
    public synchronized void ogrenciEkle(Ogrenci ogrenci) {
        if (ogrenciler.containsKey(ogrenci.getOgrenciNo())) {
            throw new GecersizBilgiException(ogrenci.getOgrenciNo() + " numaralı öğrenci zaten kayıtlı.");
        }
        ogrenciler.put(ogrenci.getOgrenciNo(), ogrenci);
    }

    // Numarası verilen öğrenciyi bulur, yoksa null döndürür
    public synchronized Ogrenci ogrenciBul(String ogrenciNo) {
        return ogrenciler.get(ogrenciNo);
    }

    // Öğrencinin kulübe başvurusunu alır, reddedilen öğrenci yeniden başvurabilir
    public synchronized void basvuruYap(int kulupNo, String ogrenciNo) {
        kulupGetir(kulupNo);
        Ogrenci ogrenci = ogrenciBul(ogrenciNo);
        if (ogrenci == null) {
            throw new GecersizBilgiException(ogrenciNo + " numaralı öğrenci bulunamadı.");
        }
        KulupUyesi eski = uyeBul(kulupNo, ogrenciNo);
        KulupUyesi yeni = new KulupUyesi(ogrenci, kulupNo);
        if (eski == null) {
            uyelikler.get(kulupNo).add(yeni);
        } else if (eski.getDurum() == BasvuruDurumu.REDDEDILDI) {
            uyeDegistir(eski, yeni);
        } else {
            throw new GecersizBilgiException("Öğrencinin bu kulüpte üyeliği veya bekleyen başvurusu var.");
        }
    }

    // Bekleyen başvuruyu onaylar veya reddeder, onaylanan üyeye bildirim gönderir
    public synchronized void basvuruSonuclandir(int kulupNo, String ogrenciNo, boolean onay) {
        KulupUyesi uye = uyeGetir(kulupNo, ogrenciNo);
        Onaylanabilir basvuru = uye;
        if (onay) {
            basvuru.onayla();
            bildir(uye, kulupGetir(kulupNo).getAd() + " üyeliğiniz onaylandı.");
        } else {
            basvuru.reddet();
        }
    }

    // Üyeyi kulüpten çıkarır, yönetim kurulu üyesi önce görevden alınmalıdır
    public synchronized void uyeCikar(int kulupNo, String ogrenciNo) {
        KulupUyesi uye = uyeGetir(kulupNo, ogrenciNo);
        if (uye instanceof YonetimKuruluUyesi) {
            throw new GecersizBilgiException("Yönetim kurulu üyesi önce görevden alınmalı.");
        }
        uyelikler.get(kulupNo).remove(uye);
    }

    // Öğrencinin kulüpteki üyeliğini bulur, yoksa null döndürür
    public synchronized KulupUyesi uyeBul(int kulupNo, String ogrenciNo) {
        for (KulupUyesi uye : uyeleriGetir(kulupNo)) {
            if (uye.getOgrenciNo().equals(ogrenciNo)) {
                return uye;
            }
        }
        return null;
    }

    // Kulübün bütün üyelik kayıtlarını döndürür
    public synchronized List<KulupUyesi> uyeleriGetir(int kulupNo) {
        kulupGetir(kulupNo);
        return new ArrayList<>(uyelikler.get(kulupNo));
    }

    // Kulübün verilen durumdaki üyelik kayıtlarını döndürür
    public synchronized List<KulupUyesi> uyeleriGetir(int kulupNo, BasvuruDurumu durum) {
        List<KulupUyesi> secilenler = new ArrayList<>();
        for (KulupUyesi uye : uyeleriGetir(kulupNo)) {
            if (uye.getDurum() == durum) {
                secilenler.add(uye);
            }
        }
        return secilenler;
    }

    // Kulübün onaylı üye sayısını döndürür
    public synchronized int uyeSayisi(int kulupNo) {
        return uyeleriGetir(kulupNo, BasvuruDurumu.ONAYLANDI).size();
    }

    // Danışmanı ve onaylı üyeleri tek listede toplar
    public synchronized List<Kisi> kulupKisileri(int kulupNo) {
        List<Kisi> kisiler = new ArrayList<>();
        AkademikDanisman danisman = kulupGetir(kulupNo).getDanisman();
        if (danisman != null) {
            kisiler.add(danisman);
        }
        kisiler.addAll(uyeleriGetir(kulupNo, BasvuruDurumu.ONAYLANDI));
        return kisiler;
    }

    // Sonuçlanan başvuruların yüzde kaçının onaylandığını hesaplar
    public synchronized double onayOrani(int kulupNo) {
        int bekleyen = uyeleriGetir(kulupNo, BasvuruDurumu.BEKLEMEDE).size();
        int sonuclanan = uyeleriGetir(kulupNo).size() - bekleyen;
        return sonuclanan == 0 ? 0 : uyeSayisi(kulupNo) * 100.0 / sonuclanan;
    }

    // En az bir kulübe üye olan farklı öğrencilerin sayısını bulur
    public synchronized int farkliUyeSayisi() {
        Set<Ogrenci> farkliOgrenciler = new HashSet<>();
        for (int kulupNo : uyelikler.keySet()) {
            farkliOgrenciler.addAll(uyeleriGetir(kulupNo, BasvuruDurumu.ONAYLANDI));
        }
        return farkliOgrenciler.size();
    }

    // ===== Görev ve yönetim kurulu işlemleri =====

    // Onaylı üyeye yönetim görevi verir, kulüpte yalnızca bir başkan olabilir
    public synchronized void gorevAta(int kulupNo, String ogrenciNo, UyelikRolu rol, String gorev,
                                      LocalDate baslangicTarihi, short gorevSuresiAy, boolean imzaYetkisi) {
        KulupUyesi uye = uyeGetir(kulupNo, ogrenciNo);
        gorevKontrol(uye, rol);
        YonetimKuruluUyesi yeni = new YonetimKuruluUyesi(uye, rol, gorev, baslangicTarihi, gorevSuresiAy, imzaYetkisi);
        uyeDegistir(uye, yeni);
        bildir(yeni, kulupGetir(kulupNo).getAd() + ", yeni göreviniz: " + yeni.getGorev());
    }

    // Yönetim kurulu üyesini normal üyeliğe döndürür
    public synchronized void gorevdenAl(int kulupNo, String ogrenciNo) {
        KulupUyesi uye = uyeGetir(kulupNo, ogrenciNo);
        if (!(uye instanceof YonetimKuruluUyesi)) {
            throw new GecersizBilgiException(uye.getTamAd() + " yönetim kurulunda değil.");
        }
        uyeDegistir(uye, new KulupUyesi(uye, kulupNo, UyelikRolu.UYE, uye.getDurum(), uye.getKayitTarihi()));
    }

    // Kulübün başkanını bulur, yoksa null döndürür
    public synchronized KulupUyesi baskanBul(int kulupNo) {
        for (KulupUyesi uye : uyeleriGetir(kulupNo)) {
            if (uye.getRol() == UyelikRolu.BASKAN) {
                return uye;
            }
        }
        return null;
    }

    // Bütün kulüplerde görev süresi dolmak üzere olan yöneticileri bulur
    public synchronized List<YonetimKuruluUyesi> suresiDolanlar() {
        List<YonetimKuruluUyesi> dolanlar = new ArrayList<>();
        for (Map.Entry<Integer, List<KulupUyesi>> kayit : uyelikler.entrySet()) {
            for (KulupUyesi uye : kayit.getValue()) {
                if (!(uye instanceof YonetimKuruluUyesi)) {
                    continue;
                }
                YonetimKuruluUyesi yonetici = (YonetimKuruluUyesi) uye;
                if (yonetici.gorevSuresiDoluyorMu()) {
                    dolanlar.add(yonetici);
                }
            }
        }
        return dolanlar;
    }

    // ===== Dosya satırları =====

    // Kayıtları dosyaya yazılacak satırlara çevirir
    public synchronized List<String> kayitSatirlari() {
        List<String> satirlar = new ArrayList<>();
        for (Kulup kulup : kulupler.hepsi()) {
            satirlar.add(String.join(AYIRICI, "KULUP", String.valueOf(kulup.getKulupNo()), kulup.getAd(),
                    String.valueOf(kulup.getKategori()), kulup.getKurulusTarihi().toString()));
        }
        for (Kulup kulup : kulupler.hepsi()) {
            if (kulup.getDanisman() != null) {
                satirlar.add(danismanSatiri(kulup.getKulupNo(), kulup.getDanisman()));
            }
        }
        for (Ogrenci ogrenci : ogrenciler.values()) {
            satirlar.add(String.join(AYIRICI, "OGRENCI", ogrenci.getOgrenciNo(), ogrenci.getAd(),
                    ogrenci.getSoyad(), ogrenci.getEposta(), ogrenci.getTelefon(), ogrenci.getBolum(),
                    String.valueOf(ogrenci.getSinif()), String.valueOf(ogrenci.getNotOrtalamasi())));
        }
        for (List<KulupUyesi> uyeler : uyelikler.values()) {
            for (KulupUyesi uye : uyeler) {
                satirlar.add(uyeSatiri(uye));
            }
        }
        return satirlar;
    }

    // Danışmanı dosya satırına çevirir
    private String danismanSatiri(int kulupNo, AkademikDanisman danisman) {
        return String.join(AYIRICI, "DANISMAN", String.valueOf(kulupNo), danisman.getSicilNo(), danisman.getAd(),
                danisman.getSoyad(), danisman.getEposta(), danisman.getTelefon(), danisman.getUnvan(),
                danisman.getBolum(), danisman.getOdaNo());
    }

    // Üyeliği dosya satırına çevirir, yönetim kurulu üyesinde görev bilgilerini ekler
    private String uyeSatiri(KulupUyesi uye) {
        String satir = String.join(AYIRICI, "UYE", String.valueOf(uye.getKulupNo()), uye.getOgrenciNo(),
                uye.getRol().name(), uye.getDurum().name(), uye.getKayitTarihi().toString());
        if (uye instanceof YonetimKuruluUyesi) {
            YonetimKuruluUyesi yonetici = (YonetimKuruluUyesi) uye;
            satir += AYIRICI + String.join(AYIRICI, yonetici.getGorev(), yonetici.getBaslangicTarihi().toString(),
                    String.valueOf(yonetici.getGorevSuresiAy()), String.valueOf(yonetici.isImzaYetkisi()));
        }
        return satir;
    }

    // Dosyadan okunan bir satırı sisteme yükler, bozuk satırda exception fırlatır
    public synchronized void satirYukle(String satir) {
        String[] alanlar = satir.split(AYIRICI, -1);
        try {
            switch (alanlar[0]) {
                case "KULUP":
                    kulupYukle(alanlar);
                    break;
                case "DANISMAN":
                    danismanYukle(alanlar);
                    break;
                case "OGRENCI":
                    ogrenciYukle(alanlar);
                    break;
                case "UYE":
                    uyeYukle(alanlar);
                    break;
                default:
                    throw new GecersizBilgiException("Bilinmeyen satır türü: " + alanlar[0]);
            }
        } catch (NumberFormatException e) {
            throw new GecersizBilgiException("Satırda sayı olması gereken alan hatalı.");
        } catch (DateTimeParseException e) {
            throw new GecersizBilgiException("Satırdaki tarih hatalı.");
        } catch (IllegalArgumentException e) {
            throw new GecersizBilgiException("Satırdaki rol veya başvuru durumu hatalı.");
        }
    }

    // Satırdaki alan sayısının doğru olduğunu kontrol eder
    private void alanSayisiKontrol(String[] alanlar, int beklenen) {
        if (alanlar.length != beklenen) {
            throw new GecersizBilgiException(alanlar[0] + " satırındaki alan sayısı yanlış.");
        }
    }

    // Kulüp satırını yükler
    private void kulupYukle(String[] alanlar) {
        alanSayisiKontrol(alanlar, 5);
        int kulupNo = Integer.parseInt(alanlar[1]);
        if (kulupBul(kulupNo) != null || alanlar[3].length() != 1) {
            throw new GecersizBilgiException("Kulüp numarası tekrar ediyor veya kategori hatalı.");
        }
        kulupAdiKontrol(alanlar[2], kulupNo);
        kulupEkle(new Kulup(kulupNo, alanlar[2], alanlar[3].charAt(0), LocalDate.parse(alanlar[4])));
    }

    // Danışman satırını yükler
    private void danismanYukle(String[] alanlar) {
        alanSayisiKontrol(alanlar, 10);
        danismanAta(Integer.parseInt(alanlar[1]), new AkademikDanisman(alanlar[2], alanlar[3], alanlar[4],
                alanlar[5], alanlar[6], alanlar[7], alanlar[8], alanlar[9]));
    }

    // Öğrenci satırını yükler
    private void ogrenciYukle(String[] alanlar) {
        alanSayisiKontrol(alanlar, 9);
        ogrenciEkle(new Ogrenci(alanlar[1], alanlar[2], alanlar[3], alanlar[4], alanlar[5], alanlar[6],
                Byte.parseByte(alanlar[7]), Float.parseFloat(alanlar[8])));
    }

    // Üyelik satırını yükler, rol UYE değilse yönetim kurulu üyesi oluşturur
    private void uyeYukle(String[] alanlar) {
        boolean yonetici = alanlar.length > 3 && UyelikRolu.valueOf(alanlar[3]) != UyelikRolu.UYE;
        alanSayisiKontrol(alanlar, yonetici ? 10 : 6);
        int kulupNo = Integer.parseInt(alanlar[1]);
        Ogrenci ogrenci = ogrenciBul(alanlar[2]);
        if (ogrenci == null || uyeBul(kulupNo, alanlar[2]) != null) {
            throw new GecersizBilgiException("Üyeliğin öğrencisi kayıtlı değil veya üyelik tekrar ediyor.");
        }
        KulupUyesi uye = new KulupUyesi(ogrenci, kulupNo, UyelikRolu.UYE,
                BasvuruDurumu.valueOf(alanlar[4]), LocalDate.parse(alanlar[5]));
        if (yonetici) {
            UyelikRolu rol = UyelikRolu.valueOf(alanlar[3]);
            gorevKontrol(uye, rol);
            uye = new YonetimKuruluUyesi(uye, rol, alanlar[6], LocalDate.parse(alanlar[7]),
                    Short.parseShort(alanlar[8]), Boolean.parseBoolean(alanlar[9]));
        }
        uyelikler.get(kulupNo).add(uye);
    }

    // ===== Yardımcı metotlar =====

    // Numarası verilen kulübü bulur, yoksa exception fırlatır
    private Kulup kulupGetir(int kulupNo) {
        Kulup kulup = kulupBul(kulupNo);
        if (kulup == null) {
            throw new GecersizBilgiException(kulupNo + " numaralı kulüp bulunamadı.");
        }
        return kulup;
    }

    // Öğrencinin kulüpteki üyeliğini bulur, yoksa exception fırlatır
    private KulupUyesi uyeGetir(int kulupNo, String ogrenciNo) {
        KulupUyesi uye = uyeBul(kulupNo, ogrenciNo);
        if (uye == null) {
            throw new GecersizBilgiException(ogrenciNo + " numaralı öğrencinin bu kulüpte kaydı yok.");
        }
        return uye;
    }

    // Kulübün üye listesinde eski kaydın yerine yenisini koyar
    private void uyeDegistir(KulupUyesi eski, KulupUyesi yeni) {
        List<KulupUyesi> uyeler = uyelikler.get(eski.getKulupNo());
        uyeler.set(uyeler.indexOf(eski), yeni);
    }

    // Üyenin onaylı olduğunu ve kulübe ikinci başkan atanmadığını kontrol eder
    private void gorevKontrol(KulupUyesi uye, UyelikRolu rol) {
        if (uye.getDurum() != BasvuruDurumu.ONAYLANDI) {
            throw new GecersizBilgiException("Görev yalnızca onaylı üyeye verilebilir.");
        }
        KulupUyesi baskan = baskanBul(uye.getKulupNo());
        if (rol == UyelikRolu.BASKAN && baskan != null && !baskan.equals(uye)) {
            throw new GecersizBilgiException("Kulübün başkanı var: " + baskan.getTamAd() + ". Önce görevden alın.");
        }
    }

    // Aynı adda başka kulüp varsa exception fırlatır
    private void kulupAdiKontrol(String ad, int haricKulupNo) {
        for (Kulup kulup : kulupler.hepsi()) {
            if (kulup.getKulupNo() != haricKulupNo && kucukHarf(kulup.getAd()).equals(kucukHarf(ad))) {
                throw new GecersizBilgiException(kulup.getAd() + " adında bir kulüp zaten var.");
            }
        }
    }

    // Bildirim alabilen kişiye mesaj gönderir
    private void bildir(BildirimGonderilebilir kisi, String mesaj) {
        if (kisi.bildirimAlabilirMi()) {
            kisi.bildirimGonder(mesaj);
        }
    }

    // Metni Türkçe kurallara göre küçük harfe çevirir
    private static String kucukHarf(String metin) {
        return metin.trim().toLowerCase(GirdiKontrol.TURKCE);
    }
}
