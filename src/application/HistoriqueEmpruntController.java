package application;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

import dao.EmpruntDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import modele.Emprunt;
import modele.Parametre;

public class HistoriqueEmpruntController implements Initializable {

    // === FXML ===
    @FXML private TableView<Emprunt> tableHistorique;
    @FXML private TableColumn<Emprunt, String> colNomLecteur;
    @FXML private TableColumn<Emprunt, String> colTitreLivre;
    @FXML private TableColumn<Emprunt, String> colAuteur;
    @FXML private TableColumn<Emprunt, String> colDateEmprunt;
    @FXML private TableColumn<Emprunt, String> colDateRetour;
    @FXML private TextField txtRecherche;
    @FXML private Button btnActualiser;
    @FXML private Button btnAnnuler;

    private EmpruntDao dao;
    private ObservableList<Emprunt> emprunts;
    private Parametre utilisateurConnecte;

    // ==========================================================
    // Initialisation automatique à l’ouverture
    // ==========================================================
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dao = new EmpruntDao();

        // Associer les colonnes du tableau aux attributs du modèle
        colNomLecteur.setCellValueFactory(new PropertyValueFactory<>("nomLecteur"));
        colTitreLivre.setCellValueFactory(new PropertyValueFactory<>("titreDoc"));
        colAuteur.setCellValueFactory(new PropertyValueFactory<>("matricule")); // ⚠️ pas d’attribut auteur dans ton modèle
        colDateEmprunt.setCellValueFactory(new PropertyValueFactory<>("dateEmprunt"));
        colDateRetour.setCellValueFactory(new PropertyValueFactory<>("dateRetour"));

        chargerEmpruntsRecents();

        // Recherche dynamique
        txtRecherche.textProperty().addListener((obs, oldText, newText) -> rechercher(newText));
    }

    // ==========================================================
    // Charger les emprunts récents
    // ==========================================================
    private void chargerEmpruntsRecents() {
        try {
            List<Emprunt> liste = dao.listerEmprunts(); // déjà trié DESC par date
            emprunts = FXCollections.observableArrayList(liste);
            tableHistorique.setItems(emprunts);
        } catch (Exception e) {
            afficherErreur("Erreur de chargement", "Impossible de charger les emprunts récents", e.getMessage());
        }
    }

    // ==========================================================
    // Recherche dans la table
    // ==========================================================
    private void rechercher(String texte) {
        if (texte == null || texte.isEmpty()) {
            tableHistorique.setItems(emprunts);
        } else {
            List<Emprunt> resultats = dao.rechercherParNomLecteur(texte);
            tableHistorique.setItems(FXCollections.observableArrayList(resultats));
        }
    }

    // ==========================================================
    // Bouton Actualiser
    // ==========================================================
    @FXML
    private void Actualiser(ActionEvent event) {
        chargerEmpruntsRecents();
    }

    // ==========================================================
    // Bouton Annuler → Retour tableau de bord
    // ==========================================================
    @FXML
    private void Annuler(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/Emprunter.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());

        Object controller = loader.getController();
        if (controller instanceof EmprunterController) {
            ((EmprunterController) controller).setUtilisateurConnecte(utilisateurConnecte);
        }

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(scene);
    }

    // ==========================================================
    // Méthode pour passer l’utilisateur connecté
    // ==========================================================
    public void setUtilisateurConnecte(Parametre utilisateur) {
        this.utilisateurConnecte = utilisateur;
    }

    // ==========================================================
    // Affichage d’erreur
    // ==========================================================
    private void afficherErreur(String titre, String entete, String message) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(titre);
        a.setHeaderText(entete);
        a.setContentText(message);
        a.showAndWait();
    }
}
