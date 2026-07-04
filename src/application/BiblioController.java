package application;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Map;
import java.util.ResourceBundle;

import dao.DashboardDao;
import modele.Parametre;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.stage.Stage;

public class BiblioController implements Initializable {

    // ====================== BOUTONS DE NAVIGATION ======================
    @FXML private Button btnAccueil;
    @FXML private Button btnAdherant;
    @FXML private Button btnEmprunter;
    @FXML private Button btnOuvrage;
    @FXML private Button btnParametre;
    @FXML private Button btnStatistique;

    // ====================== ÉLÉMENTS DU TABLEAU DE BORD ======================
    @FXML private Label lblTotalOuvrages;
    @FXML private Label lblNouveauxInscrits;
    @FXML private Label lblEmpruntsRetard;
    @FXML private Label lblEtudiants;
    @FXML private Label lblEnseignants;

    // ====================== TOP EMPRUNTS ======================
    @FXML private Label lblTop1Titre;
    @FXML private Label lblTop2Titre;
    @FXML private Label lblTop3Titre;
    @FXML private ProgressBar barTop1;
    @FXML private ProgressBar barTop2;
    @FXML private ProgressBar barTop3;

    // ====================== GRAPHIQUE ======================
    @FXML private BarChart<String, Number> chartEmprunts;

    // ====================== DAO ======================
    private final DashboardDao dao = new DashboardDao();

    // ====================== UTILISATEUR CONNECTÉ ======================
    private Parametre utilisateurConnecte;

    // ======================================================
    // ATTRIBUTION DES PRIVILÈGES
    // ======================================================
    public void setUtilisateurConnecte(Parametre utilisateur) {
        this.utilisateurConnecte = utilisateur;
        if (utilisateur != null) {
            btnAccueil.setDisable(!utilisateur.isAccueil());
            btnAdherant.setDisable(!utilisateur.isAdherant());
            btnEmprunter.setDisable(!utilisateur.isEmprunter());
            btnOuvrage.setDisable(!utilisateur.isOuvrage());
            btnParametre.setDisable(!utilisateur.isParametre());
            btnStatistique.setDisable(!utilisateur.isStatistique());
        }
    }

    // ======================================================
    // INITIALISATION DU TABLEAU DE BORD
    // ======================================================
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            chargerStatistiques();
            chargerGraphiqueEmprunts();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void chargerStatistiques() throws SQLException {
        lblTotalOuvrages.setText(String.valueOf(dao.getTotalOuvrages()));
        lblNouveauxInscrits.setText(String.valueOf(dao.getNouveauxInscrits()));
        lblEmpruntsRetard.setText(String.valueOf(dao.getEmpruntsEnRetard()));
        lblEtudiants.setText(String.valueOf(dao.getTotalEtudiants()));
        lblEnseignants.setText(String.valueOf(dao.getTotalEnseignants()));
    }

    private void chargerGraphiqueEmprunts() throws SQLException {
        Map<String, Integer> data = dao.getEmpruntsParMois();
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Emprunts par mois");

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            serie.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        chartEmprunts.getData().clear();
        chartEmprunts.getData().add(serie);
    }

    // ======================================================
    // MÉTHODES DE NAVIGATION
    // ======================================================
    public void Adherant(ActionEvent event) throws IOException {
        changerScene(event, "/application/Adherant.fxml");
    }

    public void Ouvrage(ActionEvent event) throws IOException {
        changerScene(event, "/application/Ouvrage.fxml");
    }

    public void Retour(ActionEvent event) throws IOException {
        changerScene(event, "/application/BIBLIO.fxml");
    }

    public void Emprunter(ActionEvent event) throws IOException {
        changerScene(event, "/application/Emprunter.fxml");
    }

    public void Statistique(ActionEvent event) throws IOException {
        changerScene(event, "/application/Statistique.fxml");
    }

    public void Parametre(ActionEvent event) throws IOException {
        changerScene(event, "/application/Parametre.fxml");
    }

    public void Accueil(ActionEvent event) throws IOException {
        changerScene(event, "/application/BIBLIO.fxml");
    }

    public void Tableau_de_Bord(ActionEvent event) throws IOException {
        changerScene(event, "/application/BIBLIO.fxml");
    }

    public void Deconnexion(ActionEvent event) throws IOException {
        changerScene(event, "/application/Login.fxml");
    }

    public void Precedent(ActionEvent event) throws IOException {
        changerScene(event, "/application/Adherant.fxml");
    }

    public void Suivant(ActionEvent event) throws IOException {
        changerScene(event, "/application/Emprunter.fxml");
    }

    // ======================================================
    // CHANGEMENT DE SCÈNE AVEC TRANSFERT D’UTILISATEUR
    // ======================================================
    private void changerScene(ActionEvent event, String fxmlPath) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());

        Object controller = loader.getController();

        // 🔹 Vérification avant d’appeler la méthode pour éviter NullPointerException
        try {
            if (controller instanceof BiblioController) {
                ((BiblioController) controller).setUtilisateurConnecte(utilisateurConnecte);
            } else if (controller instanceof AdherantController) {
                ((AdherantController) controller).setUtilisateurConnecte(utilisateurConnecte);
            } else if (controller instanceof OuvrageController) {
                ((OuvrageController) controller).setUtilisateurConnecte(utilisateurConnecte);
            } else if (controller instanceof EmprunterController) {
                ((EmprunterController) controller).setUtilisateurConnecte(utilisateurConnecte);
            } else if (controller instanceof ParametreController) {
                ((ParametreController) controller).setUtilisateurConnecte(utilisateurConnecte);
            } else if (controller instanceof StatistiqueController) {
                ((StatistiqueController) controller).setUtilisateurConnecte(utilisateurConnecte);
            }
        } catch (Exception e) {
            // ⚠️ Empêche un crash si le contrôleur cible ne gère pas cette méthode
            System.err.println("⚠️ Impossible de transférer l’utilisateur : " + e.getMessage());
        }

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(scene);
    }
}
