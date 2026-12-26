package model;

// Bildirim gönderilebilen kişiler için interface
public interface BildirimGonderilebilir {

    // Kişiye verilen mesajı gönderir
    void bildirimGonder(String mesaj);

    // Bildirimin gideceği iletişim bilgisini döndürür
    String iletisimBilgisi();

    // Kişinin şu an bildirim alıp alamayacağını döndürür
    boolean bildirimAlabilirMi();
}
