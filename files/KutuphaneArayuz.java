package kutuphane;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Uygulamanın grafik arayüzü (Swing).
 * Bu sınıf iş kuralı İÇERMEZ; sadece kullanıcıdan veri alır, Kutuphane sınıfını çağırır
 * ve oluşan istisnaları try-catch ile yakalayıp mesaj olarak gösterir.
 */
public class KutuphaneArayuz extends JFrame {

    private static final String KAYIT_DOSYASI = "kutuphane_verileri.dat";
    private static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    // Renk paleti
    private static final Color KOYU_YESIL = new Color(31, 77, 58);
    private static final Color ZEMIN = new Color(244, 246, 243);
    private static final Color GECIKME_RENGI = new Color(250, 214, 210);
    private static final Color ODUNC_RENGI = new Color(253, 239, 204);

    private final Kutuphane kutuphane = new Kutuphane();

    // Materyal ekleme alanları
    private final JComboBox<String> cmbTur = new JComboBox<>(new String[]{"Kitap", "Dergi"});
    private final JTextField txtAd = new JTextField();
    private final JLabel lblDetay = new JLabel("Yazar:");
    private final JTextField txtDetay = new JTextField();
    private final JTextField txtYil = new JTextField();

    // Ödünç alanları
    private final JTextField txtUyeNo = new JTextField();
    private final JTextField txtUyeAd = new JTextField();
    private final JTextField txtOkut = new JTextField();

    // Arama ve tablo
    private final JTextField txtAra = new JTextField();
    private DefaultTableModel model;
    private JTable tablo;

    // Bilgi alanları
    private final JLabel lblTarih = new JLabel();
    private final JLabel lblIstatistik = new JLabel();
    private final DefaultListModel<String> logModel = new DefaultListModel<>();

    private int sonGecikmeSayisi = -1;  // otomatik kontrolde aynı uyarıyı tekrar yazmamak için

    public KutuphaneArayuz() {
        setTitle("Akıllı Kütüphane Takip Sistemi");
        setSize(1150, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(ZEMIN);

        add(ustPanelOlustur(), BorderLayout.NORTH);
        add(solPanelOlustur(), BorderLayout.WEST);
        add(ortaPanelOlustur(), BorderLayout.CENTER);
        add(logPanelOlustur(), BorderLayout.EAST);

        verileriYukle();
        tabloyuGuncelle(kutuphane.getMateryaller());
        otomatikKontrolBaslat();

        // Pencere kapanırken verileri dosyaya kaydet
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                kapat();
            }
        });
    }

    // ========================= PANELLER =========================

    private JPanel ustPanelOlustur() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(KOYU_YESIL);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel baslik = new JLabel("Akıllı Kütüphane Takip Sistemi");
        baslik.setForeground(Color.WHITE);
        baslik.setFont(new Font("SansSerif", Font.BOLD, 22));

        lblTarih.setForeground(new Color(220, 235, 225));
        lblTarih.setFont(new Font("SansSerif", Font.PLAIN, 14));

        panel.add(baslik, BorderLayout.WEST);
        panel.add(lblTarih, BorderLayout.EAST);
        return panel;
    }

    private JPanel solPanelOlustur() {
        JPanel sol = new JPanel();
        sol.setLayout(new BoxLayout(sol, BoxLayout.Y_AXIS));
        sol.setBackground(ZEMIN);
        sol.setPreferredSize(new Dimension(260, 0));
        sol.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 0));

        // --- Materyal ekleme ---
        JPanel ekle = new JPanel(new GridLayout(0, 1, 4, 4));
        ekle.setBorder(BorderFactory.createTitledBorder("Yeni Materyal"));
        JButton btnEkle = new JButton("Materyal ekle");
        ekle.add(new JLabel("Tür:"));
        ekle.add(cmbTur);
        ekle.add(new JLabel("Ad:"));
        ekle.add(txtAd);
        ekle.add(lblDetay);
        ekle.add(txtDetay);
        ekle.add(new JLabel("Yayın yılı:"));
        ekle.add(txtYil);
        ekle.add(btnEkle);

        // Tür değişince etiket değişir (Kitap → Yazar, Dergi → Sayı No)
        cmbTur.addActionListener(e ->
                lblDetay.setText(cmbTur.getSelectedItem().equals("Kitap") ? "Yazar:" : "Sayı no:"));
        btnEkle.addActionListener(e -> materyalEkle());

        // --- Ödünç / iade ---
        JPanel odunc = new JPanel(new GridLayout(0, 1, 4, 4));
        odunc.setBorder(BorderFactory.createTitledBorder("Ödünç / İade (tablodan seçin)"));
        JButton btnOdunc = new JButton("Ödünç ver");
        JButton btnIade = new JButton("İade al");
        odunc.add(new JLabel("Üye no:"));
        odunc.add(txtUyeNo);
        odunc.add(new JLabel("Üye adı soyadı:"));
        odunc.add(txtUyeAd);
        odunc.add(btnOdunc);
        odunc.add(btnIade);
        btnOdunc.addActionListener(e -> seciliyeIslemYap(true));
        btnIade.addActionListener(e -> seciliyeIslemYap(false));

        // --- Hızlı okutma (RFID / QR simülasyonu) ---
        JPanel okut = new JPanel(new GridLayout(0, 1, 4, 4));
        okut.setBorder(BorderFactory.createTitledBorder("Hızlı okutma (RFID/QR)"));
        okut.add(new JLabel("Materyal ID yazıp Enter'a basın:"));
        okut.add(txtOkut);
        txtOkut.addActionListener(e -> hizliOkut());   // JTextField'da Enter = ActionEvent

        // --- Simülasyon ---
        JPanel sim = new JPanel(new GridLayout(1, 2, 4, 4));
        sim.setBorder(BorderFactory.createTitledBorder("Zaman simülasyonu"));
        JButton btn1 = new JButton("+1 gün");
        JButton btn7 = new JButton("+7 gün");
        btn1.addActionListener(e -> gunIlerlet(1));
        btn7.addActionListener(e -> gunIlerlet(7));
        sim.add(btn1);
        sim.add(btn7);

        sol.add(ekle);
        sol.add(Box.createVerticalStrut(6));
        sol.add(odunc);
        sol.add(Box.createVerticalStrut(6));
        sol.add(okut);
        sol.add(Box.createVerticalStrut(6));
        sol.add(sim);
        return sol;
    }

    private JPanel ortaPanelOlustur() {
        JPanel orta = new JPanel(new BorderLayout(6, 6));
        orta.setBackground(ZEMIN);
        orta.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Arama çubuğu
        JPanel arama = new JPanel(new BorderLayout(6, 0));
        arama.setBorder(BorderFactory.createTitledBorder("Ara (ad, yazar veya tür)"));
        JButton btnAra = new JButton("Ara");
        JButton btnTumu = new JButton("Tümünü göster");
        JPanel butonlar = new JPanel(new GridLayout(1, 2, 4, 0));
        butonlar.add(btnAra);
        butonlar.add(btnTumu);
        arama.add(txtAra, BorderLayout.CENTER);
        arama.add(butonlar, BorderLayout.EAST);
        btnAra.addActionListener(e -> ara());
        txtAra.addActionListener(e -> ara());
        btnTumu.addActionListener(e -> {
            txtAra.setText("");
            tabloyuGuncelle(kutuphane.getMateryaller());
        });

        // Tablo
        String[] sutunlar = {"ID", "Tür", "Ad", "Yazar / Sayı", "Yıl", "Durum", "Üye", "Son teslim", "Gecikme"};
        model = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
        tablo = new JTable(model);
        tablo.setRowHeight(26);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablo.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablo.getColumnModel().getColumn(0).setMaxWidth(40);
        tablo.getColumnModel().getColumn(4).setMaxWidth(50);
        tablo.setDefaultRenderer(Object.class, new DurumRenkleyici());

        lblIstatistik.setBorder(BorderFactory.createEmptyBorder(4, 4, 0, 4));

        orta.add(arama, BorderLayout.NORTH);
        orta.add(new JScrollPane(tablo), BorderLayout.CENTER);
        orta.add(lblIstatistik, BorderLayout.SOUTH);
        return orta;
    }

    private JPanel logPanelOlustur() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(270, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 0, 10, 10),
                BorderFactory.createTitledBorder("İşlem geçmişi")));
        JList<String> liste = new JList<>(logModel);
        liste.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(new JScrollPane(liste), BorderLayout.CENTER);
        return panel;
    }

    // ========================= OLAYLAR =========================

    private void materyalEkle() {
        try {
            Materyal m = kutuphane.materyalEkle(
                    (String) cmbTur.getSelectedItem(),
                    txtAd.getText(), txtDetay.getText(), txtYil.getText());
            log("Eklendi: " + m.getTur() + " #" + m.getId() + " - " + m.getAd());
            txtAd.setText("");
            txtDetay.setText("");
            txtYil.setText("");
            tabloyuGuncelle(kutuphane.getMateryaller());
        } catch (KutuphaneException ex) {
            hata(ex.getMessage());
        }
    }

    // oduncMu = true ise ödünç ver, false ise iade al
    private void seciliyeIslemYap(boolean oduncMu) {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            hata("Lütfen tablodan bir materyal seçin.");
            return;
        }
        int id = (int) model.getValueAt(satir, 0);
        if (oduncMu) {
            oduncVer(id);
        } else {
            iadeAl(id);
        }
    }

    private void oduncVer(int id) {
        try {
            OduncIslemi i = kutuphane.oduncVer(id, txtUyeNo.getText(), txtUyeAd.getText());
            log("Ödünç: " + i.getMateryal().getAd() + " → " + i.getUye().getAdSoyad()
                    + " (son teslim " + i.getSonTeslimTarihi().format(TARIH) + ")");
            tabloyuGuncelle(kutuphane.getMateryaller());
        } catch (KutuphaneException ex) {
            hata(ex.getMessage());
        }
    }

    private void iadeAl(int id) {
        try {
            OduncIslemi i = kutuphane.iadeAl(id);
            double ceza = i.cezaHesapla(kutuphane.getBugun());
            String mesaj = "İade: " + i.getMateryal().getAd() + " ← " + i.getUye().getAdSoyad();
            if (ceza > 0) {
                mesaj += String.format(" | %d gün gecikme, ceza: %.2f TL",
                        i.gecikmeGunu(kutuphane.getBugun()), ceza);
                JOptionPane.showMessageDialog(this, mesaj, "Gecikmeli iade", JOptionPane.WARNING_MESSAGE);
            }
            log(mesaj);
            tabloyuGuncelle(kutuphane.getMateryaller());
        } catch (KutuphaneException ex) {
            hata(ex.getMessage());
        }
    }

    // RFID/QR okuyucu simülasyonu: materyal kütüphanedeyse ödünç verir, ödünçteyse iade alır
    private void hizliOkut() {
        String metin = txtOkut.getText().trim();
        txtOkut.setText("");
        try {
            int id = Integer.parseInt(metin);
            Materyal m = kutuphane.materyalGetir(id);
            if (m.isOduncte()) {
                iadeAl(id);
            } else {
                oduncVer(id);
            }
        } catch (NumberFormatException ex) {
            hata("Okutulan kod geçersiz: sadece rakam olmalıdır.");
        } catch (KutuphaneException ex) {
            hata(ex.getMessage());
        }
    }

    private void ara() {
        ArrayList<Materyal> sonuc = kutuphane.ara(txtAra.getText());
        tabloyuGuncelle(sonuc);
        if (sonuc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aramanıza uygun materyal bulunamadı.");
        }
    }

    private void gunIlerlet(int gun) {
        kutuphane.gunIlerlet(gun);
        log("Simülasyon: tarih " + gun + " gün ileri alındı");
        tabloyuGuncelle(kutuphane.getMateryaller());
        gecikmeKontrolu();   // tarih değişince hemen kontrol et
    }

    // ========================= OTOMATİK KONTROL =========================

    /**
     * javax.swing.Timer her 10 saniyede bir gecikmeKontrolu() metodunu tetikler.
     * Gerçek bir kütüphanede bu süre örneğin 1 saat olarak ayarlanabilir.
     */
    private void otomatikKontrolBaslat() {
        Timer zamanlayici = new Timer(10_000, e -> gecikmeKontrolu());
        zamanlayici.start();
        gecikmeKontrolu();
    }

    private void gecikmeKontrolu() {
        ArrayList<OduncIslemi> gecikenler = kutuphane.gecikenleriBul();
        if (gecikenler.size() != sonGecikmeSayisi) {
            if (gecikenler.isEmpty()) {
                log("Otomatik kontrol: gecikmiş materyal yok");
            } else {
                log("Otomatik kontrol: " + gecikenler.size() + " gecikmiş materyal!");
                for (OduncIslemi i : gecikenler) {
                    log("   • " + i.getMateryal().getAd() + " - " + i.getUye().getAdSoyad()
                            + " (" + i.gecikmeGunu(kutuphane.getBugun()) + " gün)");
                }
            }
            sonGecikmeSayisi = gecikenler.size();
        }
    }

    // ========================= YARDIMCI METOTLAR =========================

    private void tabloyuGuncelle(ArrayList<Materyal> liste) {
        model.setRowCount(0);
        LocalDate bugun = kutuphane.getBugun();
        for (Materyal m : liste) {
            OduncIslemi i = kutuphane.aktifIslem(m);
            String uye = "-", sonTeslim = "-", gecikme = "-";
            if (i != null) {
                uye = i.getUye().toString();
                sonTeslim = i.getSonTeslimTarihi().format(TARIH);
                long g = i.gecikmeGunu(bugun);
                gecikme = g > 0 ? g + " gün" : "-";
            }
            model.addRow(new Object[]{
                    m.getId(), m.getTur(), m.getAd(), m.getDetay(), m.getYayinYili(),
                    m.isOduncte() ? "Ödünçte" : "Rafta", uye, sonTeslim, gecikme
            });
        }
        bilgileriGuncelle();
    }

    private void bilgileriGuncelle() {
        lblTarih.setText("Sistem tarihi: " + kutuphane.getBugun().format(TARIH));
        int toplam = kutuphane.toplamSayisi();
        int odunc = kutuphane.oduncteSayisi();
        lblIstatistik.setText("Toplam: " + toplam + "     Rafta: " + (toplam - odunc)
                + "     Ödünçte: " + odunc + "     Gecikmiş: " + kutuphane.gecikenleriBul().size());
    }

    private void log(String mesaj) {
        String saat = LocalTime.now().withNano(0).toString();
        logModel.add(0, "[" + saat + "] " + mesaj);   // en yeni en üstte
    }

    private void hata(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Uyarı", JOptionPane.WARNING_MESSAGE);
    }

    private void verileriYukle() {
        try {
            if (kutuphane.yukle(KAYIT_DOSYASI)) {
                log("Kayıtlı veriler yüklendi");
            } else {
                kutuphane.ornekVeriYukle();
                log("İlk açılış: örnek veriler eklendi");
            }
        } catch (KutuphaneException ex) {
            hata(ex.getMessage() + "\nÖrnek verilerle devam edilecek.");
            kutuphane.ornekVeriYukle();
        }
    }

    private void kapat() {
        try {
            kutuphane.kaydet(KAYIT_DOSYASI);
        } catch (KutuphaneException ex) {
            int cevap = JOptionPane.showConfirmDialog(this,
                    ex.getMessage() + "\nYine de çıkılsın mı?", "Kayıt hatası", JOptionPane.YES_NO_OPTION);
            if (cevap != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
        System.exit(0);
    }

    // ========================= TABLO RENKLENDİRME =========================

    /**
     * Satırları duruma göre renklendirir:
     * gecikmiş → kırmızımsı, ödünçte → sarımsı, rafta → beyaz.
     * (İç sınıf / inner class örneği)
     */
    private class DurumRenkleyici extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                String gecikme = (String) model.getValueAt(row, 8);
                String durum = (String) model.getValueAt(row, 5);
                if (!gecikme.equals("-")) {
                    c.setBackground(GECIKME_RENGI);
                } else if (durum.equals("Ödünçte")) {
                    c.setBackground(ODUNC_RENGI);
                } else {
                    c.setBackground(Color.WHITE);
                }
            }
            return c;
        }
    }
}
