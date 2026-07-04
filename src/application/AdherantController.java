package application;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import dao.UsagerDao;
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
import modele.Parametre;
import modele.Usager;

public class AdherantController {

    // === Champs du formulaire ===
    @FXML private TextField txtMatricule, txtNom, txtPrenom, txtTelephone, txtFiliere, txtNiveau, txtAnneeUniversitaire;
    @FXML private ComboBox<String> cmbGenre, cmbDepartement;
    @FXML private DatePicker dtpDateNaiss;
    @FXML private CheckBox chbEtudiant, chbEnseignant;
    @FXML private Button btnNouveau, btnEnregistrer, btnModifier, btnSupprimer;

    // === TableView et colonnes ===
    @FXML private TableView<Usager> tableUsager;
    @FXML private TableColumn<Usager, Integer> colMatricule;
    @FXML private TableColumn<Usager, String> colNom, colPrenom, colGenre, colDateNaiss, colNiveau, colFiliere, colAnneeUniversitaire, colDepartement, colTelephone, colType;

    // === DAO et liste observable ===
    private final UsagerDao dao = new UsagerDao();
    private final ObservableList<Usager> listeUsagers = FXCollections.observableArrayList();

    // =========================================================
    // INITIALISATION
    // =========================================================
    
    
    
    private Parametre utilisateurConnecte;

    public void setUtilisateurConnecte(Parametre utilisateur) {
        this.utilisateurConnecte = utilisateur;
    }
    @FXML
    public void initialize() {

        cmbGenre.getItems().addAll("Masculin", "Féminin");
        cmbGenre.setValue("Masculin");
        cmbDepartement.getItems().addAll("High-Tech", "ST", "Business-School", "SEG");
        cmbDepartement.setValue("High-Tech");

     // TableView columns
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colGenre.setCellValueFactory(new PropertyValueFactory<>("genre"));
        colDateNaiss.setCellValueFactory(new PropertyValueFactory<>("dateNaiss"));
        colNiveau.setCellValueFactory(new PropertyValueFactory<>("niveau"));
        colFiliere.setCellValueFactory(new PropertyValueFactory<>("filiere"));
        colAnneeUniversitaire.setCellValueFactory(new PropertyValueFactory<>("anneeUniversitaire"));
        colDepartement.setCellValueFactory(new PropertyValueFactory<>("departement"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));

        afficherTous();

        // ✅ Activation automatique des champs à la sélection
        tableUsager.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                chargerUsagerSelectionne(newSel);
                verrouillerChamps(false);
                btnEnregistrer.setDisable(true);
                btnModifier.setDisable(false);
                btnSupprimer.setDisable(false);
                btnNouveau.setDisable(true);
            }
        });
        verrouillerChamps(true);
        btnModifier.setDisable(true);
        btnSupprimer.setDisable(true);

        chbEtudiant.setOnAction(e -> activerModeEtudiant());
        chbEnseignant.setOnAction(e -> activerModeEnseignant());
    }

    // =========================================================
    // AJOUT NOUVEL USAGER
    // =========================================================
    @FXML
    private void Nouveau(ActionEvent event) {
        reinitialiserChamps();
        verrouillerChamps(false);
    }

    @FXML
    private void Enregistrer(ActionEvent event) {
        if (txtNom.getText().isEmpty() || txtPrenom.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Champs manquants", "Veuillez remplir les champs obligatoires !");
            return;
        }

        String type = chbEtudiant.isSelected() ? "Etudiant"
                    : chbEnseignant.isSelected() ? "Enseignant"
                    : "";

        if (type.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Type manquant", "Veuillez sélectionner le type (Étudiant ou Enseignant).");
            return;
        }

        String dateNaiss = (dtpDateNaiss.getValue() != null)
                ? dtpDateNaiss.getValue().format(DateTimeFormatter.ISO_DATE)
                : "";

        Usager u = new Usager(
                txtNom.getText(),
                txtPrenom.getText(),
                cmbGenre.getValue(),
                dateNaiss,
                txtNiveau.getText(),
                txtFiliere.getText(),
                txtAnneeUniversitaire.getText(),
                cmbDepartement.getValue(),
                txtTelephone.getText(),
                type
        );

        boolean succes = dao.ajouterUsager(u);

        if (succes) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Usager enregistré avec succès !");
            afficherTous();
            reinitialiserChamps();
            verrouillerChamps(true);
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "L'opération a échoué !");
        }
    }

    // =========================================================
    // MODIFIER UN USAGER
    // =========================================================
    @FXML
    private void Modifier(ActionEvent event) {
        if (txtMatricule.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Sélection requise", "Veuillez sélectionner un usager à modifier.");
            return;
        }

        String dateNaiss = (dtpDateNaiss.getValue() != null)
                ? dtpDateNaiss.getValue().format(DateTimeFormatter.ISO_DATE)
                : "";

        Usager u = new Usager(
                Integer.parseInt(txtMatricule.getText()),
                txtNom.getText(),
                txtPrenom.getText(),
                cmbGenre.getValue(),
                dateNaiss,
                txtNiveau.getText(),
                txtFiliere.getText(),
                txtAnneeUniversitaire.getText(),
                cmbDepartement.getValue(),
                txtTelephone.getText(),
                chbEtudiant.isSelected() ? "Etudiant" : "Enseignant"
        );

        boolean succes = dao.modifierUsager(u);

        if (succes) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Usager modifié avec succès !");
            afficherTous();
            reinitialiserChamps();
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "La modification a échoué !");
        }
    }

    // =========================================================
    // SUPPRIMER UN USAGER
    // =========================================================
    @FXML
    private void Supprimer(ActionEvent event) {
        if (txtMatricule.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Sélection requise", "Veuillez sélectionner un usager à supprimer.");
            return;
        }

        int matricule = Integer.parseInt(txtMatricule.getText());
        boolean succes = dao.supprimerUsager(matricule);

        if (succes) {
            showAlert(Alert.AlertType.INFORMATION, "Succès", "Usager supprimé avec succès !");
            afficherTous();
            reinitialiserChamps();
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "La suppression a échoué !");
        }
    }

    // =========================================================
    // AFFICHER TOUS LES USAGERS
    // =========================================================
    @FXML
   

    private void afficherTous() {
        listeUsagers.clear();
        List<Usager> usagers = dao.getAllUsagers();
        listeUsagers.addAll(usagers);
        tableUsager.setItems(listeUsagers);
    }

    // =========================================================
    // OUTILS D'INTERFACE
    // =========================================================
    private void chargerUsagerSelectionne(Usager u) {
        txtMatricule.setText(String.valueOf(u.getMatricule()));
        txtNom.setText(u.getNom());
        txtPrenom.setText(u.getPrenom());
        cmbGenre.setValue(u.getGenre());
        cmbDepartement.setValue(u.getDepartement());
        txtTelephone.setText(u.getTelephone());
        txtFiliere.setText(u.getFiliere());
        txtNiveau.setText(u.getNiveau());
        txtAnneeUniversitaire.setText(u.getAnneeUniversitaire());
        chbEtudiant.setSelected(u.getType().equalsIgnoreCase("Etudiant"));
        chbEnseignant.setSelected(u.getType().equalsIgnoreCase("Enseignant"));
    }

    private void reinitialiserChamps() {
        txtMatricule.clear();
        txtNom.clear();
        txtPrenom.clear();
        txtTelephone.clear();
        txtFiliere.clear();
        txtNiveau.clear();
        txtAnneeUniversitaire.clear();
        cmbGenre.setValue("Masculin");
        cmbDepartement.setValue("High-Tech");
        dtpDateNaiss.setValue(null);
        chbEtudiant.setSelected(false);
        chbEnseignant.setSelected(false);
    }

    private void showAlert(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void verrouillerChamps(boolean verrouiller) {
        txtNom.setDisable(verrouiller);
        txtPrenom.setDisable(verrouiller);
        cmbGenre.setDisable(verrouiller);
        cmbDepartement.setDisable(verrouiller);
        dtpDateNaiss.setDisable(verrouiller);
        txtAnneeUniversitaire.setDisable(verrouiller);
        txtTelephone.setDisable(verrouiller);
        chbEtudiant.setDisable(verrouiller);
        chbEnseignant.setDisable(verrouiller);
        txtFiliere.setDisable(verrouiller);
        txtNiveau.setDisable(verrouiller);
        btnEnregistrer.setDisable(verrouiller);
    }

    private void activerModeEtudiant() {
        if (chbEtudiant.isSelected()) {
            chbEnseignant.setSelected(false);
            txtFiliere.setDisable(false);
            txtNiveau.setDisable(false);
        }
    }

    private void activerModeEnseignant() {
        if (chbEnseignant.isSelected()) {
            chbEtudiant.setSelected(false);
            txtFiliere.setDisable(true);
            txtNiveau.setDisable(true);
        }
    }

    // =========================================================
    // NAVIGATION
    // =========================================================
    @FXML
    public void Suivant(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/Emprunter.fxml"));
        Scene scene = new Scene(loader.load());
		scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());

		 Object controller = loader.getController();
	        if (controller instanceof BiblioController) {
	            ((BiblioController) controller).setUtilisateurConnecte(utilisateurConnecte);
	        }

		
		
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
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
    private void RegistrePointage(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/Pointage.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());

            // Récupérer le contrôleur de la fenêtre Historique
            PointageController controller = loader.getController();

       

            // Afficher la nouvelle fenêtre dans le même stage
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Registre de pointage");

        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur d’ouverture");
            alert.setHeaderText("Impossible d’ouvrir le registre");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
}
