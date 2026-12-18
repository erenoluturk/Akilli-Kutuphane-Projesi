package kutuphane;

import javax.swing.*;

/**
 * Programın başlangıç noktası.
 */
public class Main {
    public static void main(String[] args) {
        // Sistemin görünümünü kullan (Windows'ta Windows görünümü)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Görünüm ayarlanamadı, varsayılan kullanılacak.");
        }
        // Swing arayüzü her zaman Event Dispatch Thread üzerinde başlatılmalı
        SwingUtilities.invokeLater(() -> new KutuphaneArayuz().setVisible(true));
    }
}
