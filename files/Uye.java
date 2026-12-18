package kutuphane;

import java.io.Serializable;

/**
 * Kütüphaneden materyal ödünç alan üye (öğrenci).
 */
public class Uye implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String uyeNo;
    private String adSoyad;

    public Uye(String uyeNo, String adSoyad) throws KutuphaneException {
        if (uyeNo == null || !uyeNo.trim().matches("\\d+")) {
            throw new KutuphaneException("Üye numarası sadece rakamlardan oluşmalıdır!");
        }
        this.uyeNo = uyeNo.trim();
        setAdSoyad(adSoyad);
    }

    public String getUyeNo() {
        return uyeNo;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) throws KutuphaneException {
        if (adSoyad == null || adSoyad.trim().isEmpty()) {
            throw new KutuphaneException("Üye adı boş bırakılamaz!");
        }
        this.adSoyad = adSoyad.trim();
    }

    @Override
    public String toString() {
        return adSoyad + " (" + uyeNo + ")";
    }
}
