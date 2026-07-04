package modele;

public class Parametre {
    private int id;
    private String nom;
    private String prenom;
    private String nomUtilisateur;
    private String motDePasse;
    private String role;
    private boolean admin;
    private boolean bibliothecaire;
    private boolean accueil;
    private boolean adherant;
    private boolean emprunter;
    private boolean ouvrage;
    private boolean parametre;
    private boolean statistique;

    public Parametre() {}

    public Parametre(int id, String nom, String prenom, String nomUtilisateur, String motDePasse, String role) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    // --- Getters & Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }

    public boolean isBibliothecaire() { return bibliothecaire; }
    public void setBibliothecaire(boolean bibliothecaire) { this.bibliothecaire = bibliothecaire; }

    public boolean isAccueil() { return accueil; }
    public void setAccueil(boolean accueil) { this.accueil = accueil; }

    public boolean isAdherant() { return adherant; }
    public void setAdherant(boolean adherant) { this.adherant = adherant; }

    public boolean isEmprunter() { return emprunter; }
    public void setEmprunter(boolean emprunter) { this.emprunter = emprunter; }

    public boolean isOuvrage() { return ouvrage; }
    public void setOuvrage(boolean ouvrage) { this.ouvrage = ouvrage; }

    public boolean isParametre() { return parametre; }
    public void setParametre(boolean parametre) { this.parametre = parametre; }

    public boolean isStatistique() { return statistique; }
    public void setStatistique(boolean statistique) { this.statistique = statistique; }
}
