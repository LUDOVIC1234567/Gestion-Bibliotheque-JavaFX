package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import dbU_Bibliotheque.DbConnection;
import modele.Emprunt;

public class EmpruntDao {

    private Connection conn;

    public EmpruntDao() {
        try {
            conn = DbConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // === Ajouter un emprunt ===
    public boolean ajouterEmprunt(Emprunt emprunt) {
        String sql = "INSERT INTO emprunt (nLecteur, matricule, titreDoc, nomLecteur, dateEmprunt, dateRetour) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, emprunt.getNLecteur());
            ps.setInt(2, emprunt.getMatricule());
            ps.setString(3, emprunt.getTitreDoc());
            ps.setString(4, emprunt.getNomLecteur());
            ps.setString(5, emprunt.getDateEmprunt());
            ps.setString(6, emprunt.getDateRetour());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur ajout emprunt : " + e.getMessage());
            return false;
        }
    }

    // === Modifier un emprunt ===
    public boolean modifierEmprunt(Emprunt emprunt) {
        String sql = "UPDATE emprunt SET nLecteur=?, titreDoc=?, nomLecteur=?, dateEmprunt=?, dateRetour=? WHERE matricule=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, emprunt.getNLecteur());
            ps.setString(2, emprunt.getTitreDoc());
            ps.setString(3, emprunt.getNomLecteur());
            ps.setString(4, emprunt.getDateEmprunt());
            ps.setString(5, emprunt.getDateRetour());
            ps.setInt(6, emprunt.getMatricule());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur modification emprunt : " + e.getMessage());
            return false;
        }
    }

    // === Supprimer un emprunt ===
    public boolean supprimerEmprunt(int matricule) {
        String sql = "DELETE FROM emprunt WHERE matricule=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, matricule);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Erreur suppression emprunt : " + e.getMessage());
            return false;
        }
    }

    // === Lister tous les emprunts ===
    public List<Emprunt> listerEmprunts() {
        List<Emprunt> liste = new ArrayList<>();
        String sql = "SELECT * FROM emprunt ORDER BY dateEmprunt DESC";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Emprunt e = new Emprunt(
                    rs.getInt("nLecteur"),
                    rs.getInt("matricule"),
                    rs.getString("titreDoc"),
                    rs.getString("nomLecteur"),
                    rs.getString("dateEmprunt"),
                    rs.getString("dateRetour")
                );
                liste.add(e);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur liste emprunts : " + e.getMessage());
        }
        return liste;
    }

    // === Rechercher par nom de lecteur ===
    public List<Emprunt> rechercherParNomLecteur(String nom) {
        List<Emprunt> liste = new ArrayList<>();
        String sql = "SELECT * FROM emprunt WHERE nomLecteur LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + nom + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Emprunt e = new Emprunt(
                    rs.getInt("nLecteur"),
                    rs.getInt("matricule"),
                    rs.getString("titreDoc"),
                    rs.getString("nomLecteur"),
                    rs.getString("dateEmprunt"),
                    rs.getString("dateRetour")
                );
                liste.add(e);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur recherche par nom : " + e.getMessage());
        }
        return liste;
    }

    // === Rechercher par matricule ===
    public Emprunt rechercherParMatricule(int matricule) {
        String sql = "SELECT * FROM emprunt WHERE matricule = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, matricule);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Emprunt(
                    rs.getInt("nLecteur"),
                    rs.getInt("matricule"),
                    rs.getString("titreDoc"),
                    rs.getString("nomLecteur"),
                    rs.getString("dateEmprunt"),
                    rs.getString("dateRetour")
                );
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur recherche matricule : " + e.getMessage());
        }
        return null;
    }
}
