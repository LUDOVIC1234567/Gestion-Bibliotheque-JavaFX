package application;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

import dao.StatistiqueDao;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import modele.Parametre;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;

/**
 * Contrôleur Statistique.fxml
 * Gère les statistiques globales et le graphique des emprunts mensuels.
 */
public class StatistiqueController {

    @FXML private Label lblTotalOuvrages;
    @FXML private Label lblEmpruntsMois;
    @FXML private Label lblEnRetard;
    @FXML private Label lblTotalUsagers;
    @FXML private Label lblEtudiants;
    @FXML private Label lblEnseignants;

    @FXML private BarChart<String, Number> chartStats;
    
 // 🔵 AJOUT : BarChart pour les catégories
    @FXML private BarChart<String, Number> chartCategorie;


    private StatistiqueDao dao;
    
    private Parametre utilisateurConnecte;

    public void setUtilisateurConnecte(Parametre utilisateur) {
        this.utilisateurConnecte = utilisateur;
    }

    @FXML
    public void initialize() {
        dao = new StatistiqueDao();

        // ✅ Charger automatiquement les statistiques à l'ouverture
        try {
            chargerStatistiquesEtGraphique();
            
            // 🔵 AJOUT : Charger le graphique catégories
            chargerGraphiqueCategorie();

        } catch (Exception e) {
            afficherErreur("Erreur de chargement", "Impossible d’afficher les statistiques au démarrage", e);
        }
    }
    
    // 🔵 AJOUT : Méthode qui charge le graphique "Ouvrages par catégorie"
    private void chargerGraphiqueCategorie() {
        try {
            chartCategorie.getData().clear();

            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            serie.setName("Ouvrages par catégorie");

            Map<String, Integer> stats = dao.getOuvragesParCategorie();

            stats.forEach((categorie, total) -> {
                serie.getData().add(new XYChart.Data<>(categorie, total));
            });

            chartCategorie.getData().add(serie);

        } catch (Exception e) {
            afficherErreur("Erreur graphique catégorie", "Impossible de charger les catégories", e);
        }
    }

    // ✅ Méthode réutilisable (appelée aussi par le bouton "Actualiser")
    private void chargerStatistiquesEtGraphique() {
        try {
            int totalOuvrages = dao.getTotalOuvrages();
            int empruntsMois = dao.getEmpruntsCeMois();
            int enRetard = dao.getEmpruntsEnRetard();
            int totalUsagers = dao.getTotalUsagers();
            int etudiants = dao.getTotalEtudiants();
            int enseignants = dao.getTotalEnseignants();

            lblTotalOuvrages.setText(String.valueOf(totalOuvrages));
            lblEmpruntsMois.setText(String.valueOf(empruntsMois));
            lblEnRetard.setText(String.valueOf(enRetard));
            lblTotalUsagers.setText(String.valueOf(totalUsagers));
            lblEtudiants.setText(String.valueOf(etudiants));
            lblEnseignants.setText(String.valueOf(enseignants));

            // --- Mettre à jour le graphique ---
            chartStats.getData().clear();
            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            serie.setName("Emprunts par mois");

            dao.getEmpruntsParMois().forEach((mois, total) -> {
                serie.getData().add(new XYChart.Data<>(mois, total));
            });

            chartStats.getData().add(serie);

        } catch (Exception e) {
            afficherErreur("Erreur de connexion", "Impossible de charger les statistiques", e);
        }
    }

    // 🔄 Bouton "Actualiser"
    @FXML
    private void Actualiser(ActionEvent event) {
        chargerStatistiquesEtGraphique();
        
        // 🔵 AJOUT : Recharger aussi le graphique catégorie
        chargerGraphiqueCategorie();
    }

    // 📤 Bouton "Exporter" : exporte les données du graphique vers un fichier CSV
    @FXML
    private void Exporter(ActionEvent event) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Exporter les statistiques");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier CSV", "*.csv"));
            Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
            java.io.File file = fileChooser.showSaveDialog(stage);

            if (file != null) {
                try (FileWriter writer = new FileWriter(file)) {
                    writer.write("Mois,Nombre d'emprunts\n");

                    for (XYChart.Series<String, Number> serie : chartStats.getData()) {
                        for (XYChart.Data<String, Number> data : serie.getData()) {
                            writer.write(data.getXValue() + "," + data.getYValue() + "\n");
                        }
                    }

                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Exportation réussie");
                    alert.setHeaderText("Les statistiques ont été exportées avec succès !");
                    alert.setContentText("Fichier enregistré : " + file.getAbsolutePath());
                    alert.showAndWait();
                }
            }
        } catch (Exception e) {
            afficherErreur("Erreur d’exportation", "Impossible d’exporter les statistiques", e);
        }
    }

    // 🧭 Retour vers le tableau de bord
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

    // 🔔 Gestion d’erreurs centralisée
    private void afficherErreur(String titre, String message, Exception e) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(titre);
        a.setHeaderText(message);
        a.setContentText(e.getMessage());
        a.showAndWait();
    }
}
