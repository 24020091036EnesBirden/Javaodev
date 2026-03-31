
package ogrencigiris;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginEkrani extends JFrame {

    JTextField txtKullanici;
    JPasswordField txtSifre;

    public LoginEkrani() {
        setTitle("Giriş Yap");
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 10, 30));

        formPanel.add(new JLabel("Kullanıcı Adı:"));
        txtKullanici = new JTextField();
        formPanel.add(txtKullanici);

        formPanel.add(new JLabel("Şifre:"));
        txtSifre = new JPasswordField();
        formPanel.add(txtSifre);

        JButton btnGiris = new JButton("🔐 Giriş Yap");
        formPanel.add(new JLabel());
        formPanel.add(btnGiris);

        add(formPanel, BorderLayout.CENTER);

        JLabel lblBaslik = new JLabel("Okul Yönetim Sistemi", SwingConstants.CENTER);
        lblBaslik.setFont(new Font("Arial", Font.BOLD, 16));
        add(lblBaslik, BorderLayout.NORTH);

        btnGiris.addActionListener(e -> girisYap());

        setVisible(true);
    }

    void girisYap() {
        String kullanici = txtKullanici.getText().trim();
        String sifre = new String(txtSifre.getPassword()).trim();

        try (Connection con = DBBaglanti.baglan()) {
            String sql = "SELECT * FROM Yonetim WHERE KullaniciAdi=? AND Sifre=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, kullanici);
            ps.setString(2, sifre);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String rol = rs.getString("Rol");
                JOptionPane.showMessageDialog(this, "Hoş geldiniz, " + kullanici + "! (" + rol + ")");
                dispose();
                new AnaSayfa(rol, kullanici);
            } else {
                JOptionPane.showMessageDialog(this, "❌ Hatalı kullanıcı adı veya şifre!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new LoginEkrani();
    }
}