package dao;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;
import dbU_Bibliotheque.DbConnection;

/**
 * DAO des statistiques — version avec graphique des emprunts par mois.
 */
public class StatistiqueDao {

    // --- Total ouvrages
    public int getTotalOuvrages() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ouvrage";
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // --- Emprunts du mois en cours
    public int getEmpruntsCeMois() throws SQLException {
        String sql = """
            SELECT COUNT(*) 
            FROM emprunt 
            WHERE MONTH(dateEmprunt) = MONTH(CURRENT_DATE())
              AND YEAR(dateEmprunt) = YEAR(CURRENT_DATE())
            """;
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // --- Emprunts en retard
    public int getEmpruntsEnRetard() throws SQLException {
        String sql = """
            SELECT COUNT(*) 
            FROM emprunt 
            WHERE (dateRetour IS NULL OR dateRetour = '')
              AND dateEmprunt < DATE_SUB(CURRENT_DATE(), INTERVAL 30 DAY)
            """;
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // --- Total usagers
    public int getTotalUsagers() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usager";
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // --- Total étudiants
    public int getTotalEtudiants() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usager WHERE type = 'Etudiant'";
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // --- Total enseignants
    public int getTotalEnseignants() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usager WHERE type = 'Enseignant'";
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // --- 📊 Emprunts groupés par mois (pour le graphique)
    public Map<String, Integer> getEmpruntsParMois() throws SQLException {
        Map<String, Integer> data = new LinkedHashMap<>();

        String sql = """
            SELECT MONTHNAME(dateEmprunt) AS mois, COUNT(*) AS total
            FROM emprunt
            WHERE YEAR(dateEmprunt) = YEAR(CURRENT_DATE())
            GROUP BY MONTH(dateEmprunt)
            ORDER BY MONTH(dateEmprunt)
        """;

        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                data.put(rs.getString("mois"), rs.getInt("total"));
            }
        }

        return data;
    }
    
 // === 📊 Nombre d'ouvrages par catégorie ===
    public Map<String, Integer> getOuvragesParCategorie() throws SQLException {
        Map<String, Integer> data = new LinkedHashMap<>();

        String sql = """
            SELECT categorie, COUNT(*) AS total
            FROM ouvrage
            GROUP BY categorie
            ORDER BY categorie
        """;

        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                data.put(rs.getString("categorie"), rs.getInt("total"));
            }
        }

        return data;
    }

}
