package dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Connexion {

    public static Connection ouvrir() throws SQLException, IOException {
        Properties config = new Properties();
        try (FileInputStream fichier = new FileInputStream("config.properties")) {
            config.load(fichier);
        }
        return DriverManager.getConnection(
                config.getProperty("url"),
                config.getProperty("utilisateur"),
                config.getProperty("motdepasse"));
    }
}