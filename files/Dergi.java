package kutuphane;

/**
 * Materyal sınıfından kalıtım alan Dergi sınıfı.
 * Kitaptan farklı olarak yazar yerine sayı numarası tutar,
 * ödünç süresi ve cezası da farklıdır.
 */
public class Dergi extends Materyal {

    private static final long serialVersionUID = 1L;

    private int sayiNo;

    public Dergi(int id, String ad, int yayinYili, int sayiNo) throws KutuphaneException {
        super(id, ad, yayinYili);
        setSayiNo(sayiNo);
    }

    public int getSayiNo() {
        return sayiNo;
    }

    public void setSayiNo(int sayiNo) throws KutuphaneException {
        if (sayiNo <= 0) {
            throw new KutuphaneException("Dergi sayı numarası 0'dan büyük olmalıdır!");
        }
        this.sayiNo = sayiNo;
    }

    @Override
    public String getTur() {
        return "Dergi";
    }

    @Override
    public int getOduncSuresiGun() {
        return 7;   // dergiler 7 gün ödünç verilir
    }

    @Override
    public double getGunlukCeza() {
        return 1.0;
    }

    @Override
    public String getDetay() {
        return "Sayı " + sayiNo;
    }
}
