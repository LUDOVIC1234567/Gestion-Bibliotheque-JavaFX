package modele;

import java.time.LocalDate;
import java.time.LocalTime;

public class Pointage {

    private int idPointage;
    private int matricule;
    private String nom, prenom, filiere, niveau, type, telephone;
    private LocalDate dateJour;
    private LocalTime heureEntree, heureSortie;

    // Constructeur jointure
    public Pointage(int idPointage, int matricule, String nom, String prenom,
                    String filiere, String niveau, String type, String telephone,
                    LocalDate dateJour, LocalTime entree, LocalTime sortie) {

        this.idPointage = idPointage;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.filiere = filiere;
        this.niveau = niveau;
        this.type = type;
        this.telephone = telephone;
        this.dateJour = dateJour;
        this.heureEntree = entree;
        this.heureSortie = sortie;
    }

    // Constructeur pour ENTRÉE uniquement
    public Pointage(int matricule, String nom, String prenom, String filiere,
                    String niveau, String type, String telephone,
                    LocalDate dateJour, LocalTime entree, LocalTime sortie) {

        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.filiere = filiere;
        this.niveau = niveau;
        this.type = type;
        this.telephone = telephone;
        this.dateJour = dateJour;
        this.heureEntree = entree;
        this.heureSortie = sortie;
    }

    // Getters & Setters
    public int getIdPointage() { return idPointage; }
    public int getMatricule() { return matricule; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getFiliere() { return filiere; }
    public String getNiveau() { return niveau; }
    public String getType() { return type; }
    public String getTelephone() { return telephone; }
    public LocalDate getDateJour() { return dateJour; }
    public LocalTime getHeureEntree() { return heureEntree; }
    public LocalTime getHeureSortie() { return heureSortie; }
}
