package modele;

public class Emprunt {

    private int idEmprunt;      // optionnel : identifiant interne
    private int nLecteur;
    private int matricule;
    private String titreDoc;
    private String nomLecteur;
    private String dateEmprunt;
    private String dateRetour;

    // --- Constructeurs ---
    public Emprunt() {}

    public Emprunt(int nLecteur, int matricule, String titreDoc, String nomLecteur, String dateEmprunt, String dateRetour) {
        this.nLecteur = nLecteur;
        this.matricule = matricule;
        this.titreDoc = titreDoc;
        this.nomLecteur = nomLecteur;
        this.dateEmprunt = dateEmprunt;
        this.dateRetour = dateRetour;
    }

    public Emprunt(int idEmprunt, int nLecteur, int matricule, String titreDoc, String nomLecteur, String dateEmprunt, String dateRetour) {
        this.idEmprunt = idEmprunt;
        this.nLecteur = nLecteur;
        this.matricule = matricule;
        this.titreDoc = titreDoc;
        this.nomLecteur = nomLecteur;
        this.dateEmprunt = dateEmprunt;
        this.dateRetour = dateRetour;
    }

    // --- Getters & Setters ---
    public int getIdEmprunt() {
        return idEmprunt;
    }

    public void setIdEmprunt(int idEmprunt) {
        this.idEmprunt = idEmprunt;
    }

    public int getNLecteur() {
        return nLecteur;
    }

    public void setnLecteur(int nLecteur) {
        this.nLecteur = nLecteur;
    }

    public int getMatricule() {
        return matricule;
    }

    public void setMatricule(int matricule) {
        this.matricule = matricule;
    }

    public String getTitreDoc() {
        return titreDoc;
    }

    public void setTitreDoc(String titreDoc) {
        this.titreDoc = titreDoc;
    }

    public String getNomLecteur() {
        return nomLecteur;
    }

    public void setNomLecteur(String nomLecteur) {
        this.nomLecteur = nomLecteur;
    }

    public String getDateEmprunt() {
        return dateEmprunt;
    }

    public void setDateEmprunt(String dateEmprunt) {
        this.dateEmprunt = dateEmprunt;
    }

    public String getDateRetour() {
        return dateRetour;
    }

    public void setDateRetour(String dateRetour) {
        this.dateRetour = dateRetour;
    }
}
