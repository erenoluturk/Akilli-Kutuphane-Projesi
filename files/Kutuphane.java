package kutuphane;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Sistemin "beyni": tüm iş kuralları burada.
 * Arayüzden (Swing) tamamen bağımsızdır; arayüz sadece bu sınıfın metotlarını çağırır.
 * Bu ayrım kodu modüler yapar: aynı sınıf ileride konsol ya da web arayüzüyle de kullanılabilir.
 */
public class Kutuphane {

    public static final int MAKS_ODUNC = 3;   // iş kuralı: bir üye en fazla 3 materyal alabilir

    private ArrayList<Materyal> materyaller = new ArrayList<>();
    private ArrayList<Uye> uyeler = new ArrayList<>();
    private ArrayList<OduncIslemi> islemler = new ArrayList<>();

    // Sistem tarihi. Sunumda gecikmeyi gösterebilmek için simülasyonla ileri alınabilir.
    private LocalDate bugun = LocalDate.now();

    // ===================== MATERYAL İŞLEMLERİ =====================

    /**
     * Arayüzden gelen METİN verilerini doğrulayıp yeni materyal ekler.
     * tur bilgisine göre switch ile doğru alt sınıftan nesne üretilir.
     */
    public Materyal materyalEkle(String tur, String ad, String detay, String yilMetni)
            throws KutuphaneException {

        int yil;
        try {
            yil = Integer.parseInt(yilMetni.trim());
        } catch (NumberFormatException e) {
            throw new KutuphaneException("Yayın yılı sadece rakamlardan oluşmalıdır!");
        }

        int id = yeniIdUret();
        Materyal yeni;

        switch (tur) {
            case "Kitap":
                yeni = new Kitap(id, ad, yil, detay);
                break;
            case "Dergi":
                int sayiNo;
                try {
                    sayiNo = Integer.parseInt(detay.trim());
                } catch (NumberFormatException e) {
                    throw new KutuphaneException("Dergi sayı numarası sadece rakam olmalıdır!");
                }
                yeni = new Dergi(id, ad, yil, sayiNo);
                break;
            default:
                throw new KutuphaneException("Bilinmeyen materyal türü: " + tur);
        }

        materyaller.add(yeni);
        return yeni;
    }

    // Kullanılmayan ilk ID'yi while döngüsüyle bulur
    private int yeniIdUret() {
        int id = 1;
        while (materyalBul(id) != null) {
            id++;
        }
        return id;
    }

    // Bulamazsa null döner (iç kullanım için)
    public Materyal materyalBul(int id) {
        for (Materyal m : materyaller) {
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
    }

    // Bulamazsa istisna fırlatır; böylece NullPointerException riski ortadan kalkar
    public Materyal materyalGetir(int id) throws KutuphaneException {
        Materyal m = materyalBul(id);
        if (m == null) {
            throw new KutuphaneException(id + " numaralı materyal bulunamadı!");
        }
        return m;
    }

    // Ad, yazar/detay veya tür içinde arama yapar (büyük-küçük harf duyarsız)
    public ArrayList<Materyal> ara(String aranan) {
        ArrayList<Materyal> sonuc = new ArrayList<>();
        String a = aranan.trim().toLowerCase();
        for (Materyal m : materyaller) {
            if (m.getAd().toLowerCase().contains(a)
                    || m.getDetay().toLowerCase().contains(a)
                    || m.getTur().toLowerCase().contains(a)) {
                sonuc.add(m);
            }
        }
        return sonuc;
    }

    // ===================== ÜYE İŞLEMLERİ =====================

    private Uye uyeBulVeyaKaydet(String uyeNo, String adSoyad) throws KutuphaneException {
        for (Uye u : uyeler) {
            if (u.getUyeNo().equals(uyeNo.trim())) {
                return u;   // üye zaten kayıtlı
            }
        }
        Uye yeni = new Uye(uyeNo, adSoyad);  // doğrulama Uye kurucusunda yapılır
        uyeler.add(yeni);
        return yeni;
    }

    private int aktifOduncSayisi(Uye uye) {
        int sayac = 0;
        for (OduncIslemi i : islemler) {
            if (i.aktifMi() && i.getUye() == uye) {
                sayac++;
            }
        }
        return sayac;
    }

    private boolean gecikmisMateryaliVar(Uye uye) {
        for (OduncIslemi i : islemler) {
            if (i.aktifMi() && i.getUye() == uye && i.gecikmeGunu(bugun) > 0) {
                return true;
            }
        }
        return false;
    }

    // ===================== ÖDÜNÇ / İADE =====================

    public OduncIslemi oduncVer(int materyalId, String uyeNo, String uyeAd) throws KutuphaneException {
        Materyal m = materyalGetir(materyalId);

        if (m.isOduncte()) {
            throw new KutuphaneException("\"" + m.getAd() + "\" zaten ödünç verilmiş!");
        }

        Uye uye = uyeBulVeyaKaydet(uyeNo, uyeAd);

        // İş kuralı 1: gecikmiş materyali olan üye yeni materyal alamaz
        if (gecikmisMateryaliVar(uye)) {
            throw new KutuphaneException(uye.getAdSoyad()
                    + " adlı üyenin teslim tarihi geçmiş materyali var. Önce iade etmelidir!");
        }
        // İş kuralı 2: en fazla MAKS_ODUNC adet
        if (aktifOduncSayisi(uye) >= MAKS_ODUNC) {
            throw new KutuphaneException(uye.getAdSoyad() + " en fazla "
                    + MAKS_ODUNC + " materyal alabilir!");
        }

        OduncIslemi islem = new OduncIslemi(m, uye, bugun);
        m.setOduncte(true);
        islemler.add(islem);
        return islem;
    }

    public OduncIslemi iadeAl(int materyalId) throws KutuphaneException {
        Materyal m = materyalGetir(materyalId);
        if (!m.isOduncte()) {
            throw new KutuphaneException("\"" + m.getAd() + "\" zaten kütüphanede!");
        }
        OduncIslemi islem = aktifIslem(m);
        if (islem == null) {
            throw new KutuphaneException("Bu materyale ait ödünç kaydı bulunamadı!");
        }
        islem.iadeEt(bugun);
        m.setOduncte(false);
        return islem;
    }

    // Bir materyalin şu an devam eden ödünç kaydını döndürür
    public OduncIslemi aktifIslem(Materyal m) {
        for (OduncIslemi i : islemler) {
            if (i.aktifMi() && i.getMateryal() == m) {
                return i;
            }
        }
        return null;
    }

    // Teslim tarihi geçmiş tüm aktif ödünçler (otomatik kontrolde kullanılır)
    public ArrayList<OduncIslemi> gecikenleriBul() {
        ArrayList<OduncIslemi> liste = new ArrayList<>();
        for (OduncIslemi i : islemler) {
            if (i.aktifMi() && i.gecikmeGunu(bugun) > 0) {
                liste.add(i);
            }
        }
        return liste;
    }

    // ===================== İSTATİSTİK & TARİH =====================

    public int toplamSayisi() {
        return materyaller.size();
    }

    public int oduncteSayisi() {
        int s = 0;
        for (Materyal m : materyaller) {
            if (m.isOduncte()) s++;
        }
        return s;
    }

    public ArrayList<Materyal> getMateryaller() {
        return new ArrayList<>(materyaller);  // kopya döner: dışarıdan liste bozulamaz
    }

    public LocalDate getBugun() {
        return bugun;
    }

    public void gunIlerlet(int gun) {
        bugun = bugun.plusDays(gun);
    }

    // ===================== DOSYAYA KAYDET / YÜKLE =====================

    public void kaydet(String dosyaAdi) throws KutuphaneException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(dosyaAdi))) {
            out.writeObject(materyaller);
            out.writeObject(uyeler);
            out.writeObject(islemler);
        } catch (IOException e) {
            throw new KutuphaneException("Veriler kaydedilemedi: " + e.getMessage());
        }
    }

    /** Dosya yoksa false döner, varsa verileri yükleyip true döner. */
    @SuppressWarnings("unchecked")
    public boolean yukle(String dosyaAdi) throws KutuphaneException {
        File dosya = new File(dosyaAdi);
        if (!dosya.exists()) {
            return false;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(dosya))) {
            materyaller = (ArrayList<Materyal>) in.readObject();
            uyeler = (ArrayList<Uye>) in.readObject();
            islemler = (ArrayList<OduncIslemi>) in.readObject();
            return true;
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new KutuphaneException("Kayıt dosyası okunamadı (bozuk olabilir): " + e.getMessage());
        }
    }

    public void ornekVeriYukle() {
        try {
            materyalEkle("Kitap", "Java ile Nesne Tabanlı Programlama", "Ahmet Yılmaz", "2021");
            materyalEkle("Kitap", "Veri Yapıları ve Algoritmalar", "Ali Kaya", "2019");
            materyalEkle("Kitap", "Temiz Kod", "Robert C. Martin", "2008");
            materyalEkle("Dergi", "Bilim ve Teknik", "684", "2024");
            materyalEkle("Dergi", "Bilişim Dünyası", "112", "2025");
        } catch (KutuphaneException e) {
            System.err.println("Örnek veri eklenemedi: " + e.getMessage());
        }
    }
}
