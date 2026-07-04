package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modele.Parametre;
import dbU_Bibliotheque.DbConnection;

public class ParametreDao {

    // Ajouter un utilisateur
    public void ajouter(Parametre p) throws SQLException {
        String sql = "INSERT INTO parametres (nom, prenom, nomUtilisateur, motDePasse, role, admin, bibliothecaire, accueil, adherant, emprunter, ouvrage, parametre, statistique) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, p.getNom());
            stmt.setString(2, p.getPrenom());
            stmt.setString(3, p.getNomUtilisateur());
            stmt.setString(4, p.getMotDePasse());
            stmt.setString(5, p.getRole());
            stmt.setBoolean(6, p.isAdmin());
            stmt.setBoolean(7, p.isBibliothecaire());
            stmt.setBoolean(8, p.isAccueil());
            stmt.setBoolean(9, p.isAdherant());
            stmt.setBoolean(10, p.isEmprunter());
            stmt.setBoolean(11, p.isOuvrage());
            stmt.setBoolean(12, p.isParametre());
            stmt.setBoolean(13, p.isStatistique());
            stmt.executeUpdate();
        }
    }

    // Lister tous les utilisateurs
    public List<Parametre> lister() throws SQLException {
        List<Parametre> liste = new ArrayList<>();
        String sql = "SELECT * FROM parametres";
        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Parametre p = new Parametre();
                p.setId(rs.getInt("id"));
                p.setNom(rs.getString("nom"));
                p.setPrenom(rs.getString("prenom"));
                p.setNomUtilisateur(rs.getString("nomUtilisateur"));
                p.setMotDePasse(rs.getString("motDePasse"));
                p.setRole(rs.getString("role"));
                p.setAdmin(rs.getBoolean("admin"));
                p.setBibliothecaire(rs.getBoolean("bibliothecaire"));
                p.setAccueil(rs.getBoolean("accueil"));
                p.setAdherant(rs.getBoolean("adherant"));
                p.setEmprunter(rs.getBoolean("emprunter"));
                p.setOuvrage(rs.getBoolean("ouvrage"));
                p.setParametre(rs.getBoolean("parametre"));
                p.setStatistique(rs.getBoolean("statistique"));
                liste.add(p);
            }
        }
        return liste;
    }

    // Supprimer un utilisateur
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM parametres WHERE id=?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    // Modifier un utilisateur
    public void modifier(Parametre p) throws SQLException {
        String sql = "UPDATE parametres SET nom=?, prenom=?, nomUtilisateur=?, motDePasse=?, role=?, admin=?, bibliothecaire=?, accueil=?, adherant=?, emprunter=?, ouvrage=?, parametre=?, statistique=? WHERE id=?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, p.getNom());
            stmt.setString(2, p.getPrenom());
            stmt.setString(3, p.getNomUtilisateur());
            stmt.setString(4, p.getMotDePasse());
            stmt.setString(5, p.getRole());
            stmt.setBoolean(6, p.isAdmin());
            stmt.setBoolean(7, p.isBibliothecaire());
            stmt.setBoolean(8, p.isAccueil());
            stmt.setBoolean(9, p.isAdherant());
            stmt.setBoolean(10, p.isEmprunter());
            stmt.setBoolean(11, p.isOuvrage());
            stmt.setBoolean(12, p.isParametre());
            stmt.setBoolean(13, p.isStatistique());
            stmt.setInt(14, p.getId());
            stmt.executeUpdate();
        }
    }
 // =====================
 // 🔍 Recherche dynamique
 // =====================
 public List<Parametre> rechercher(String critere) throws SQLException {
     List<Parametre> liste = new ArrayList<>();

     String sql = """
         SELECT * FROM parametres
         WHERE nom LIKE ? 
            OR prenom LIKE ?
            OR nomUtilisateur LIKE ?
            OR role LIKE ?
     """;

     try (Connection conn = DbConnection.getConnection();
          PreparedStatement stmt = conn.prepareStatement(sql)) {

         String pattern = "%" + critere + "%";

         stmt.setString(1, pattern);
         stmt.setString(2, pattern);
         stmt.setString(3, pattern);
         stmt.setString(4, pattern);

         ResultSet rs = stmt.executeQuery();

         while (rs.next()) {
             Parametre p = new Parametre();
             p.setId(rs.getInt("id"));
             p.setNom(rs.getString("nom"));
             p.setPrenom(rs.getString("prenom"));
             p.setNomUtilisateur(rs.getString("nomUtilisateur"));
             p.setMotDePasse(rs.getString("motDePasse"));
             p.setRole(rs.getString("role"));
             p.setAdmin(rs.getBoolean("admin"));
             p.setBibliothecaire(rs.getBoolean("bibliothecaire"));
             p.setAccueil(rs.getBoolean("accueil"));
             p.setAdherant(rs.getBoolean("adherant"));
             p.setEmprunter(rs.getBoolean("emprunter"));
             p.setOuvrage(rs.getBoolean("ouvrage"));
             p.setParametre(rs.getBoolean("parametre"));
             p.setStatistique(rs.getBoolean("statistique"));
             liste.add(p);
         }
     }

     return liste;
 }

}
