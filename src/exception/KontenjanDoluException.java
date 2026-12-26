package exception;

// Kontenjanı dolu etkinliğe kayıt yapılmak istendiğinde fırlatılan checked exception
public class KontenjanDoluException extends Exception {

    // Hata mesajını üst sınıfa iletir
    public KontenjanDoluException(String mesaj) {
        super(mesaj);
    }
}
