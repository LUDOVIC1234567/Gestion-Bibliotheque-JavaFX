package dao;

import dbU_Bibliotheque.DbConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import modele.Pointage;

import java.sql.*;

public class PointageDao {

    // ----------- 1. Enregistrer l'entrée -----------
    public static boolean enregistrerEntree(Pointage p) {
        String sql = """
            INSERT INTO pointage(matricule, dateJour, heureEntree)
            VALUES (?, ?, ?)
        """;

        Connection con = DbConnection.getConnection();   // ❗ Connexion hors du try

        try (PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, p.getMatricule());
            pst.setDate(2, Date.valueOf(p.getDateJour()));
            pst.setTime(3, Time.valueOf(p.getHeureEntree()));

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ----------- 2. Enregistrer la sortie -----------
    public static boolean enregistrerSortie(int idPointage, Time sortie) {
        String sql = "UPDATE pointage SET heureSortie=? WHERE id_pointage=?";

        Connection con = DbConnection.getConnection();

        try (PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setTime(1, sortie);
            pst.setInt(2, idPointage);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ----------- 3. Supprimer un pointage -----------
    public static boolean supprimerPointage(int id) {
        String sql = "DELETE FROM pointage WHERE id_pointage=?";

        Connection con = DbConnection.getConnection();

        try (PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, id);
            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ----------- 4. Liste complète avec jointure -----------
    public static ObservableList<Pointage> listePointages() {
        ObservableList<Pointage> liste = FXCollections.observableArrayList();

        String sql = """
            SELECT p.id_pointage, p.matricule, p.dateJour, p.heureEntree, p.heureSortie,
                   u.nom, u.prenom, u.filiere, u.niveau, u.type, u.telephone
            FROM pointage p
            INNER JOIN usager u ON p.matricule = u.matricule
            ORDER BY p.id_pointage DESC
        """;

        Connection con = DbConnection.getConnection();

        try (PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                Pointage p = new Pointage(
                        rs.getInt("id_pointage"),
                        rs.getInt("matricule"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("filiere"),
                        rs.getString("niveau"),
                        rs.getString("type"),
                        rs.getString("telephone"),
                        rs.getDate("dateJour").toLocalDate(),
                        rs.getTime("heureEntree").toLocalTime(),
                        rs.getTime("heureSortie") != null ? rs.getTime("heureSortie").toLocalTime() : null
                );
                liste.add(p);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }

    // ----------- 5. Recherche dynamique -----------
    public static ObservableList<Pointage> rechercher(String critere) {
        ObservableList<Pointage> liste = FXCollections.observableArrayList();

        String sql = """
            SELECT p.id_pointage, p.matricule, p.dateJour, p.heureEntree, p.heureSortie,
                   u.nom, u.prenom, u.filiere, u.niveau, u.type, u.telephone
            FROM pointage p
            INNER JOIN usager u ON p.matricule = u.matricule
            WHERE u.nom LIKE ? OR u.prenom LIKE ? OR p.matricule LIKE ?
        """;

        Connection con = DbConnection.getConnection();

        try (PreparedStatement pst = con.prepareStatement(sql)) {

            String pattern = "%" + critere + "%";
            pst.setString(1, pattern);
            pst.setString(2, pattern);
            pst.setString(3, pattern);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Pointage p = new Pointage(
                        rs.getInt("id_pointage"),
                        rs.getInt("matricule"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("filiere"),
                        rs.getString("niveau"),
                        rs.getString("type"),
                        rs.getString("telephone"),
                        rs.getDate("dateJour").toLocalDate(),
                        rs.getTime("heureEntree").toLocalTime(),
                        rs.getTime("heureSortie") != null ? rs.getTime("heureSortie").toLocalTime() : null
                );
                liste.add(p);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return liste;
    }
}
