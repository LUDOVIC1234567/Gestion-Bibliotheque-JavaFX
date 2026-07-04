package application;

import dao.PointageDao;
import dao.UsagerDao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import modele.Parametre;
import modele.Pointage;
import modele.Usager;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class PointageController implements Initializable {

    // === Champs FXML ===
    @FXML private ComboBox<Usager> cmbNom;     // 🟡 MODIF : String → Usager
    @FXML private TextField txtHeureEntree;
    @FXML private TextField txtHeureSortie;
    @FXML private TextField txtRecherche;

    @FXML private TableView<Pointage> tablePointage;
    @FXML private TableColumn<Pointage, Integer> colId, colMatricule;
    @FXML private TableColumn<Pointage, String> colNom, colPrenom, colFiliere, colNiveau, colTel, colType;
    @FXML private TableColumn<Pointage, LocalDate> colDate;
    @FXML private TableColumn<Pointage, LocalTime> colEntree, colSortie;

    @FXML private Button btnActualiser, btnSortie, btnAnnuler, btnExporter;

    private Parametre utilisateurConnecte;

    public void setUtilisateurConnecte(Parametre utilisateur) {
        this.utilisateurConnecte = utilisateur;
    }

    private ObservableList<Pointage> masterData = FXCollections.observableArrayList();
    private final UsagerDao usagerDao = new UsagerDao();
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    private Pointage selected;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Table columns mapping
        colId.setCellValueFactory(new PropertyValueFactory<>("idPointage"));
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colFiliere.setCellValueFactory(new PropertyValueFactory<>("filiere"));
        colNiveau.setCellValueFactory(new PropertyValueFactory<>("niveau"));
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateJour"));
        colEntree.setCellValueFactory(new PropertyValueFactory<>("heureEntree"));
        colSortie.setCellValueFactory(new PropertyValueFactory<>("heureSortie"));

        // ================================================
        // 🔵 AJOUT : charger des objets Usager dans le ComboBox
        // ================================================
        List<Usager> usagers = usagerDao.getAllUsagers();
        cmbNom.setItems(FXCollections.observableArrayList(usagers));

        // 🔵 AJOUT : afficher Nom + Prénom au lieu de toString()
        cmbNom.setConverter(new javafx.util.StringConverter<Usager>() {
            @Override
            public String toString(Usager u) {
                return (u == null) ? "" : u.getNom() + " " + u.getPrenom();
            }
            @Override
            public Usager fromString(String s) { return null; }
        });

        // 🔵 AJOUT : heure entrée auto
        cmbNom.setOnAction(e -> txtHeureEntree.setText(LocalTime.now().format(timeFormatter)));

        // Sélection table
        tablePointage.getSelectionModel().selectedItemProperty().addListener((obs, oldv, newv) -> {
            selected = newv;
            if (newv != null) {

                // 🔵 AJOUT : retrouver l’usager correspondant dans la liste
                Usager u = usagers.stream()
                        .filter(x -> x.getNom().equals(newv.getNom()) && x.getPrenom().equals(newv.getPrenom()))
                        .findFirst().orElse(null);

                cmbNom.setValue(u);

                txtHeureEntree.setText(newv.getHeureEntree() == null ? "" : newv.getHeureEntree().toString());
                txtHeureSortie.setText(newv.getHeureSortie() == null ? "" : newv.getHeureSortie().toString());
            }
        });

        rafraichirTable();
    }

    // =====================================================
    //             ACTION ENREGISTRER ENTREE
    // =====================================================
    @FXML
    private void EnregistrerEntree() {

        // 🔵 AJOUT : récupérer directement l’objet Usager
        Usager u = cmbNom.getValue();
        if (u == null) {
            showError("Erreur", "Sélectionnez un usager.");
            return;
        }

        try {
            Pointage p = new Pointage(
                    0,
                    u.getMatricule(),
                    u.getNom(),
                    u.getPrenom(),
                    u.getFiliere(),
                    u.getNiveau(),
                    u.getType(),
                    u.getTelephone(),
                    LocalDate.now(),
                    LocalTime.now(),
                    null
            );

            PointageDao.enregistrerEntree(p);
            showInfo("OK", "Entrée enregistrée !");
            rafraichirTable();
            Annuler();

        } catch (Exception e) {
            showError("Erreur", e.getMessage());
        }
    }

    // =====================================================
    //             ACTION ENREGISTRER SORTIE
    // =====================================================
    @FXML
    private void Sortie() {
        if (selected == null) {
            showError("Erreur", "Sélectionnez une ligne.");
            return;
        }

        LocalTime sortie = LocalTime.now();

        try {
            PointageDao.enregistrerSortie(selected.getIdPointage(), java.sql.Time.valueOf(sortie));
            showInfo("OK", "Sortie enregistrée !");
            rafraichirTable();
            Annuler();

        } catch (Exception e) {
            showError("Erreur", "Impossible d’enregistrer la sortie.");
        }
    }

    // =====================================================
    //                         ANNULER
    // =====================================================
    @FXML
    private void Annuler() {
        cmbNom.setValue(null);
        txtHeureEntree.clear();
        txtHeureSortie.clear();
        tablePointage.getSelectionModel().clearSelection();
        selected = null;
    }

    // =====================================================
    //                         ACTUALISER
    // =====================================================
    @FXML
    private void Actualiser() { rafraichirTable(); }

    // =====================================================
    //                         EXPORT CSV
    // =====================================================
    @FXML
    private void Exporter() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Exporter CSV");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));

        File file = fc.showSaveDialog(null);
        if (file == null) return;

        try (PrintWriter pw = new PrintWriter(file, "UTF-8")) {
            pw.println("ID;Matricule;Nom;Prenom;Filiere;Niveau;Telephone;Type;Date;Entree;Sortie");

            for (Pointage p : tablePointage.getItems()) {
                pw.println(String.join(";",
                        "" + p.getIdPointage(),
                        "" + p.getMatricule(),
                        p.getNom(),
                        p.getPrenom(),
                        p.getFiliere(),
                        p.getNiveau(),
                        p.getTelephone(),
                        p.getType(),
                        p.getDateJour().toString(),
                        p.getHeureEntree() == null ? "" : p.getHeureEntree().toString(),
                        p.getHeureSortie() == null ? "" : p.getHeureSortie().toString()
                ));
            }

            showInfo("Export", "Export CSV réussi !");
        }
        catch (Exception e) {
            showError("Erreur", e.getMessage());
        }
    }

    // =====================================================
    //       RECHERCHE DYNAMIQUE + RAFRAICHISSEMENT
    // =====================================================
    private void rafraichirTable() {
        masterData = PointageDao.listePointages();

        FilteredList<Pointage> filtered = new FilteredList<>(masterData, p -> true);

        txtRecherche.textProperty().addListener((obs, oldV, newV) -> {
            filtered.setPredicate(p ->
                    p.getNom().toLowerCase().contains(newV.toLowerCase()) ||
                    p.getPrenom().toLowerCase().contains(newV.toLowerCase()) ||
                    p.getFiliere().toLowerCase().contains(newV.toLowerCase())
            );
        });

        SortedList<Pointage> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(tablePointage.comparatorProperty());

        tablePointage.setItems(sorted);
    }

    // =====================================================
    //                    UTILITAIRES
    // =====================================================
    private void showInfo(String t, String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK);
        a.setTitle(t); a.showAndWait();
    }

    private void showError(String t, String m) {
        Alert a = new Alert(Alert.AlertType.ERROR, m, ButtonType.OK);
        a.setTitle(t); a.showAndWait();
    }

    public void Retour(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/Adherant.fxml"));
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
