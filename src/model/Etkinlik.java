package model;

import exception.GecersizBilgiException;
import exception.KontenjanDoluException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import util.GirdiKontrol;

// Bütün etkinlik türlerinin ortak üst sınıfı
public abstract class Etkinlik implements KayitOlunabilir, Raporlanabilir, Comparable<Etkinlik> {

    public static final int MAKS_KONTENJAN = 500;

    private static int sonNo = 0;

    private final int etkinlikNo;
    private final int kulupNo;
    private String ad;
    private String yer;
    private LocalDateTime tarih;
    private short kontenjan;
    private boolean iptalEdildi;
    private final List<String> katilimcilar;

    // Yeni etkinlik oluşturur, numarayı otomatik verir
    protected Etkinlik(int kulupNo, String ad, String yer, LocalDateTime tarih, int kontenjan) {
        this(sonNo + 1, kulupNo, ad, yer, tarih, kontenjan);
    }

    // Dosyadan okunan etkinliği kendi numarasıyla oluşturur
    protected Etkinlik(int etkinlikNo, int kulupNo, String ad, String yer, LocalDateTime tarih, int kontenjan) {
        this.etkinlikNo = etkinlikNo;
        this.kulupNo = kulupNo;
        this.katilimcilar = new ArrayList<>();
        setAd(ad);
        setYer(yer);
        setTarih(tarih);
        setKontenjan(kontenjan);
        sonNo = Math.max(sonNo, etkinlikNo);
    }

    // Etkinlik türünün adını döndürür
    public abstract String turAdi();

    // Hatırlatmanın etkinlikten kaç gün önce yapılacağını döndürür
    public abstract int hatirlatmaGunu();

    // Etkinliği dosyaya yazılacak satıra çevirir
    public abstract String dosyaSatiri();

    // Bütün türlerde ortak olan alanları dosya satırına çevirir, alt sınıflar sonuna kendi alanlarını ekler
    protected String ortakSatir() {
        return turAdi() + ";" + etkinlikNo + ";" + kulupNo + ";" + ad + ";" + yer + ";" + tarih + ";"
                + kontenjan + ";" + iptalEdildi + ";" + String.join(",", katilimcilar);
    }

    // Öğrenciyi etkinliğe ekler; final, çünkü alt sınıflar kontenjan kuralını değiştirememeli
    @Override
    public final void katilimciEkle(String ogrenciNo) throws KontenjanDoluException {
        if (ogrenciNo == null || ogrenciNo.isBlank()) {
            throw new GecersizBilgiException("Öğrenci numarası boş olamaz.");
        }
        if (katilimcilar.contains(ogrenciNo)) {
            throw new GecersizBilgiException(ogrenciNo + " numaralı öğrenci bu etkinliğe zaten kayıtlı.");
        }
        if (bosKontenjan() <= 0) {
            throw new KontenjanDoluException(ad + " etkinliğinin kontenjanı dolu (" + kontenjan + ").");
        }
        katilimcilar.add(ogrenciNo);
    }

    // Öğrenciyi etkinlikten çıkarır
    @Override
    public boolean katilimciCikar(String ogrenciNo) {
        return katilimcilar.remove(ogrenciNo);
    }

    // Kalan boş yer sayısını hesaplar
    @Override
    public int bosKontenjan() {
        return kontenjan - katilimcilar.size();
    }

    // Kontenjanın yüzde kaçının dolduğunu hesaplar
    public float dolulukYuzdesi() {
        return (float) katilimcilar.size() / kontenjan * 100;
    }

    // Etkinliğe kalan gün sayısını hesaplar, geçmiş etkinlikte negatif olur
    public long kacGunKaldi() {
        return ChronoUnit.DAYS.between(LocalDate.now(), tarih.toLocalDate());
    }

    // Rapor başlığını döndürür
    @Override
    public String raporBasligi() {
        return turAdi() + " Etkinlik: " + ad;
    }

    // Doluluk bilgisini rapor için döndürür
    @Override
    public String raporDetayi() {
        return String.format(GirdiKontrol.TURKCE, "%d/%d katılımcı, doluluk %%%.1f",
                katilimcilar.size(), kontenjan, dolulukYuzdesi()) + (iptalEdildi ? ", iptal edildi" : "");
    }

    // Etkinliğin gününü rapor için döndürür
    @Override
    public LocalDate raporTarihi() {
        return tarih.toLocalDate();
    }

    // Etkinlikleri tarihe göre sıralar
    @Override
    public int compareTo(Etkinlik diger) {
        return tarih.compareTo(diger.tarih);
    }

    // Etkinlik numarasını döndürür
    public int getEtkinlikNo() {
        return etkinlikNo;
    }

    // Etkinliği düzenleyen kulübün numarasını döndürür
    public int getKulupNo() {
        return kulupNo;
    }

    // Etkinlik adını döndürür
    public String getAd() {
        return ad;
    }

    // Etkinlik adını kontrol ederek değiştirir
    public void setAd(String ad) {
        if (ad == null || ad.isBlank()) {
            throw new GecersizBilgiException("Etkinlik adı boş olamaz.");
        }
        this.ad = ad;
    }

    // Etkinlik yerini döndürür
    public String getYer() {
        return yer;
    }

    // Etkinlik yerini kontrol ederek değiştirir
    public void setYer(String yer) {
        if (yer == null || yer.isBlank()) {
            throw new GecersizBilgiException("Etkinlik yeri boş olamaz.");
        }
        this.yer = yer;
    }

    // Etkinlik tarihini döndürür
    public LocalDateTime getTarih() {
        return tarih;
    }

    // Etkinlik tarihini kontrol ederek değiştirir
    public void setTarih(LocalDateTime tarih) {
        if (tarih == null) {
            throw new GecersizBilgiException("Etkinlik tarihi boş olamaz.");
        }
        this.tarih = tarih;
    }

    // Kontenjanı döndürür
    public short getKontenjan() {
        return kontenjan;
    }

    // Kontenjanı kontrol ederek değiştirir, katılımcı sayısının altına inemez
    public void setKontenjan(int kontenjan) {
        if (kontenjan < 1 || kontenjan > MAKS_KONTENJAN) {
            throw new GecersizBilgiException("Kontenjan 1 ile " + MAKS_KONTENJAN + " arasında olmalı.");
        }
        if (kontenjan < katilimcilar.size()) {
            throw new GecersizBilgiException("Kontenjan, kayıtlı katılımcı sayısından (" + katilimcilar.size() + ") az olamaz.");
        }
        this.kontenjan = (short) kontenjan;
    }

    // Etkinliğin iptal edilip edilmediğini döndürür
    public boolean isIptalEdildi() {
        return iptalEdildi;
    }

    // Etkinliğin iptal durumunu değiştirir
    public void setIptalEdildi(boolean iptalEdildi) {
        this.iptalEdildi = iptalEdildi;
    }

    // Katılımcı listesinin kopyasını döndürür, asıl liste dışarıdan değiştirilemez
    public List<String> getKatilimcilar() {
        return new ArrayList<>(katilimcilar);
    }

    // Etkinliğin ortak bilgilerini ekranda gösterilecek metne çevirir
    @Override
    public String toString() {
        return "[" + etkinlikNo + "] " + turAdi() + " | " + ad + " | " + yer + " | "
                + tarih.format(GirdiKontrol.TARIH_BICIMI) + " | " + katilimcilar.size() + "/" + kontenjan
                + (iptalEdildi ? " | İPTAL" : "");
    }
}
