
package ogrencigiris;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SecimEkrani extends JFrame {

    JTextField txtSecimAdi;
    JTextField txtBaslangic;
    JTextField txtBitis;
    JTable tablo;
    DefaultTableModel model;
    int seciliID = -1;

    public SecimEkrani() {
        setTitle("Seçim Yönetimi");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- FORM PANELİ ---
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Seçim Bilgileri"));

        formPanel.add(new JLabel("Seçim Adı:"));
        txtSecimAdi = new JTextField();
        formPanel.add(txtSecimAdi);

        formPanel.add(new JLabel("Başlangıç Tarihi (YYYY-MM-DD):"));
        txtBaslangic = new JTextField();
        formPanel.add(txtBaslangic);

        formPanel.add(new JLabel("Bitiş Tarihi (YYYY-MM-DD):"));
        txtBitis = new JTextField();
        formPanel.add(txtBitis);

        // --- BUTON PANELİ ---
        JPanel butonPanel = new JPanel(new FlowLayout());
        JButton btnEkle = new JButton("➕ Ekle");
        JButton btnGuncelle = new JButton("✏️ Güncelle");
        JButton btnSil = new JButton("🗑️ Sil");
        JButton btnTemizle = new JButton("🔄 Temizle");
        JButton btnGeri = new JButton("⬅️ Geri");

        butonPanel.add(btnEkle);
        butonPanel.add(btnGuncelle);
        butonPanel.add(btnSil);
        butonPanel.add(btnTemizle);
        butonPanel.add(btnGeri);

        // --- TABLO ---
        model = new DefaultTableModel(
            new String[]{"ID", "Seçim Adı", "Başlangıç", "Bitiş"}, 0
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
        btnEkle.addActionListener(e -> secimEkle());
        btnGuncelle.addActionListener(e -> secimGuncelle());
        btnSil.addActionListener(e -> secimSil());
        btnTemizle.addActionListener(e -> formuTemizle());
        btnGeri.addActionListener(e -> {
            dispose();
            new AnaSayfa("Admin", "admin");
        });

        tablo.getSelectionModel().addListSelectionListener(e -> tabloSecim());

        tabloyuYukle();
        setVisible(true);
    }

    void tabloyuYukle() {
        model.setRowCount(0);
        try (Connection con = DBBaglanti.baglan()) {
            String sql = "SELECT * FROM Secimler";
            ResultSet rs = con.createStatement().executeQuery(sql);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("SecimID"),
                    rs.getString("SecimAdi"),
                    rs.getString("BaslangicTarihi"),
                    rs.getString("BitisTarihi")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    void secimEkle() {
        try (Connection con = DBBaglanti.baglan()) {
            String sql = "INSERT INTO Secimler (SecimAdi, BaslangicTarihi, BitisTarihi) VALUES (?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, txtSecimAdi.getText());
            ps.setString(2, txtBaslangic.getText());
            ps.setString(3, txtBitis.getText());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Seçim eklendi!");
            tabloyuYukle();
            formuTemizle();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    void secimGuncelle() {
        if (seciliID == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen bir seçim seçin!");
            return;
        }
        try (Connection con = DBBaglanti.baglan()) {
            String sql = "UPDATE Secimler SET SecimAdi=?, BaslangicTarihi=?, BitisTarihi=? WHERE SecimID=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, txtSecimAdi.getText());
            ps.setString(2, txtBaslangic.getText());
            ps.setString(3, txtBitis.getText());
            ps.setInt(4, seciliID);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Güncellendi!");
            tabloyuYukle();
            formuTemizle();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Hata: " + e.getMessage());
        }
    }

    void secimSil() {
        if (seciliID == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen bir seçim seçin!");
            return;
        }
        int onay = JOptionPane.showConfirmDialog(this, "Silmek istediğinize emin misiniz?");
        if (onay == JOptionPane.YES_OPTION) {
            try (Connection con = DBBaglanti.baglan()) {
                String sql = "DELETE FROM Secimler WHERE SecimID=?";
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
            txtSecimAdi.setText(model.getValueAt(satir, 1).toString());
            txtBaslangic.setText(model.getValueAt(satir, 2).toString());
            txtBitis.setText(model.getValueAt(satir, 3).toString());
        }
    }

    void formuTemizle() {
        txtSecimAdi.setText("");
        txtBaslangic.setText("");
        txtBitis.setText("");
        seciliID = -1;
        tablo.clearSelection();
    }
}
