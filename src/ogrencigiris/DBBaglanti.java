package ogrencigiris;
import java.sql.*;

public class DBBaglanti {
    public static Connection baglan() {
        try {
    String url = "jdbc:sqlserver://localhost;databaseName=ogrenci;" +
             "encrypt=true;trustServerCertificate=true;" +
             "integratedSecurity=true;authenticationScheme=NativeAuthentication;";
            String kullanici = "DESKTOP-KS4LI68\\ASUS"; // Windows Auth
            Connection con = DriverManager.getConnection(url, kullanici, "");
            System.out.println("Bağlantı başarılı!");
            return con;
        } catch (Exception e) {
            System.out.println("Hata: " + e.getMessage());
            return null;
        }
    }
}