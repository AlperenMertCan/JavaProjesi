ÜNİVERSİTE TOPLULUK YÖNETİM SİSTEMİ
BMT-209 Nesne Yönelimli Programlama Dönem Projesi

Öğrenci kulüplerinin üyelik, etkinlik ve bütçe takibini yapan, konsoldan
kullanılan bir Java programıdır.

GRUP ÜYELERİ
  Alperen Mert Can - 25181616014
  Muratcan Kudailğa - 25181616061

JAVA SÜRÜMÜ
  JDK 27 ile geliştirildi. JDK 17 ve üstünde derlenir.
  Program için ek kütüphane gerekmez.

DERLEME VE ÇALIŞTIRMA
  Komutlar proje kök klasöründe (src klasörünün bulunduğu yerde) çalıştırılır.

  Derleme:     javac -encoding UTF-8 -sourcepath src -d out src/app/Main.java
  Çalıştırma:  java -cp out app.Main

INTELLIJ IDEA İLE
  1. File > Open ile proje kök klasörünü açın.
  2. File > Project Structure > Project bölümünde JDK 17 veya üstünü seçin.
  3. src klasörüne sağ tıklayıp Mark Directory as > Sources Root seçin.
  4. src/app/Main.java dosyasını açıp main metodunun yanındaki yeşil oka basın.

  Windows'ta komut satırı Türkçe karakterleri yanlış gösterebilir. Bu durumda
  programı IntelliJ konsolundan çalıştırın.

ANA MENÜ
  1. Kulüp işlemleri            Oluşturma, güncelleme, danışman atama, listeleme
  2. Üyelik işlemleri           Başvuru alma, onay veya ret, üye çıkarma
  3. Etkinlik işlemleri         Oluşturma, düzenleme, iptal, listeleme, JSON
  4. Etkinlik katılımı          Etkinliğe kayıt, kayıt silme, kontenjan
  5. Kulüp bütçesi              Gelir ve gider kaydı, bakiye, kulüp raporu
  6. Görev ve yönetim kurulu    Görev atama, görevden alma, kulüp kadrosu
  7. Arama                      Kulüp adı, kulüp kategorisi veya etkinlik
  8. Etkinlik katılım geçmişi   Bir öğrencinin katıldığı etkinlikler
  0. Çıkış                      Verileri kaydeder ve programı kapatır

VERİ DOSYALARI
  Veriler, programın çalıştırıldığı klasördeki veri/ klasöründe tutulur.
  Klasör yoksa program ilk kayıtta oluşturur. Dosyalar UTF-8'dir ve alanlar ;
  ile ayrılır.

  veri/kulup.txt       Kulüp ve üyelik verileri
  veri/etkinlik.txt    Etkinlikler ve katılımcıları
  veri/butce.txt       Gelir ve gider kayıtları
  veri/*.yedek         Bozuk satır bulunursa dosyanın o andaki hali
  veri/*.json          Etkinlik menüsünden dışa aktarılan veriler

  Veriler açılışta yüklenir, 30 saniyede bir ve çıkışta kaydedilir.

PAKET YAPISI
  app          Main ve Menu
  model        Kişi, kulüp, etkinlik ve bütçe sınıfları, interface'ler
  service      KulupService, EtkinlikService, SistemYoneticisi
  util         GirdiKontrol, DosyaIslemleri, Depo
  exception    GecersizBilgiException, KontenjanDoluException
  thread       OtomatikKayitThread, HatirlatmaTask

TESTLER (İSTEĞE BAĞLI)
  Testler test/ klasöründedir ve JUnit 5 kullanır. Programı derlemek ve
  çalıştırmak için gerekli değildir.

  1. junit-platform-console-standalone-1.14.5.jar dosyasını indirin:
     https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.14.5/
  2. Dosyayı junit.jar adıyla proje klasörünün bir üstündeki klasöre koyun.
  3. Linux ve macOS:
     javac -encoding UTF-8 -cp ../junit.jar -sourcepath src:test -d out/test test/service/EtkinlikServiceTest.java test/service/KulupServiceTest.java test/util/DosyaIslemleriTest.java test/util/DepoTest.java
     Windows (komut istemi):
     javac -encoding UTF-8 -cp ../junit.jar -sourcepath src;test -d out/test test/service/EtkinlikServiceTest.java test/service/KulupServiceTest.java test/util/DosyaIslemleriTest.java test/util/DepoTest.java
  4. java -jar ../junit.jar execute --class-path out/test --scan-class-path
