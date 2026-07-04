package dbU_Bibliotheque;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnection {
	
	// Informations de connexion à MySQL
    private static final String URL = "jdbc:mysql://localhost:3306/ubibliothequedb"; // remplace par ta base
    private static final String USER = "root"; // ton utilisateur MySQL
    private static final String PASSWORD = ""; // ton mot de passe MySQL

    private static Connection conn = null;
    
    /**
     * Retourne une instance unique de la connexion à la base de données.
     */
    public static Connection getConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                // Charger le driver JDBC
                Class.forName("com.mysql.cj.jdbc.Driver");

                // Établir la connexion
                conn = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connexion réussie à la base de données MySQL !");
            }
        } catch (ClassNotFoundException e) {
            System.err.println(" Pilote MySQL introuvable !");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de la connexion !");
            e.printStackTrace();
        }
        return conn;
         
    }

    /**
     * Ferme proprement la connexion.
     */
    public static void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("Connexion MySQL fermée !");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
