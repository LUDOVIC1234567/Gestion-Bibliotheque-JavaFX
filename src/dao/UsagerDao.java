package dao;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import dbU_Bibliotheque.DbConnection;
import modele.Usager;

public class UsagerDao {

	   private Connection conn;

	    public UsagerDao() {
	        try {
	            conn = DbConnection.getConnection();
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }

	    // Helper : convertit String ISO (yyyy-MM-dd) en java.sql.Date, ou retourne null
	    private Date toSqlDateOrNull(String isoDate) {
	        if (isoDate == null) return null;
	        isoDate = isoDate.trim();
	        if (isoDate.isEmpty()) return null;
	        try {
	            LocalDate ld = LocalDate.parse(isoDate); // attend yyyy-MM-dd
	            return Date.valueOf(ld);
	        } catch (DateTimeParseException e) {
	            // date invalide -> retourner null (ou lever une exception si tu préfères)
	            return null;
	        }
	    }

	    // --- Ajouter ---
	    public boolean ajouterUsager(Usager usager) {
	        String sql = """
	            INSERT INTO usager (nom, prenom, genre, dateNaiss, niveau, filiere, 
	                                anneeUniversitaire, departement, telephone, type)
	            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
	        """;

	        try (PreparedStatement ps = conn.prepareStatement(sql)) {
	            ps.setString(1, usager.getNom());
	            ps.setString(2, usager.getPrenom());
	            ps.setString(3, usager.getGenre());

	            Date sqlDate = toSqlDateOrNull(usager.getDateNaiss());
	            if (sqlDate != null) ps.setDate(4, sqlDate);
	            else ps.setNull(4, Types.DATE);

	            ps.setString(5, usager.getNiveau());
	            ps.setString(6, usager.getFiliere());
	            ps.setString(7, usager.getAnneeUniversitaire());
	            ps.setString(8, usager.getDepartement());
	            ps.setString(9, usager.getTelephone());
	            ps.setString(10, usager.getType());

	            int lignes = ps.executeUpdate();
	            return lignes > 0;

	        } catch (SQLException e) {
	            System.err.println("❌ Erreur lors de l'ajout d'un usager : " + e.getMessage());
	            return false;
	        }
	    }

	    // --- Récupérer tous ---
	    public List<Usager> getAllUsagers() {
	        List<Usager> liste = new ArrayList<>();
	        String sql = "SELECT * FROM usager ORDER BY matricule DESC";

	        try (Statement st = conn.createStatement();
	             ResultSet rs = st.executeQuery(sql)) {

	            while (rs.next()) {
	                // lire la date SQL et la convertir en string ISO (yyyy-MM-dd) ou ""
	                Date d = rs.getDate("dateNaiss");
	                String dateStr = (d != null) ? d.toLocalDate().toString() : "";

	                Usager u = new Usager(
	                    rs.getInt("matricule"),
	                    rs.getString("nom"),
	                    rs.getString("prenom"),
	                    rs.getString("genre"),
	                    dateStr,
	                    rs.getString("niveau"),
	                    rs.getString("filiere"),
	                    rs.getString("anneeUniversitaire"),
	                    rs.getString("departement"),
	                    rs.getString("telephone"),
	                    rs.getString("type")
	                );
	                liste.add(u);
	            }

	        } catch (SQLException e) {
	            System.err.println("❌ Erreur lors de la récupération des usagers : " + e.getMessage());
	        }

	        return liste;
	    }

	    // --- Modifier ---
	    public boolean modifierUsager(Usager usager) {
	        String sql = """
	            UPDATE usager SET 
	                nom = ?, prenom = ?, genre = ?, dateNaiss = ?, niveau = ?, filiere = ?,
	                anneeUniversitaire = ?, departement = ?, telephone = ?, type = ?
	            WHERE matricule = ?
	        """;

	        try (PreparedStatement ps = conn.prepareStatement(sql)) {
	            ps.setString(1, usager.getNom());
	            ps.setString(2, usager.getPrenom());
	            ps.setString(3, usager.getGenre());

	            Date sqlDate = toSqlDateOrNull(usager.getDateNaiss());
	            if (sqlDate != null) ps.setDate(4, sqlDate);
	            else ps.setNull(4, Types.DATE);

	            ps.setString(5, usager.getNiveau());
	            ps.setString(6, usager.getFiliere());
	            ps.setString(7, usager.getAnneeUniversitaire());
	            ps.setString(8, usager.getDepartement());
	            ps.setString(9, usager.getTelephone());
	            ps.setString(10, usager.getType());
	            ps.setInt(11, usager.getMatricule());

	            int lignes = ps.executeUpdate();
	            return lignes > 0;

	        } catch (SQLException e) {
	            System.err.println("❌ Erreur lors de la modification : " + e.getMessage());
	            return false;
	        }
	    }

	    // --- Supprimer ---
	    public boolean supprimerUsager(int matricule) {
	        String sql = "DELETE FROM usager WHERE matricule = ?";

	        try (PreparedStatement ps = conn.prepareStatement(sql)) {
	            ps.setInt(1, matricule);
	            int lignes = ps.executeUpdate();
	            return lignes > 0;

	        } catch (SQLException e) {
	            System.err.println("❌ Erreur lors de la suppression : " + e.getMessage());
	            return false;
	        }
	    }

    // --- 5️⃣ Rechercher un usager par nom ou matricule ---
    public List<Usager> rechercherUsager(String critere) {
        List<Usager> resultat = new ArrayList<>();
        String sql = """
            SELECT * FROM usager
            WHERE nom LIKE ? OR prenom LIKE ? OR matricule LIKE ?
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + critere + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Usager u = new Usager(
                    rs.getInt("matricule"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("genre"),
                    rs.getString("dateNaiss"),
                    rs.getString("niveau"),
                    rs.getString("filiere"),
                    rs.getString("anneeUniversitaire"),
                    rs.getString("departement"),
                    rs.getString("telephone"),
                    rs.getString("type")
                );
                resultat.add(u);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche : " + e.getMessage());
        }

        return resultat;
    }
 // --- Récupérer la liste des noms d'usagers ---
    public List<String> listeNoms() {
        List<String> noms = new ArrayList<>();
        String sql = "SELECT nom FROM usager ORDER BY nom ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                noms.add(rs.getString("nom"));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors du chargement des noms : " + e.getMessage());
        }

        return noms;
    }
 // --- Récupérer toutes les infos d'un usager à partir du nom ---
    public Usager getUsagerByNom(String nom) {
        String sql = "SELECT * FROM usager WHERE nom = ? LIMIT 1";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Date d = rs.getDate("dateNaiss");
                String dateStr = (d != null) ? d.toLocalDate().toString() : "";

                return new Usager(
                    rs.getInt("matricule"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("genre"),
                    dateStr,
                    rs.getString("niveau"),
                    rs.getString("filiere"),
                    rs.getString("anneeUniversitaire"),
                    rs.getString("departement"),
                    rs.getString("telephone"),
                    rs.getString("type")
                );
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération de l'usager : " + e.getMessage());
        }

        return null;
    }

}
