package application;

import java.io.IOException;
import java.util.List;

import dao.OuvrageDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import modele.Ouvrage;
import modele.Parametre;

public class OuvrageController {

    // === DAO & Liste ===
    private OuvrageDao ouvrageDao;
    private ObservableList<Ouvrage> listeOuvrages;

    // === Champs du formulaire ===
    @FXML private TextField txtNumero, txtTitreLivre, txtAuteur, txtEdition, txtCategorie, txtNbreExemplaire, txtRecherche;
    @FXML private Button btnNouveau, btnEnregistrer, btnModifier, btnSupprimer, btnRechercher, btnRetour;

    // === TableView ===
    @FXML private TableView<Ouvrage> tableOuvrage;
    @FXML private TableColumn<Ouvrage, Integer> colNumero, colNbreExemplaire;
    @FXML private TableColumn<Ouvrage, String> colTitreLivre, colAuteur, colEdition, colCategorie;

    // =========================================================
    // INITIALISATION
    // =========================================================
    
    
    private Parametre utilisateurConnecte;

    public void setUtilisateurConnecte(Parametre utilisateur) {
        this.utilisateurConnecte = utilisateur;
    }
    @FXML
    public void initialize() {
        ouvrageDao = new OuvrageDao();
        listeOuvrages = FXCollections.observableArrayList();

        // Configuration des colonnes
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        colTitreLivre.setCellValueFactory(new PropertyValueFactory<>("titreLivre"));
        colAuteur.setCellValueFactory(new PropertyValueFactory<>("auteur"));
        colEdition.setCellValueFactory(new PropertyValueFactory<>("edition"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colNbreExemplaire.setCellValueFactory(new PropertyValueFactory<>("nbreExemplaire"));

        tableOuvrage.setItems(listeOuvrages);

        chargerTable();
        tableOuvrage.setOnMouseClicked(e -> selectionnerLigne());
        verrouillerChamps(true);
    }

    // =========================================================
    // CHARGEMENT DES DONNÉES
    // =========================================================
    private void chargerTable() {
        listeOuvrages.clear();
        listeOuvrages.addAll(ouvrageDao.listerOuvrages());
    }

    // =========================================================
    // BOUTONS ET ACTIONS
    // =========================================================

    @FXML
    private void Nouveau(ActionEvent event) {
        reinitialiserChamps();
        verrouillerChamps(false);
        txtTitreLivre.requestFocus();
    }

    @FXML
    private void Enregistrer(ActionEvent event) {
        try {
            if (!validerFormulaire()) return;

            Ouvrage o = new Ouvrage(
                0, // numéro auto-incrémenté
                txtTitreLivre.getText(),
                txtAuteur.getText(),
                txtEdition.getText(),
                txtCategorie.getText(),
                Integer.parseInt(txtNbreExemplaire.getText())
            );

            if (ouvrageDao.ajouterOuvrage(o)) {
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Ouvrage enregistré avec succès !");
                chargerTable();
                reinitialiserChamps();
                verrouillerChamps(true);
            } else {
                showAlert(Alert.AlertType.ERROR, "Erreur", "L'enregistrement a échoué !");
            }
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur : " + ex.getMessage());
        }
    }

    @FXML
    private void Modifier(ActionEvent event) {
        Ouvrage o = tableOuvrage.getSelectionModel().getSelectedItem();
        if (o == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un ouvrage à modifier !");
            return;
        }

        if (!validerFormulaire()) return;

        Ouvrage modif = new Ouvrage(
            Integer.parseInt(txtNumero.getText()),
            txtTitreLivre.getText(),
            txtAuteur.getText(),
            txtEdition.getText(),
            txtCategorie.getText(),
            Integer.parseInt(txtNbreExemplaire.getText())
        );

        if (ouvrageDao.modifierOuvrage(modif)) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Ouvrage modifié avec succès !");
            chargerTable();
            reinitialiserChamps();
            verrouillerChamps(true);
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "La modification a échoué !");
        }
    }

    @FXML
    private void Supprimer(ActionEvent event) {
        Ouvrage o = tableOuvrage.getSelectionModel().getSelectedItem();
        if (o == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un ouvrage à supprimer !");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer l'ouvrage");
        confirm.setContentText("Voulez-vous vraiment supprimer \"" + o.getTitreLivre() + "\" ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response.getText().equals("OK")) {
                if (ouvrageDao.supprimerOuvrage(o.getNumero())) {
                    showAlert(Alert.AlertType.INFORMATION, "Succès", "Ouvrage supprimé !");
                    chargerTable();
                    reinitialiserChamps();
                    verrouillerChamps(true);
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Échec de suppression !");
                }
            }
        });
    }

    @FXML
    private void Rechercher(ActionEvent event) {
        String motCle = txtRecherche.getText().trim();
        if (motCle.isEmpty()) {
            chargerTable();
            return;
        }

        List<Ouvrage> resultats = ouvrageDao.rechercherParTitre(motCle);
        listeOuvrages.setAll(resultats);

        if (resultats.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Aucun résultat", "Aucun ouvrage trouvé pour ce mot-clé.");
        }
    }

    @FXML
    private void Retour(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/Menu.fxml"));
        Scene scene = new Scene(loader.load());
		scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(scene);
    }

    // =========================================================
    // OUTILS INTERNES
    // =========================================================
    private boolean validerFormulaire() {
        if (txtTitreLivre.getText().isEmpty() || txtAuteur.getText().isEmpty() || txtCategorie.getText().isEmpty()
                || txtNbreExemplaire.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Champs obligatoires", "Veuillez remplir tous les champs requis !");
            return false;
        }
        try {
            Integer.parseInt(txtNbreExemplaire.getText());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Le nombre d’exemplaires doit être un entier !");
            return false;
        }
        return true;
    }

    private void reinitialiserChamps() {
        txtNumero.clear();
        txtTitreLivre.clear();
        txtAuteur.clear();
        txtEdition.clear();
        txtCategorie.clear();
        txtNbreExemplaire.clear();
    }

    private void verrouillerChamps(boolean verrouiller) {
        txtNumero.setDisable(true); // auto-incrément
        txtTitreLivre.setDisable(verrouiller);
        txtAuteur.setDisable(verrouiller);
        txtEdition.setDisable(verrouiller);
        txtCategorie.setDisable(verrouiller);
        txtNbreExemplaire.setDisable(verrouiller);

        btnEnregistrer.setDisable(verrouiller);
        btnModifier.setDisable(verrouiller);
        btnSupprimer.setDisable(verrouiller);
        btnNouveau.setDisable(false);
    }

    private void selectionnerLigne() {
        Ouvrage o = tableOuvrage.getSelectionModel().getSelectedItem();
        if (o != null) {
            txtNumero.setText(String.valueOf(o.getNumero()));
            txtTitreLivre.setText(o.getTitreLivre());
            txtAuteur.setText(o.getAuteur());
            txtEdition.setText(o.getEdition());
            txtCategorie.setText(o.getCategorie());
            txtNbreExemplaire.setText(String.valueOf(o.getNbreExemplaire()));
            verrouillerChamps(false);
        }
    }

    private void showAlert(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    public void Tableau_de_Bord(ActionEvent event) throws IOException {
		FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/BIBLIO.fxml"));
				Scene scene = new Scene(loader.load());
				scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
				
				 Object controller = loader.getController();
			        if (controller instanceof BiblioController) {
			            ((BiblioController) controller).setUtilisateurConnecte(utilisateurConnecte);
			        }


        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        stage.setScene(scene);
	}
}
