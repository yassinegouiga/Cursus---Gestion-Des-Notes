package miniprojet.model;

public class Note {
    private int id;
    private int etudiantId;
    private int moduleId;
    private double noteCC;
    private double noteTP;
    private double noteExam;
    private double moyenneModule;


    private String nomEtudiant;
    private String nomModule;
    private String cneEtudiant;

    public Note(int id, int etudiantId, int moduleId, double noteCC, double noteTP, double noteExam, double moyenneModule, String nomEtudiant, String nomModule, String cneEtudiant) {
        this.id = id;
        this.etudiantId = etudiantId;
        this.moduleId = moduleId;
        this.noteCC = noteCC;
        this.noteTP = noteTP;
        this.noteExam = noteExam;
        this.nomEtudiant = nomEtudiant;
        this.nomModule = nomModule;
        this.cneEtudiant = cneEtudiant; // <--- ADD THIS

        // CRITICAL: Ensure average is calculated if it comes as 0 from DB
        if (moyenneModule == 0) {
            calculerMoyenne();
        } else {
            this.moyenneModule = moyenneModule;
        }
    }

    public Note(int etudiantId, int moduleId, double noteCC, double noteTP, double noteExam) {
        this.etudiantId = etudiantId;
        this.moduleId = moduleId;
        this.noteCC = noteCC;
        this.noteTP = noteTP;
        this.noteExam = noteExam;
        this.calculerMoyenne();
    }

    public void calculerMoyenne() {
        this.moyenneModule = (this.noteCC * 0.25) + (this.noteTP * 0.25) + (this.noteExam * 0.50);
    }

    public int getId() { return id; }
    public int getEtudiantId() { return etudiantId; }
    public int getModuleId() { return moduleId; }
    public double getNoteCC() { return noteCC; }
    public double getNoteTP() { return noteTP; }
    public double getNoteExam() { return noteExam; }
    public String getCneEtudiant() { return cneEtudiant; }
    public double getMoyenneModule() { return moyenneModule; }

    // Getters pour l'affichage
    public String getNomEtudiant() { return nomEtudiant; }
    public String getNomModule() { return nomModule; }
}