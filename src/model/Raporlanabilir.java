package model;

import java.time.LocalDate;

// Raporda gösterilebilen kayıtlar için interface
public interface Raporlanabilir {

    // Raporda görünecek başlığı döndürür
    String raporBasligi();

    // Raporda görünecek ayrıntıyı döndürür
    String raporDetayi();

    // Kaydın rapordaki tarihini döndürür
    LocalDate raporTarihi();
}
