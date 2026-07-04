package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import modele.Ouvrage;
import dbU_Bibliotheque.DbConnection; // ✅ ton package de connexion exact

public class OuvrageDao {

    // === Ajouter un ouvrage ===
    public boolean ajouterOuvrage(Ouvrage o) {
        String sql = "INSERT INTO ouvrage (titre_livre, auteur, edition, categorie, nbre_exemplaire) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection(); // ✅ correction de l’appel
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, o.getTitreLivre());
            pst.setString(2, o.getAuteur());
            pst.setString(3, o.getEdition());
            pst.setString(4, o.getCategorie());
            pst.setInt(5, o.getNbreExemplaire());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de l'ajout d'un ouvrage : " + e.getMessage());
            return false;
        }
    }

    // === Modifier un ouvrage ===
    public boolean modifierOuvrage(Ouvrage o) {
        String sql = "UPDATE ouvrage SET titre_livre=?, auteur=?, edition=?, categorie=?, nbre_exemplaire=? WHERE numero=?";
        try (Connection con = DbConnection.getConnection(); // ✅ correction
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, o.getTitreLivre());
            pst.setString(2, o.getAuteur());
            pst.setString(3, o.getEdition());
            pst.setString(4, o.getCategorie());
            pst.setInt(5, o.getNbreExemplaire());
            pst.setInt(6, o.getNumero());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la modification d’un ouvrage : " + e.getMessage());
            return false;
        }
    }

    // === Supprimer un ouvrage ===
    public boolean supprimerOuvrage(int numero) {
        String sql = "DELETE FROM ouvrage WHERE numero=?";
        try (Connection con = DbConnection.getConnection(); // ✅ correction
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, numero);
            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la suppression d’un ouvrage : " + e.getMessage());
            return false;
        }
    }

    // === Lister tous les ouvrages ===
    public List<Ouvrage> listerOuvrages() {
        List<Ouvrage> liste = new ArrayList<>();
        String sql = "SELECT * FROM ouvrage ORDER BY numero";

        try (Connection con = DbConnection.getConnection(); // ✅ correction
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Ouvrage o = new Ouvrage(
                    rs.getInt("numero"),
                    rs.getString("titre_livre"),
                    rs.getString("auteur"),
                    rs.getString("edition"),
                    rs.getString("categorie"),
                    rs.getInt("nbre_exemplaire")
                );
                liste.add(o);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors du chargement de la liste des ouvrages : " + e.getMessage());
        }

        return liste;
    }

    // === Rechercher un ou plusieurs ouvrages par titre ===
    public List<Ouvrage> rechercherParTitre(String titre) {
        List<Ouvrage> resultats = new ArrayList<>();
        String sql = "SELECT * FROM ouvrage WHERE titre_livre LIKE ?";

        try (Connection con = DbConnection.getConnection(); // ✅ correction
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, "%" + titre + "%");

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Ouvrage o = new Ouvrage(
                        rs.getInt("numero"),
                        rs.getString("titre_livre"),
                        rs.getString("auteur"),
                        rs.getString("edition"),
                        rs.getString("categorie"),
                        rs.getInt("nbre_exemplaire")
                    );
                    resultats.add(o);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche d’un ouvrage : " + e.getMessage());
        }

        return resultats;
    }
}
