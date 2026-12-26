package exception;

// Geçersiz bilgi girildiğinde fırlatılan unchecked exception
public class GecersizBilgiException extends RuntimeException {

    // Hata mesajını üst sınıfa iletir
    public GecersizBilgiException(String mesaj) {
        super(mesaj);
    }
}
