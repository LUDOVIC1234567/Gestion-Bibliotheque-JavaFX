package modele;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class Usager {

    // --- Déclaration des propriétés ---
    private SimpleIntegerProperty matricule;
    private SimpleStringProperty nom;
    private SimpleStringProperty prenom;
    private SimpleStringProperty genre;
    private SimpleStringProperty dateNaiss;
    private SimpleStringProperty niveau;
    private SimpleStringProperty filiere;
    private SimpleStringProperty anneeUniversitaire;
    private SimpleStringProperty departement;
    private SimpleStringProperty telephone;
    private SimpleStringProperty type;

    // --- Constructeur vide ---
    public Usager() {
        this.matricule = new SimpleIntegerProperty();
        this.nom = new SimpleStringProperty();
        this.prenom = new SimpleStringProperty();
        this.genre = new SimpleStringProperty();
        this.dateNaiss = new SimpleStringProperty();
        this.niveau = new SimpleStringProperty();
        this.filiere = new SimpleStringProperty();
        this.anneeUniversitaire = new SimpleStringProperty();
        this.departement = new SimpleStringProperty();
        this.telephone = new SimpleStringProperty();
        this.type = new SimpleStringProperty();
    }

    // --- Constructeur pour ajout (sans matricule, généré par la BDD) ---
    public Usager(String nom, String prenom, String genre, String dateNaiss,
                  String niveau, String filiere, String anneeUniversitaire,
                  String departement, String telephone, String type) {

        this();
        this.nom.set(nom);
        this.prenom.set(prenom);
        this.genre.set(genre);
        this.dateNaiss.set(dateNaiss);
        this.niveau.set(niveau);
        this.filiere.set(filiere);
        this.anneeUniversitaire.set(anneeUniversitaire);
        this.departement.set(departement);
        this.telephone.set(telephone);
        this.type.set(type);
    }

    // --- Constructeur complet (lecture depuis la BDD) ---
    public Usager(int matricule, String nom, String prenom, String genre, String dateNaiss,
                  String niveau, String filiere, String anneeUniversitaire,
                  String departement, String telephone, String type) {

        this(nom, prenom, genre, dateNaiss, niveau, filiere, anneeUniversitaire, departement, telephone, type);
        this.matricule.set(matricule);
    }

    // --- Getters, Setters, Properties ---

    public int getMatricule() { return matricule.get(); }
    public void setMatricule(int matricule) { this.matricule.set(matricule); }
    public SimpleIntegerProperty matriculeProperty() { return matricule; }

    public String getNom() { return nom.get(); }
    public void setNom(String nom) { this.nom.set(nom); }
    public SimpleStringProperty nomProperty() { return nom; }

    public String getPrenom() { return prenom.get(); }
    public void setPrenom(String prenom) { this.prenom.set(prenom); }
    public SimpleStringProperty prenomProperty() { return prenom; }

    public String getGenre() { return genre.get(); }
    public void setGenre(String genre) { this.genre.set(genre); }
    public SimpleStringProperty genreProperty() { return genre; }

    public String getDateNaiss() { return dateNaiss.get(); }
    public void setDateNaiss(String dateNaiss) { this.dateNaiss.set(dateNaiss); }
    public SimpleStringProperty dateNaissProperty() { return dateNaiss; }

    public String getNiveau() { return niveau.get(); }
    public void setNiveau(String niveau) { this.niveau.set(niveau); }
    public SimpleStringProperty niveauProperty() { return niveau; }

    public String getFiliere() { return filiere.get(); }
    public void setFiliere(String filiere) { this.filiere.set(filiere); }
    public SimpleStringProperty filiereProperty() { return filiere; }

    public String getAnneeUniversitaire() { return anneeUniversitaire.get(); }
    public void setAnneeUniversitaire(String anneeUniversitaire) { this.anneeUniversitaire.set(anneeUniversitaire); }
    public SimpleStringProperty anneeUniversitaireProperty() { return anneeUniversitaire; }

    public String getDepartement() { return departement.get(); }
    public void setDepartement(String departement) { this.departement.set(departement); }
    public SimpleStringProperty departementProperty() { return departement; }

    public String getTelephone() { return telephone.get(); }
    public void setTelephone(String telephone) { this.telephone.set(telephone); }
    public SimpleStringProperty telephoneProperty() { return telephone; }

    public String getType() { return type.get(); }
    public void setType(String type) { this.type.set(type); }
    public SimpleStringProperty typeProperty() { return type; }

    // --- Redéfinition de toString() ---
    @Override
    public String toString() {
        return "Usager{" +
                "matricule=" + getMatricule() +
                ", nom='" + getNom() + '\'' +
                ", prenom='" + getPrenom() + '\'' +
                ", genre='" + getGenre() + '\'' +
                ", dateNaiss='" + getDateNaiss() + '\'' +
                ", niveau='" + getNiveau() + '\'' +
                ", filiere='" + getFiliere() + '\'' +
                ", anneeUniversitaire='" + getAnneeUniversitaire() + '\'' +
                ", departement='" + getDepartement() + '\'' +
                ", telephone='" + getTelephone() + '\'' +
                ", type='" + getType() + '\'' +
                '}';
    }
}
