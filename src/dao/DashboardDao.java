package dao;

import java.sql.*;
import java.util.*;
import dbU_Bibliotheque.DbConnection;

public class DashboardDao {

    // Nombre total d’ouvrages
    public int getTotalOuvrages() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ouvrage";
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Nombre total d’usagers
    public int getTotalUsagers() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usager";
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Étudiants
    public int getTotalEtudiants() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usager WHERE type = 'Etudiant'";
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Enseignants
    public int getTotalEnseignants() throws SQLException {
        String sql = "SELECT COUNT(*) FROM usager WHERE type='Enseignant'";
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Emprunts en retard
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
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Nouveaux inscrits du mois
    public int getNouveauxInscrits() throws SQLException {
    	 String sql = "SELECT COUNT(*) FROM usager WHERE anneeUniversitaire = YEAR(CURDATE())";
    	 try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // Évolution des emprunts par mois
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

    private String getNomMois(int m) {
        String[] noms = {"Jan", "Fév", "Mar", "Avr", "Mai", "Juin", "Juil", "Août", "Sep", "Oct", "Nov", "Déc"};
        return noms[m - 1];
    }

   
}
