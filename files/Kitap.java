package kutuphane;

/**
 * Materyal sınıfından kalıtım alan Kitap sınıfı.
 * Ata sınıfın soyut metotlarını kendi kurallarına göre doldurur (polimorfizm).
 */
public class Kitap extends Materyal {

    private static final long serialVersionUID = 1L;

    private String yazar;

    public Kitap(int id, String ad, int yayinYili, String yazar) throws KutuphaneException {
        super(id, ad, yayinYili);   // önce ata sınıfın kurucusu çalışır
        setYazar(yazar);
    }

    public String getYazar() {
        return yazar;
    }

    public void setYazar(String yazar) throws KutuphaneException {
        if (yazar == null || yazar.trim().isEmpty()) {
            throw new KutuphaneException("Yazar adı boş bırakılamaz!");
        }
        this.yazar = yazar.trim();
    }

    @Override
    public String getTur() {
        return "Kitap";
    }

    @Override
    public int getOduncSuresiGun() {
        return 15;  // kitaplar 15 gün ödünç verilir
    }

    @Override
    public double getGunlukCeza() {
        return 2.0; // günlük 2 TL gecikme cezası
    }

    @Override
    public String getDetay() {
        return yazar;
    }
}
