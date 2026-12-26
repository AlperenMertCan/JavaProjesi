package model;

import exception.KontenjanDoluException;

// Öğrencilerin kayıt olabildiği kayıtlar için interface
public interface KayitOlunabilir {

    // Öğrenciyi katılımcı olarak ekler, yer yoksa exception fırlatır
    void katilimciEkle(String ogrenciNo) throws KontenjanDoluException;

    // Öğrenciyi katılımcılardan çıkarır, kayıtlı değilse false döndürür
    boolean katilimciCikar(String ogrenciNo);

    // Kalan boş yer sayısını döndürür
    int bosKontenjan();
}
