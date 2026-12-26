package service;

import java.util.ArrayList;
import java.util.List;
import model.Kulup;
import model.Ogrenci;

// Kulüp, üyelik ve başvuru işlemleri
public class KulupService {

    // Numarası verilen kulübü bulur, yoksa null döndürür
    public Kulup kulupBul(int kulupNo) {
        return null;
    }

    // Numarası verilen öğrenciyi bulur, yoksa null döndürür
    public Ogrenci ogrenciBul(String ogrenciNo) {
        return null;
    }

    // Kayıtları dosyaya yazılacak satırlara çevirir
    public synchronized List<String> kayitSatirlari() {
        return new ArrayList<>();
    }

    // Dosyadan okunan bir satırı sisteme yükler
    public synchronized void satirYukle(String satir) {
    }
}
