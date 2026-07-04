package modele;

public class Ouvrage {
    private int numero;
    private String titreLivre;
    private String auteur;
    private String edition;
    private String categorie;
    private int nbreExemplaire;

    // === Constructeurs ===
    public Ouvrage() {}

    public Ouvrage(int numero, String titreLivre, String auteur, String edition, String categorie, int nbreExemplaire) {
        this.numero = numero;
        this.titreLivre = titreLivre;
        this.auteur = auteur;
        this.edition = edition;
        this.categorie = categorie;
        this.nbreExemplaire = nbreExemplaire;
    }

    // === Getters et Setters ===
    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String getTitreLivre() {
        return titreLivre;
    }

    public void setTitreLivre(String titreLivre) {
        this.titreLivre = titreLivre;
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    public String getEdition() {
        return edition;
    }

    public void setEdition(String edition) {
        this.edition = edition;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public int getNbreExemplaire() {
        return nbreExemplaire;
    }

    public void setNbreExemplaire(int nbreExemplaire) {
        this.nbreExemplaire = nbreExemplaire;
    }
}
