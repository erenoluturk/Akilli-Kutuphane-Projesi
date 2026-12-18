package kutuphane;

import java.io.Serializable;
import java.time.Year;

/**
 * Kütüphanedeki tüm ödünç verilebilir materyallerin ATA (soyut) sınıfı.
 * Kitap ve Dergi bu sınıftan kalıtım alır.
 *
 * - abstract: Bu sınıftan doğrudan nesne üretilemez (new Materyal(...) yapılamaz).
 * - private alanlar: Veri gizliliği (kapsülleme). Dışarıdan sadece get/set metotlarıyla erişilir.
 * - Serializable: Nesnelerin dosyaya kaydedilebilmesini sağlar.
 */
public abstract class Materyal implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;          // final: bir kez atanır, sonradan değiştirilemez
    private String ad;
    private int yayinYili;
    private boolean oduncte;

    // Kurucu metot: nesne oluşturulurken verileri doğrular
    public Materyal(int id, String ad, int yayinYili) throws KutuphaneException {
        this.id = id;
        setAd(ad);
        setYayinYili(yayinYili);
        this.oduncte = false;
    }

    // ---------- Soyut metotlar: her alt sınıf kendine göre doldurmak ZORUNDA ----------
    public abstract String getTur();            // "Kitap" / "Dergi"
    public abstract int getOduncSuresiGun();    // kaç gün ödünç verilebilir
    public abstract double getGunlukCeza();     // gecikme cezası (TL/gün)
    public abstract String getDetay();          // kitapta yazar, dergide sayı numarası

    // ---------- Getter / Setter ----------
    public int getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) throws KutuphaneException {
        if (ad == null || ad.trim().isEmpty()) {
            throw new KutuphaneException("Materyal adı boş bırakılamaz!");
        }
        this.ad = ad.trim();
    }

    public int getYayinYili() {
        return yayinYili;
    }

    public void setYayinYili(int yayinYili) throws KutuphaneException {
        int buYil = Year.now().getValue();
        if (yayinYili < 1450 || yayinYili > buYil) {
            throw new KutuphaneException("Yayın yılı 1450 ile " + buYil + " arasında olmalıdır!");
        }
        this.yayinYili = yayinYili;
    }

    public boolean isOduncte() {
        return oduncte;
    }

    // public DEĞİL: sadece aynı paketteki Kutuphane sınıfı durumu değiştirebilir
    void setOduncte(boolean oduncte) {
        this.oduncte = oduncte;
    }
}
