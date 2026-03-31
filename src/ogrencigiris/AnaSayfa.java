package ogrencigiris;
import javax.swing.*;
import java.awt.*;

public class AnaSayfa extends JFrame {

    public AnaSayfa(String rol, String kullanici) {
        setTitle("Ana Sayfa - " + kullanici);
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel lblHos = new JLabel("Merhaba, " + kullanici + " (" + rol + ")", SwingConstants.CENTER);
        lblHos.setFont(new Font("Arial", Font.BOLD, 14));
        add(lblHos, BorderLayout.NORTH);

        JPanel butonPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        butonPanel.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        JButton btnOgrenci = new JButton("👨‍🎓 Öğrenci Ekranı");
        JButton btnYonetim = new JButton("🛠️ Yönetim Ekranı");
        JButton btnSecim = new JButton("🗳️ Seçim Ekranı");

        butonPanel.add(btnOgrenci);

        // Sadece Admin görebilsin
        if (rol.equals("Admin")) {
            butonPanel.add(btnYonetim);
        }

        butonPanel.add(btnSecim);
        add(butonPanel, BorderLayout.CENTER);

        JButton btnCikis = new JButton("🚪 Çıkış");
        add(btnCikis, BorderLayout.SOUTH);

        btnOgrenci.addActionListener(e -> {
            dispose();
            new OgrenciGiris();
        });

        btnYonetim.addActionListener(e -> {
            dispose();
            new YonetimEkrani();
        });

        btnSecim.addActionListener(e -> {
            dispose();
            new SecimEkrani();
        });

        btnCikis.addActionListener(e -> {
            dispose();
            new LoginEkrani();
        });

        setVisible(true);
    }
}