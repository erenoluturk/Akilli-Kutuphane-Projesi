# Akıllı Kütüphane Takip Sistemi — Açıklama

## IntelliJ IDEA'da çalıştırma

1. IntelliJ'de **File → New → Project** ile yeni bir Java projesi oluşturun (JDK 17 veya üzeri; build system: IntelliJ).
2. Projedeki `src` klasörüne sağ tıklayın → **New → Package** → adı `kutuphane`.
3. Bu klasördeki 9 `.java` dosyasını o paketin içine sürükleyin (ya da her birini oluşturup içeriğini yapıştırın).
4. `Main.java` dosyasını açıp `main` metodunun yanındaki yeşil ▶ düğmesine basın.
5. Türkçe karakter sorunu olursa: **Settings → Editor → File Encodings** altında her şeyi `UTF-8` yapın.

İlk açılışta 5 örnek materyal eklenir. Program kapanırken veriler proje klasörüne `kutuphane_verileri.dat` dosyasına kaydedilir, bir sonraki açılışta geri yüklenir.

## Sınıf yapısı

```
Materyal (abstract)            ← ata sınıf: id, ad, yayınYılı, ödünçte mi
 ├── Kitap                     ← + yazar        (15 gün, 2 TL/gün ceza)
 └── Dergi                     ← + sayı no      (7 gün, 1 TL/gün ceza)
Uye                            ← üye no, ad soyad
OduncIslemi                    ← Materyal + Uye + alış / son teslim / iade tarihi
Kutuphane                      ← TÜM iş kuralları (arayüzden bağımsız)
KutuphaneException             ← projeye özel istisna
KutuphaneArayuz                ← Swing arayüzü (sadece Kutuphane'yi çağırır)
Main                           ← başlangıç noktası
```

Her dosyanın ne yaptığı:

**Materyal.java** soyut sınıftır, yani `new Materyal()` yazılamaz. Ortak alanları `private` tutar, dışarıya sadece getter/setter açar. Setter'lar veriyi doğrular (ad boş olamaz, yıl 1450 ile bu yıl arasında olmalı); hatalıysa `KutuphaneException` fırlatır. `getTur()`, `getOduncSuresiGun()`, `getGunlukCeza()`, `getDetay()` metotları soyuttur, her alt sınıf kendine göre doldurur. `setOduncte()` bilerek `public` yapılmadı: kitabın durumunu sadece `Kutuphane` sınıfı değiştirebilsin diye.

**Kitap.java / Dergi.java** `extends Materyal` ile kalıtım alır, kurucularında önce `super(...)` çağrılır. Soyut metotları `@Override` ile farklı doldururlar. Bu sayede `OduncIslemi` içinde `materyal.getOduncSuresiGun()` yazıldığında, nesne kitapsa 15, dergiyse 7 döner. Bu **polimorfizmdir**.

**Uye.java** üye numarasının sadece rakamlardan oluştuğunu `matches("\\d+")` ile kontrol eder.

**OduncIslemi.java** bir materyali bir üyeye bağlar. Son teslim tarihini materyalin türüne göre otomatik hesaplar, `gecikmeGunu()` ve `cezaHesapla()` metotlarını içerir. Tarihler için `java.time.LocalDate` kullanılır.

**Kutuphane.java** sistemin beynidir. Önemli noktalar:
- `materyalEkle()`: arayüzden gelen metni `Integer.parseInt` ile sayıya çevirir, hata olursa `NumberFormatException`'ı yakalar; türe göre **switch** ile Kitap ya da Dergi nesnesi üretir.
- `yeniIdUret()`: kullanılmayan ilk ID'yi **while** döngüsüyle bulur.
- `materyalGetir()`: bulamazsa `null` yerine istisna fırlatır, böylece NullPointerException riski yok (eski koddaki `kitapBul` bu riski taşıyordu).
- `oduncVer()` iş kuralları: zaten ödünçteyse verilmez; üyenin gecikmiş materyali varsa yenisini alamaz; bir üye en fazla 3 materyal alabilir.
- `kaydet()` / `yukle()`: nesneleri dosyaya yazar ve okur; `IOException`, `ClassNotFoundException` try-catch ile yakalanır.
- `getMateryaller()` listenin **kopyasını** döner ki dışarıdan liste bozulamasın.

**KutuphaneArayuz.java** iş kuralı içermez. Her buton `Kutuphane`'deki bir metodu `try` içinde çağırır, `catch (KutuphaneException ex)` ile hatayı mesaj kutusunda gösterir. Program hiçbir hatalı girişte çökmez.

## Yenilikçi ("akıllı") özellikler

1. **Otomatik gecikme takibi:** `javax.swing.Timer` her 10 saniyede bir teslim tarihi geçmiş materyalleri tarar ve İşlem Geçmişi'ne yazar. Yönergedeki "saatlik otomatik tetiklenme" örneğinin karşılığıdır; gerçek kullanımda süre 1 saat yapılabilir.
2. **Renkli durum göstergesi:** Tablo satırları rafta (beyaz), ödünçte (sarı), gecikmiş (kırmızı) olarak boyanır.
3. **Otomatik ceza hesabı:** Gecikmeli iadede gün × günlük ceza hesaplanır, tür başına farklıdır.
4. **RFID/QR hızlı okutma simülasyonu:** ID yazıp Enter'a basınca materyal raftaysa ödünç verilir, ödünçteyse iade alınır. Gerçekte bu alana bir barkod/RFID okuyucu bağlanır (okuyucular klavye gibi çalışır ve sonunda Enter gönderir).
5. **Zaman simülasyonu:** Sunumda gecikmeyi göstermek için sistem tarihi +1 / +7 gün ileri alınabilir.

## Rubriğe göre nerede ne var

| Kriter | Projede karşılığı |
|---|---|
| Sınıf hiyerarşisi, kurucu metotlar, veri gizliliği | `Materyal` → `Kitap`/`Dergi`, tüm alanlar `private`, doğrulayan setter'lar, `super(...)` |
| Modülerlik | İş mantığı `Kutuphane`'de, arayüz `KutuphaneArayuz`'de, ayrı ayrı |
| try-catch | `materyalEkle`, `kaydet`, `yukle`, `hizliOkut` ve arayüzdeki tüm olaylar; özel `KutuphaneException` |
| if-else / switch / for / while | iş kuralları / `materyalEkle` / tüm aramalar / `yeniIdUret` |
| Yenilikçilik | Timer ile otomatik takip, RFID simülasyonu, ceza hesabı |

## Sunumda deneme senaryosu (birim test)

1. Yayın yılına `abc` yazıp ekle → "sadece rakam" uyarısı (çökme yok).
2. Bir kitabı seçip üye no `101`, adı girip ödünç ver → satır sarı olur.
3. Aynı kitabı tekrar ödünç vermeyi dene → "zaten ödünç verilmiş" uyarısı.
4. Üye no'ya `12a` yaz → "sadece rakam" uyarısı.
5. **+7 gün** düğmesine 3 kez bas → satır kırmızı olur, İşlem Geçmişi'nde otomatik gecikme uyarısı çıkar.
6. Aynı üyeye başka kitap vermeyi dene → "gecikmiş materyali var" uyarısı.
7. Hızlı okutma alanına o kitabın ID'sini yazıp Enter → iade alınır, ceza gösterilir.
8. Programı kapatıp aç → veriler geri gelir.

## Savunmada sorulabilecek sorular

- *Materyal neden abstract?* Kütüphanede "sadece materyal" diye bir şey yoktur; her zaman kitap ya da dergidir. Ortak özellikleri bir yerde toplayıp tekrar yazmamak için.
- *setOduncte neden public değil?* Durumu sadece iş kurallarını kontrol eden `Kutuphane` değiştirebilsin; arayüz doğrudan değiştirip kuralı atlatamasın.
- *Neden kendi exception sınıfınız var?* Kullanıcı hatalarını (bizim kurallarımız) programlama hatalarından ayırmak ve arayüzde tek bir `catch` ile göstermek için.
- *Polimorfizm nerede?* `getOduncSuresiGun()` ve `getGunlukCeza()`: aynı metot çağrısı nesnenin türüne göre farklı sonuç verir.

## Rapor için not

Yönergede "Üretken Yapay Zekâ Kullanımı" %20'lik ayrı bir kriter ve hoca bu araçların bilinçli kullanılmasını istiyor. Raporun 6. bölümüne Claude'u nasıl kullandığınızı (mevcut kodunuzun rubriğe göre incelenmesi, sınıf hiyerarşisinin yeniden tasarlanması, hata yönetiminin eklenmesi) açıkça yazmanız hem dürüst hem de puan getiren yol.
