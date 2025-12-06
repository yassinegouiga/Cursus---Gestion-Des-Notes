package miniprojet.model;

import java.util.HashMap;
import java.util.Map;

public class BilanEtudiant {
    private int id;
    private String cne;
    private String nom;
    private String prenom;


    private Map<String, Double> notes = new HashMap<>();
    private Map<String, Double> coefficients = new HashMap<>();


    private double moyenneGenerale;
    private String mention;
    private String resultat;

    public BilanEtudiant(int id, String cne, String nom, String prenom) {
        this.id = id;
        this.cne = cne;
        this.nom = nom;
        this.prenom = prenom;
    }


    public void ajouterNoteModule(String nomModule, double note, double coeff) {
        this.notes.put(nomModule, note);
        this.coefficients.put(nomModule, coeff);
    }


    public void calculerMoyenneGeneraleEtMention() {
        double sommeNotesPonderees = 0;
        double sommeCoeffs = 0;


        for (String module : notes.keySet()) {
            double note = notes.get(module);
            double coeff = coefficients.get(module);

            sommeNotesPonderees += note * coeff;
            sommeCoeffs += coeff;
        }


        if (sommeCoeffs > 0) {
            this.moyenneGenerale = sommeNotesPonderees / sommeCoeffs;

            this.moyenneGenerale = Math.round(this.moyenneGenerale * 100.0) / 100.0;
        } else {
            this.moyenneGenerale = 0.0;
        }

        determinerMention();
    }

    private void determinerMention() {
        if (moyenneGenerale < 10) {
            mention = "Ajourné";
            resultat = "Non Admis";
        } else {
            resultat = "Admis";
            if (moyenneGenerale < 12) mention = "Passable";
            else if (moyenneGenerale < 14) mention = "Assez Bien";
            else if (moyenneGenerale < 16) mention = "Bien";
            else mention = "Très Bien";
        }
    }
    public Double getNoteByModule(String nomModule) {
        return notes.getOrDefault(nomModule, 0.0);
    }

    public int getId() { return id; }
    public String getCne() { return cne; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }

    public double getMoyenneGenerale() { return moyenneGenerale; }
    public String getMention() { return mention; }
    public String getResultat() { return resultat; }
}