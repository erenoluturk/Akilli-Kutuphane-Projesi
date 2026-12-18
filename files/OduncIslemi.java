package kutuphane;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Bir materyalin bir üyeye ödünç verilmesini temsil eder.
 * Materyal ve Uye nesnelerini bir araya getirir (nesneler arası ilişki / composition).
 */
public class OduncIslemi implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Materyal materyal;
    private final Uye uye;
    private final LocalDate alisTarihi;
    private final LocalDate sonTeslimTarihi;
    private LocalDate iadeTarihi;   // null ise kitap hâlâ üyede

    public OduncIslemi(Materyal materyal, Uye uye, LocalDate alisTarihi) {
        this.materyal = materyal;
        this.uye = uye;
        this.alisTarihi = alisTarihi;
        // Son teslim tarihi materyalin türüne göre otomatik hesaplanır (polimorfizm)
        this.sonTeslimTarihi = alisTarihi.plusDays(materyal.getOduncSuresiGun());
    }

    public boolean aktifMi() {
        return iadeTarihi == null;
    }

    // Kaç gün geciktiğini hesaplar; gecikme yoksa 0 döner
    public long gecikmeGunu(LocalDate bugun) {
        LocalDate bitis = aktifMi() ? bugun : iadeTarihi;
        long fark = ChronoUnit.DAYS.between(sonTeslimTarihi, bitis);
        return Math.max(0, fark);
    }

    public double cezaHesapla(LocalDate bugun) {
        return gecikmeGunu(bugun) * materyal.getGunlukCeza();
    }

    void iadeEt(LocalDate tarih) {
        this.iadeTarihi = tarih;
    }

    public Materyal getMateryal() {
        return materyal;
    }

    public Uye getUye() {
        return uye;
    }

    public LocalDate getAlisTarihi() {
        return alisTarihi;
    }

    public LocalDate getSonTeslimTarihi() {
        return sonTeslimTarihi;
    }

    public LocalDate getIadeTarihi() {
        return iadeTarihi;
    }
}
