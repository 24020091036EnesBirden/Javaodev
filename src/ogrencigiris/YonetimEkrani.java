package ogrencigiris;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class YonetimEkrani extends JFrame {

    JTextField txtKullanici;
    JPasswordField txtSifre;
    JComboBox<String> cmbRol;
    JTable tablo;
    DefaultTableModel model;
    int seciliID = -1;

    public YonetimEkrani() {
        setTitle("Yönetim Paneli");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- FORM PANELİ ---
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Kullanıcı Bilgileri"));

        formPanel.add(new JLabel("Kullanıcı Adı:"));
        txtKullanici = new JTextField();
        formPanel.add(txtKullanici);

        formPanel.add(new JLabel("Şifre:"));
        txtSifre = new JPasswordField();
        formPanel.add(txtSifre);

        formPanel.add(new JLabel("Rol:"));
        cmbRol = new JComboBox<>(new String[]{"Admin", "Yönetici", "Öğretmen"});
        formPanel.add(cmbRol);

        // --- BUTON PANELİ ---
        JPanel butonPanel = new JPanel(new FlowLayout());
        JButton btnEkle = new JButton("➕ Ekle");
        JButton btnGuncelle = new JButton("✏️ Güncelle");
        JButton btnSil = new JButton("🗑️ Sil");
        JButton btnTemizle = new JButton("🔄 Temizle");

        butonPanel.add(btnEkle);
        butonPanel.add(btnGuncelle);
        butonPanel.add(btnSil);
        butonPanel.add(btnTemizle);

        // --- TABLO ---
        model = new DefaultTableModel(
            new String[]{"ID", "Kullanıcı Adı", "Şifre", "Rol"}, 0
        );
        tablo = new JTable(model);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(tablo);

        // --- ANA LAYOUT ---
        JPanel ustPanel = new JPanel(new BorderLayout());
        ustPanel.add(formPanel, BorderLayout.CENTER);
        ustPanel.add(butonPanel, BorderLayout.SOUTH);

        add(ustPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // --- OLAYLAR ---
        btnEkle.addActionListener(e -> kullaniciEkle());
        btnGuncelle.addActionListener(e -> kullaniciGuncelle());
        btnSil.addActionListener(e -> kullaniciSil());
        btnTemizle.addActionListener(e -> formuTemizle());

        tablo.getSelectionModel().addListSelectionListener(e -> tabloSecim());

        tabloyuYukle();
        setVisible(true);
    }

    void tabloyuYukle() {
        model.setRowCount(0);
        try (Connection con = DBBaglanti.baglan()) {
            String sql = "SELECT * FROM Yonetim";
            ResultSet rs = con.createStatement().executeQuery(sql);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("YonetimID"),
                    rs.getString("KullaniciAdi"),
                    rs.getString("Sifre"),
                    rs.getString("Rol")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    void kullaniciEkle() {
        try (Connection con = DBBaglanti.baglan()) {
            String sql = "INSERT INTO Yonetim (KullaniciAdi, Sifre, Rol) VALUES (?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, txtKullanici.getText());
            ps.setString(2, new String(txtSifre.getPassword()));
            ps.setString(3, cmbRol.getSelectedItem().toString());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Kullanıcı eklendi!");
            tabloyuYukle();
            formuTemizle();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    void kullaniciGuncelle() {
        if (seciliID == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen bir kullanıcı seçin!");
            return;
        }
        try (Connection con = DBBaglanti.baglan()) {
            String sql = "UPDATE Yonetim SET KullaniciAdi=?, Sifre=?, Rol=? WHERE YonetimID=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, txtKullanici.getText());
            ps.setString(2, new String(txtSifre.getPassword()));
            ps.setString(3, cmbRol.getSelectedItem().toString());
            ps.setInt(4, seciliID);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Güncellendi!");
            tabloyuYukle();
            formuTemizle();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    void kullaniciSil() {
        if (seciliID == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen bir kullanıcı seçin!");
            return;
        }
        int onay = JOptionPane.showConfirmDialog(this, "Silmek istediğinize emin misiniz?");
        if (onay == JOptionPane.YES_OPTION) {
            try (Connection con = DBBaglanti.baglan()) {
                String sql = "DELETE FROM Yonetim WHERE YonetimID=?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, seciliID);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Silindi!");
                tabloyuYukle();
                formuTemizle();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
            }
        }
    }

    void tabloSecim() {
        int satir = tablo.getSelectedRow();
        if (satir >= 0) {
            seciliID = (int) model.getValueAt(satir, 0);
            txtKullanici.setText(model.getValueAt(satir, 1).toString());
            txtSifre.setText(model.getValueAt(satir, 2).toString());
            cmbRol.setSelectedItem(model.getValueAt(satir, 3).toString());
        }
    }

    void formuTemizle() {
        txtKullanici.setText("");
        txtSifre.setText("");
        cmbRol.setSelectedIndex(0);
        seciliID = -1;
        tablo.clearSelection();
    }

    public static void main(String[] args) {
        new YonetimEkrani();
    }
}