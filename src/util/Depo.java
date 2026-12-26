package util;

import exception.GecersizBilgiException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// Sıralanabilir kayıtları tutan generic depo
public class Depo<T extends Comparable<T>> {

    private final List<T> kayitlar;

    // Boş depo oluşturur
    public Depo() {
        this.kayitlar = new ArrayList<>();
    }

    // Depoya yeni kayıt ekler
    public void ekle(T kayit) {
        if (kayit == null) {
            throw new GecersizBilgiException("Boş kayıt eklenemez.");
        }
        kayitlar.add(kayit);
    }

    // Kayıtların kopyasını döndürür, asıl liste dışarıdan değiştirilemez
    public List<T> hepsi() {
        return new ArrayList<>(kayitlar);
    }

    // Kayıt sayısını döndürür
    public int boyut() {
        return kayitlar.size();
    }

    // Listenin doğal sırayla sıralanmış kopyasını döndürür
    public static <E extends Comparable<E>> List<E> siraliKopya(List<E> liste) {
        List<E> kopya = new ArrayList<>(liste);
        Collections.sort(kopya);
        return kopya;
    }

    // Listenin verilen ölçüte göre sıralanmış kopyasını döndürür
    public static <E> List<E> siraliKopya(List<E> liste, Comparator<? super E> olcut) {
        List<E> kopya = new ArrayList<>(liste);
        kopya.sort(olcut);
        return kopya;
    }

    // Her türden listeyi başlığıyla ve sıra numarasıyla yazar
    public static void yazdir(String baslik, List<?> liste) {
        System.out.println("\n--- " + baslik + " ---");
        if (liste.isEmpty()) {
            System.out.println("Kayıt bulunamadı.");
        }
        for (int i = 0; i < liste.size(); i++) {
            System.out.println((i + 1) + ". " + liste.get(i));
        }
    }
}
