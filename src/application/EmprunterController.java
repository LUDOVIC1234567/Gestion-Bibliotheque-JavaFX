package application;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import dao.EmpruntDao;
import dao.UsagerDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import modele.Emprunt;
import modele.Parametre;
import modele.Usager;

public class EmprunterController {

    // === DAO et listes ===
    private EmpruntDao empruntDao;
    private ObservableList<Emprunt> listeEmprunts;

    // === Champs du formulaire ===
    @FXML private TextField txtNLecteur, txtMatricule, txtTitreDoc;
    @FXML private DatePicker dpDateEmprunt, dpDateRetour;
    @FXML private ComboBox<String> cmbNomLecteur;
    @FXML private Button btnNouveau, btnEnregistrer, btnModifier, btnSupprimer, btnRetour;

    // === Table ===
    @FXML private TableView<Emprunt> tableEmprunt;
    @FXML private TableColumn<Emprunt, Integer> colNLecteur, colMatricule;
    @FXML private TableColumn<Emprunt, String> colTitreDoc, colNomLecteur, colDateEmprunt, colDateRetour;

    // =========================================================
    // INITIALISATION
    // =========================================================
    
    
    private Parametre utilisateurConnecte;

    public void setUtilisateurConnecte(Parametre utilisateur) {
        this.utilisateurConnecte = utilisateur;
    }
    @FXML
    public void initialize() {
        empruntDao = new EmpruntDao();
        listeEmprunts = FXCollections.observableArrayList();

        // Configuration des colonnes
        colNLecteur.setCellValueFactory(new PropertyValueFactory<>("nLecteur"));
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colTitreDoc.setCellValueFactory(new PropertyValueFactory<>("titreDoc"));
        colNomLecteur.setCellValueFactory(new PropertyValueFactory<>("nomLecteur"));
        colDateEmprunt.setCellValueFactory(new PropertyValueFactory<>("dateEmprunt"));
        colDateRetour.setCellValueFactory(new PropertyValueFactory<>("dateRetour"));

        tableEmprunt.setItems(listeEmprunts);
        chargerTable();
        chargerUsagers();
     // ========================
     // AJOUT AUTOMATIQUE DE LA DATE DE RETOUR (+14 jours)
     // ========================
     dpDateEmprunt.valueProperty().addListener((obs, oldValue, newValue) -> {
         if (newValue != null) {
             dpDateRetour.setValue(newValue.plusDays(14));
         }
     });


        // Le matricule est saisi manuellement → on ne remplit plus automatiquement depuis Usager
        tableEmprunt.setOnMouseClicked(e -> selectionnerLigne());

        verrouillerChamps(true);
    }

    // =========================================================
    // CHARGEMENT DES DONNÉES
    // =========================================================
    private void chargerTable() {
        listeEmprunts.clear();
        listeEmprunts.addAll(empruntDao.listerEmprunts());
    }

    private void chargerUsagers() {
        UsagerDao udao = new UsagerDao();
        List<Usager> usagers = udao.getAllUsagers();

        cmbNomLecteur.getItems().clear();
        for (Usager u : usagers) {
            cmbNomLecteur.getItems().add(u.getNom() + " " + u.getPrenom());
        }
    }

    // =========================================================
    // BOUTONS ET ACTIONS
    // =========================================================

    @FXML
    private void Nouveau(ActionEvent event) {
        reinitialiserChamps();
        verrouillerChamps(false);
        cmbNomLecteur.requestFocus();
    }

    @FXML
    private void Enregistrer(ActionEvent event) {
        try {
            if (!validerFormulaire()) return;

            Emprunt e = new Emprunt(
                Integer.parseInt(txtNLecteur.getText()),
                Integer.parseInt(txtMatricule.getText()), // saisi à la main
                txtTitreDoc.getText(),
                cmbNomLecteur.getValue(),
                dpDateEmprunt.getValue() != null ? dpDateEmprunt.getValue().toString() : "",
                dpDateRetour.getValue() != null ? dpDateRetour.getValue().toString() : ""
            );

            if (empruntDao.ajouterEmprunt(e)) {
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Emprunt enregistré avec succès !");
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
 // ======================= AJOUT : MÉTHODE MODIFIER =======================
    @FXML
    private void Modifier(ActionEvent event) {
        try {
            if (txtMatricule.getText().isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un emprunt à modifier !");
                return;
            }

            Emprunt e = new Emprunt(
                Integer.parseInt(txtNLecteur.getText()),
                Integer.parseInt(txtMatricule.getText()),
                txtTitreDoc.getText(),
                cmbNomLecteur.getValue(),
                dpDateEmprunt.getValue() != null ? dpDateEmprunt.getValue().toString() : "",
                dpDateRetour.getValue() != null ? dpDateRetour.getValue().toString() : ""
            );

            boolean ok = empruntDao.modifierEmprunt(e);

            if (ok) {
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Emprunt modifié avec succès !");
                chargerTable();
                reinitialiserChamps();
                verrouillerChamps(true);
            } else {
                showAlert(Alert.AlertType.ERROR, "Erreur", "La modification a échoué !");
            }

        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Erreur : " + ex.getMessage());
        }
    }

    
    @FXML
    private void Supprimer(ActionEvent event) {
        Emprunt e = tableEmprunt.getSelectionModel().getSelectedItem();
        if (e == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un emprunt à supprimer !");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer l'emprunt");
        confirm.setContentText("Supprimer l'emprunt de " + e.getNomLecteur() + " ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response.getText().equals("OK")) {
                if (empruntDao.supprimerEmprunt(e.getMatricule())) {
                    showAlert(Alert.AlertType.INFORMATION, "Succès", "Emprunt supprimé !");
                    chargerTable();
                    reinitialiserChamps();
                    verrouillerChamps(true);
                } else {
                    showAlert(Alert.AlertType.ERROR, "Erreur", "Échec de suppression !");
                }
            }
        });
    }

    // =========================================================
    // OUTILS INTERNES
    // =========================================================
    private boolean validerFormulaire() {
        if (txtNLecteur.getText().isEmpty() || txtMatricule.getText().isEmpty() ||
            txtTitreDoc.getText().isEmpty() || cmbNomLecteur.getValue() == null ||
            dpDateEmprunt.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Champs obligatoires", 
                "Veuillez remplir tous les champs obligatoires !");
            return false;
        }
        try {
            Integer.parseInt(txtNLecteur.getText());
            Integer.parseInt(txtMatricule.getText());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Numéros invalides !");
            return false;
        }
        return true;
    }

    private void reinitialiserChamps() {
        txtNLecteur.clear();
        txtMatricule.clear();
        txtTitreDoc.clear();
        dpDateEmprunt.setValue(null);
        dpDateRetour.setValue(null);
        cmbNomLecteur.setValue(null);
    }

    private void verrouillerChamps(boolean verrouiller) {
        txtNLecteur.setDisable(verrouiller);
        txtMatricule.setDisable(verrouiller);
        txtTitreDoc.setDisable(verrouiller);
        dpDateEmprunt.setDisable(verrouiller);
        dpDateRetour.setDisable(verrouiller);
        cmbNomLecteur.setDisable(verrouiller);
        
        btnEnregistrer.setDisable(verrouiller);
        btnSupprimer.setDisable(verrouiller);
        btnModifier.setDisable(verrouiller);   // AJOUT
        btnNouveau.setDisable(false);
    }

    private void selectionnerLigne() {
        Emprunt e = tableEmprunt.getSelectionModel().getSelectedItem();
        if (e != null) {
            txtNLecteur.setText(String.valueOf(e.getNLecteur()));
            txtMatricule.setText(String.valueOf(e.getMatricule()));
            txtTitreDoc.setText(e.getTitreDoc());
            cmbNomLecteur.setValue(e.getNomLecteur());

            try {
                dpDateEmprunt.setValue(
                    e.getDateEmprunt() != null && !e.getDateEmprunt().isEmpty()
                        ? LocalDate.parse(e.getDateEmprunt()) : null
                );
                dpDateRetour.setValue(
                    e.getDateRetour() != null && !e.getDateRetour().isEmpty()
                        ? LocalDate.parse(e.getDateRetour()) : null
                );
            } catch (Exception ex) {
                dpDateEmprunt.setValue(null);
                dpDateRetour.setValue(null);
            }

            verrouillerChamps(false);
            btnModifier.setDisable(false);   // AJOUT

        }
    }

    private void showAlert(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // =========================================================
    // NAVIGATION
    // =========================================================
    public void Suivant(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/Ouvrage.fxml"));
        Scene scene = new Scene(loader.load());
		scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
		
		 Object controller = loader.getController();
	        if (controller instanceof BiblioController) {
	            ((BiblioController) controller).setUtilisateurConnecte(utilisateurConnecte);
	        }


        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        stage.setScene(scene);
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
    
    
    @FXML
    private void voirHistorique(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/HistoriqueEmprunt.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());

            // Récupérer le contrôleur de la fenêtre Historique
            HistoriqueEmpruntController controller = loader.getController();

            // Transférer éventuellement l'utilisateur connecté (si tu le gères déjà)
            if (this.utilisateurConnecte != null) {
                controller.setUtilisateurConnecte(utilisateurConnecte);
            }

            // Afficher la nouvelle fenêtre dans le même stage
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Historique des emprunts");

        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur d’ouverture");
            alert.setHeaderText("Impossible d’ouvrir l’historique");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    
    
}
