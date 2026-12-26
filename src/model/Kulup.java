package model;

import exception.GecersizBilgiException;
import java.text.Collator;
import java.time.LocalDate;
import util.GirdiKontrol;

// Öğrenci kulübü
public class Kulup implements Comparable<Kulup> {

    private static final Collator TURKCE_SIRA = Collator.getInstance(GirdiKontrol.TURKCE);
    private static final String[][] KATEGORILER;
    private static int sonKulupNo = 0;

    // Kategori kodlarını ve adlarını hazırlar
    static {
        KATEGORILER = new String[][]{
                {"B", "Bilim"},
                {"S", "Spor"},
                {"K", "Kültür-Sanat"},
                {"T", "Teknoloji"}
        };
    }

    private final int kulupNo;
    private String ad;
    private char kategori;
    private LocalDate kurulusTarihi;
    private AkademikDanisman danisman;

    // Yeni kulüp oluşturur, numarayı sayaçtan verir
    public Kulup(String ad, char kategori, LocalDate kurulusTarihi) {
        this(sonKulupNo + 1, ad, kategori, kurulusTarihi);
    }

    // Numarası belli olan kulübü oluşturur, dosyadan yüklerken kullanılır
    public Kulup(int kulupNo, String ad, char kategori, LocalDate kurulusTarihi) {
        if (kulupNo < 1) {
            throw new GecersizBilgiException("Kulüp no 1'den küçük olamaz.");
        }
        this.kulupNo = kulupNo;
        setAd(ad);
        setKategori(kategori);
        setKurulusTarihi(kurulusTarihi);
        if (kulupNo > sonKulupNo) {
            sonKulupNo = kulupNo;
        }
    }

    // Kategori kodunun adını döndürür, kod yoksa null döndürür
    public static String kategoriAdiBul(char kod) {
        for (String[] satir : KATEGORILER) {
            if (satir[0].charAt(0) == kod) {
                return satir[1];
            }
        }
        return null;
    }

    // Kategorileri kullanıcıya gösterilecek tek satıra çevirir
    public static String kategoriListesi() {
        String liste = "";
        for (int i = 0; i < KATEGORILER.length; i++) {
            for (int j = 0; j < KATEGORILER[i].length; j++) {
                liste += KATEGORILER[i][j] + (j == 0 ? ": " : "  ");
            }
        }
        return liste.trim();
    }

    // Kulüp numarasını döndürür
    public int getKulupNo() {
        return kulupNo;
    }

    // Kulüp adını döndürür
    public String getAd() {
        return ad;
    }

    // Kulüp adı 3-50 karakter ise değiştirir
    public void setAd(String ad) {
        Kisi.metinKontrol(ad, "Kulüp adı", 3, 50);
        this.ad = ad.trim();
    }

    // Kategori kodunu döndürür
    public char getKategori() {
        return kategori;
    }

    // Kategori kodu tabloda varsa değiştirir
    public void setKategori(char kategori) {
        char kod = Character.toUpperCase(kategori);
        if (kategoriAdiBul(kod) == null) {
            throw new GecersizBilgiException("Geçersiz kategori. " + kategoriListesi());
        }
        this.kategori = kod;
    }

    // Kuruluş tarihini döndürür
    public LocalDate getKurulusTarihi() {
        return kurulusTarihi;
    }

    // Kuruluş tarihi gelecekte değilse değiştirir
    public void setKurulusTarihi(LocalDate kurulusTarihi) {
        if (kurulusTarihi == null || kurulusTarihi.isAfter(LocalDate.now())) {
            throw new GecersizBilgiException("Kuruluş tarihi boş veya gelecekte olamaz.");
        }
        this.kurulusTarihi = kurulusTarihi;
    }

    // Kulübün danışmanını döndürür, atanmadıysa null döndürür
    public AkademikDanisman getDanisman() {
        return danisman;
    }

    // Kulübün danışmanını değiştirir, null danışmanı kaldırır
    public void setDanisman(AkademikDanisman danisman) {
        this.danisman = danisman;
    }

    // Kulüpleri Türk alfabesine göre ada, ad aynıysa numaraya göre sıralar
    @Override
    public int compareTo(Kulup diger) {
        int sonuc = TURKCE_SIRA.compare(ad, diger.ad);
        return sonuc != 0 ? sonuc : Integer.compare(kulupNo, diger.kulupNo);
    }

    // Kulüp bilgilerini metne çevirir
    @Override
    public String toString() {
        return ad + " (kulüp no: " + kulupNo + ") | " + kategoriAdiBul(kategori)
                + " | Kuruluş: " + kurulusTarihi.format(GirdiKontrol.GUN_BICIMI)
                + " | Danışman: " + (danisman == null ? "atanmadı" : danisman.getUnvan() + " " + danisman.getTamAd());
    }
}
