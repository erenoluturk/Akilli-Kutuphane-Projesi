package kutuphane;

/**
 * Projeye özel istisna (exception) sınıfı.
 * Kullanıcının hatalı işlem yaptığı durumlarda (boş alan, zaten ödünçte olan kitap vb.)
 * fırlatılır ve arayüzde try-catch ile yakalanıp kullanıcıya mesaj olarak gösterilir.
 */
public class KutuphaneException extends Exception {

    public KutuphaneException(String mesaj) {
        super(mesaj);
    }
}
