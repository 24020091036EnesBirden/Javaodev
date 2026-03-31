package ogrencigiris;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import ogrencigiris.DBBaglanti;

public class OgrenciGiris extends JFrame {

    JTextField txtAd, txtSoyad, txtNo, txtSinif, txtEmail;
    JTable tablo;
    DefaultTableModel model;
    int seciliID = -1;

    public OgrenciGiris() {
        setTitle("Öğrenci Yönetimi");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- FORM PANELİ ---
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Öğrenci Bilgileri"));

        formPanel.add(new JLabel("Ad:"));
        txtAd = new JTextField(); formPanel.add(txtAd);

        formPanel.add(new JLabel("Soyad:"));
        txtSoyad = new JTextField(); formPanel.add(txtSoyad);

        formPanel.add(new JLabel("Öğrenci No:"));
        txtNo = new JTextField(); formPanel.add(txtNo);

        formPanel.add(new JLabel("Sınıf:"));
        txtSinif = new JTextField(); formPanel.add(txtSinif);

        formPanel.add(new JLabel("Email:"));
        txtEmail = new JTextField(); formPanel.add(txtEmail);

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
            new String[]{"ID", "Ad", "Soyad", "No", "Sınıf", "Email"}, 0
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
        btnEkle.addActionListener(e -> ogrenciEkle());
        btnGuncelle.addActionListener(e -> ogrenciGuncelle());
        btnSil.addActionListener(e -> ogrenciSil());
        btnTemizle.addActionListener(e -> formuTemizle());

        tablo.getSelectionModel().addListSelectionListener(e -> tabloSecim());

        // Tabloyu doldur
        tabloyuYukle();
        setVisible(true);
    }

    void tabloyuYukle() {
        model.setRowCount(0);
        try (Connection con = DBBaglanti.baglan()) {
            String sql = "SELECT * FROM Ogrenciler";
            ResultSet rs = con.createStatement().executeQuery(sql);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("OgrenciID"),
                    rs.getString("Ad"),
                    rs.getString("Soyad"),
                    rs.getString("OgrenciNo"),
                    rs.getString("Sinif"),
                    rs.getString("Email")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    void ogrenciEkle() {
        try (Connection con = DBBaglanti.baglan()) {
            String sql = "INSERT INTO Ogrenciler (Ad, Soyad, OgrenciNo, Sinif, Email) VALUES (?,?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, txtAd.getText());
            ps.setString(2, txtSoyad.getText());
            ps.setString(3, txtNo.getText());
            ps.setString(4, txtSinif.getText());
            ps.setString(5, txtEmail.getText());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Öğrenci eklendi!");
            tabloyuYukle();
            formuTemizle();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    void ogrenciGuncelle() {
        if (seciliID == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen bir öğrenci seçin!");
            return;
        }
        try (Connection con = DBBaglanti.baglan()) {
            String sql = "UPDATE Ogrenciler SET Ad=?, Soyad=?, OgrenciNo=?, Sinif=?, Email=? WHERE OgrenciID=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, txtAd.getText());
            ps.setString(2, txtSoyad.getText());
            ps.setString(3, txtNo.getText());
            ps.setString(4, txtSinif.getText());
            ps.setString(5, txtEmail.getText());
            ps.setInt(6, seciliID);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Güncellendi!");
            tabloyuYukle();
            formuTemizle();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    void ogrenciSil() {
        if (seciliID == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen bir öğrenci seçin!");
            return;
        }
        int onay = JOptionPane.showConfirmDialog(this, "Silmek istediğinize emin misiniz?");
        if (onay == JOptionPane.YES_OPTION) {
            try (Connection con = DBBaglanti.baglan()) {
                String sql = "DELETE FROM Ogrenciler WHERE OgrenciID=?";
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
            txtAd.setText(model.getValueAt(satir, 1).toString());
            txtSoyad.setText(model.getValueAt(satir, 2).toString());
            txtNo.setText(model.getValueAt(satir, 3).toString());
            txtSinif.setText(model.getValueAt(satir, 4).toString());
            txtEmail.setText(model.getValueAt(satir, 5).toString());
        }
    }

    void formuTemizle() {
        txtAd.setText("");
        txtSoyad.setText("");
        txtNo.setText("");
        txtSinif.setText("");
        txtEmail.setText("");
        seciliID = -1;
        tablo.clearSelection();
    }

    public static void main(String[] args) {
        new OgrenciGiris();
    }
}