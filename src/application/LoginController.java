package application;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import dao.ParametreDao;
import dbU_Bibliotheque.DbConnection;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modele.Parametre;

public class LoginController {

    @FXML
    private Label lblStatut;
    @FXML
    private TextField txtUtilisateur;
    @FXML
    private PasswordField txtMotdepasse;
    @FXML
    private Button btnQuitter;

    private ParametreDao parametreDao = new ParametreDao();

    /**
     * Authentifie l'utilisateur à partir de la base de données
     */
    @FXML
    public void Login(ActionEvent event) {
        String username = txtUtilisateur.getText().trim();
        String password = txtMotdepasse.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            afficherAlerte("Champs vides", "Veuillez saisir votre nom d'utilisateur et votre mot de passe.");
            return;
        }

        try (Connection conn = DbConnection.getConnection()) {
            String sql = "SELECT * FROM parametres WHERE nomUtilisateur = ? AND motDePasse = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // Utilisateur trouvé
                Parametre utilisateur = new Parametre();
                utilisateur.setId(rs.getInt("id"));
                utilisateur.setNom(rs.getString("nom"));
                utilisateur.setPrenom(rs.getString("prenom"));
                utilisateur.setNomUtilisateur(rs.getString("nomUtilisateur"));
                utilisateur.setRole(rs.getString("role"));
                utilisateur.setAdmin(rs.getBoolean("admin"));
                utilisateur.setBibliothecaire(rs.getBoolean("bibliothecaire"));
                utilisateur.setAccueil(rs.getBoolean("accueil"));
                utilisateur.setAdherant(rs.getBoolean("adherant"));
                utilisateur.setEmprunter(rs.getBoolean("emprunter"));
                utilisateur.setOuvrage(rs.getBoolean("ouvrage"));
                utilisateur.setParametre(rs.getBoolean("parametre"));
                utilisateur.setStatistique(rs.getBoolean("statistique"));

                lblStatut.setText("Connecté avec succès : " + utilisateur.getNomUtilisateur());

                // Charger la page principale
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/BIBLIO.fxml"));
                Parent root = loader.load();

                // Récupération du contrôleur de la page principale
                BiblioController biblioController = loader.getController();
                biblioController.setUtilisateurConnecte(utilisateur); // Transmission des droits

                Scene scene = new Scene(root, 1300, 710);
                scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());

                Stage stage = new Stage();
                stage.setScene(scene);
                stage.show();

                // Fermer la fenêtre de login
                ((Stage) ((Node) event.getSource()).getScene().getWindow()).close();
            } else {
                lblStatut.setText("Identifiants incorrects !");
                afficherAlerte("Erreur de connexion", "Nom d'utilisateur ou mot de passe invalide.");
            }

        } catch (Exception e) {
            afficherAlerte("Erreur de connexion", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void Quitter(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Quitter l'application");
        alert.setHeaderText(null);
        alert.setContentText("Êtes-vous sûr de vouloir quitter U-Bibliotheque ?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                Stage stage = (Stage) btnQuitter.getScene().getWindow();
                stage.close();
            }
        });
    }

    private void afficherAlerte(String titre, String contenu) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(titre);
        alert.setContentText(contenu);
        alert.showAndWait();
    }
}
