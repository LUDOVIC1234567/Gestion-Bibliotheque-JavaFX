package application;

import dao.ParametreDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import modele.Parametre;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class ParametreController {

    @FXML private TextField txtNom;
    @FXML private TextField txtPrenom;
    @FXML private TextField txtNomUtilisateur;
    @FXML private TextField txtMotDePasse;
    @FXML private TextField txtRecherche;
    @FXML private ComboBox<String> cmbRole;

    @FXML private CheckBox chkAdmin;
    @FXML private CheckBox chkBibliothecaire;
    @FXML private CheckBox chkAccueil;
    @FXML private CheckBox chkAdherant;
    @FXML private CheckBox chkEmprunter;
    @FXML private CheckBox chkOuvrage;
    @FXML private CheckBox chkParametre;
    @FXML private CheckBox chkStatistique;

    @FXML private TableView<Parametre> tableUtilisateurs;
    @FXML private TableColumn<Parametre, Integer> colId;
    @FXML private TableColumn<Parametre, String> colNomUtilisateur;
    @FXML private TableColumn<Parametre, String> colRole;

    @FXML private Button btnAjouter;
    @FXML private Button btnSupprimer;
    @FXML private Button btnEnregistrer;

    private ParametreDao parametreDao;
    private ObservableList<Parametre> listeUtilisateurs;
    private Parametre utilisateurSelectionne;

    
    private Parametre utilisateurConnecte;

    public void setUtilisateurConnecte(Parametre utilisateur) {
        this.utilisateurConnecte = utilisateur;
    }
    @FXML
    public void initialize() {
        parametreDao = new ParametreDao();
        cmbRole.setItems(FXCollections.observableArrayList("Administrateur", "Bibliothécaire"));
        chargerTable();
        // *******************************************
        // 🔍 RECHERCHE DYNAMIQUE (AJOUT ICI)
        // *******************************************
        txtRecherche.textProperty().addListener((obs, oldVal, newVal) -> {
            rechercherUtilisateurs(newVal);
        });
    }
 // 🔍 MÉTHODE DE RECHERCHE DYNAMIQUE
    // *******************************************
    private void rechercherUtilisateurs(String critere) {
        if (critere == null || critere.trim().isEmpty()) {
            tableUtilisateurs.setItems(listeUtilisateurs); // réaffiche tout
            return;
        }

        try {
            List<Parametre> resultats = parametreDao.rechercher(critere);
            tableUtilisateurs.setItems(FXCollections.observableArrayList(resultats));
        } catch (SQLException e) {
            afficherAlerte("Erreur de recherche", e.getMessage());
        }
    }


    private void chargerTable() {
        try {
            listeUtilisateurs = FXCollections.observableArrayList(parametreDao.lister());
            tableUtilisateurs.setItems(listeUtilisateurs);
            colId.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getId()).asObject());
            colNomUtilisateur.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getNomUtilisateur()));
            colRole.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getRole()));

            tableUtilisateurs.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
                if (newSel != null) afficherDetails(newSel);
            });
        } catch (SQLException e) {
            afficherAlerte("Erreur lors du chargement", e.getMessage());
        }
    }

    private void afficherDetails(Parametre p) {
        utilisateurSelectionne = p;
        txtNom.setText(p.getNom());
        txtPrenom.setText(p.getPrenom());
        txtNomUtilisateur.setText(p.getNomUtilisateur());
        txtMotDePasse.setText(p.getMotDePasse());
        cmbRole.setValue(p.getRole());
        chkAdmin.setSelected(p.isAdmin());
        chkBibliothecaire.setSelected(p.isBibliothecaire());
        chkAccueil.setSelected(p.isAccueil());
        chkAdherant.setSelected(p.isAdherant());
        chkEmprunter.setSelected(p.isEmprunter());
        chkOuvrage.setSelected(p.isOuvrage());
        chkParametre.setSelected(p.isParametre());
        chkStatistique.setSelected(p.isStatistique());
    }

    @FXML
    private void ajouterUtilisateur(ActionEvent event) {
        utilisateurSelectionne = new Parametre();
        viderChamps();
    }

    @FXML
    private void enregistrerUtilisateur(ActionEvent event) {
        if (utilisateurSelectionne == null) utilisateurSelectionne = new Parametre();
        try {
            utilisateurSelectionne.setNom(txtNom.getText());
            utilisateurSelectionne.setPrenom(txtPrenom.getText());
            utilisateurSelectionne.setNomUtilisateur(txtNomUtilisateur.getText());
            utilisateurSelectionne.setMotDePasse(txtMotDePasse.getText());
            utilisateurSelectionne.setRole(cmbRole.getValue());
            utilisateurSelectionne.setAdmin(chkAdmin.isSelected());
            utilisateurSelectionne.setBibliothecaire(chkBibliothecaire.isSelected());
            utilisateurSelectionne.setAccueil(chkAccueil.isSelected());
            utilisateurSelectionne.setAdherant(chkAdherant.isSelected());
            utilisateurSelectionne.setEmprunter(chkEmprunter.isSelected());
            utilisateurSelectionne.setOuvrage(chkOuvrage.isSelected());
            utilisateurSelectionne.setParametre(chkParametre.isSelected());
            utilisateurSelectionne.setStatistique(chkStatistique.isSelected());

            if (utilisateurSelectionne.getId() == 0) {
                parametreDao.ajouter(utilisateurSelectionne);
                afficherAlerteInfo("Utilisateur ajouté avec succès !");
            } else {
                parametreDao.modifier(utilisateurSelectionne);
                afficherAlerteInfo("Utilisateur modifié avec succès !");
            }
            chargerTable();
            viderChamps();
        } catch (SQLException e) {
            afficherAlerte("Erreur d'enregistrement", e.getMessage());
        }
    }

    @FXML
    private void supprimerUtilisateur(ActionEvent event) {
        if (utilisateurSelectionne == null) {
            afficherAlerte("Aucun utilisateur sélectionné", "Veuillez sélectionner un utilisateur à supprimer.");
            return;
        }
        try {
            parametreDao.supprimer(utilisateurSelectionne.getId());
            afficherAlerteInfo("Utilisateur supprimé !");
            chargerTable();
            viderChamps();
        } catch (SQLException e) {
            afficherAlerte("Erreur de suppression", e.getMessage());
        }
    }

    private void viderChamps() {
        txtNom.clear();
        txtPrenom.clear();
        txtNomUtilisateur.clear();
        txtMotDePasse.clear();
        cmbRole.getSelectionModel().clearSelection();
        chkAdmin.setSelected(false);
        chkBibliothecaire.setSelected(false);
        chkAccueil.setSelected(false);
        chkAdherant.setSelected(false);
        chkEmprunter.setSelected(false);
        chkOuvrage.setSelected(false);
        chkParametre.setSelected(false);
        chkStatistique.setSelected(false);
    }

    private void afficherAlerte(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void afficherAlerteInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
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
