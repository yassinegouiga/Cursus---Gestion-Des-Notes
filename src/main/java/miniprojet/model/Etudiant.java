package miniprojet.model;

import java.time.LocalDate;

public class Etudiant {
    private int id;
    private String nom;
    private String prenom;
    private String cne;
    private LocalDate dateNaissance; // New Field

    // Updated Constructor
    public Etudiant(int id, String nom, String prenom, String cne, LocalDate dateNaissance) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.cne = cne;
        this.dateNaissance = dateNaissance;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getCne() { return cne; }
    public void setCne(String cne) { this.cne = cne; }

    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }
}