package miniprojet.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import miniprojet.bd.ModuleDAO;
import miniprojet.bd.NoteDAO;
import miniprojet.model.Module;
import miniprojet.model.Note;

public class NoteCtrl {

    // --- 1. FXML Elements ---
    @FXML private ComboBox<Module> comboModule;

    @FXML private TableView<Note> tableNotes;
    @FXML private TableColumn<Note, String> colCne;     // <--- New Column
    @FXML private TableColumn<Note, String> colNom;
    @FXML private TableColumn<Note, String> colPrenom;
    @FXML private TableColumn<Note, Double> colCC;
    @FXML private TableColumn<Note, Double> colTP;
    @FXML private TableColumn<Note, Double> colExam;
    @FXML private TableColumn<Note, Double> colMoyenne;

    @FXML private Label lblEtudiant;
    @FXML private TextField txtCC;
    @FXML private TextField txtTP;
    @FXML private TextField txtExam;

    // --- 2. Data Access Objects ---
    private ModuleDAO moduleDAO = new ModuleDAO();
    private NoteDAO noteDAO = new NoteDAO();

    private ObservableList<Note> listeNotes = FXCollections.observableArrayList();
    private Note noteSelectionnee = null;

    // --- 3. Initialization ---
    @FXML
    public void initialize() {
        // Configure columns to match Note.java getters
        colCne.setCellValueFactory(new PropertyValueFactory<>("cneEtudiant")); // Matches getCneEtudiant()
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomEtudiant"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("nomEtudiant")); // Or separate if you splitted name/surname

        colCC.setCellValueFactory(new PropertyValueFactory<>("noteCC"));
        colTP.setCellValueFactory(new PropertyValueFactory<>("noteTP"));
        colExam.setCellValueFactory(new PropertyValueFactory<>("noteExam"));
        colMoyenne.setCellValueFactory(new PropertyValueFactory<>("moyenneModule"));

        // Populate Module Dropdown
        comboModule.getItems().addAll(moduleDAO.getAllModules());
    }

    // --- 4. Actions ---

    @FXML
    public void onModuleSelect() {
        Module m = comboModule.getValue();
        if (m != null) {
            chargerTableau(m.getId());
        }
    }

    private void chargerTableau(int moduleId) {
        listeNotes.clear();
        // Uses the DAO method that does the LEFT JOIN
        listeNotes.addAll(noteDAO.getNotesForGrille(moduleId));
        tableNotes.setItems(listeNotes);
    }

    @FXML
    public void onTableClick() {
        noteSelectionnee = tableNotes.getSelectionModel().getSelectedItem();

        if (noteSelectionnee != null) {
            // Show name in the sidebar
            lblEtudiant.setText(noteSelectionnee.getNomEtudiant());

            // Fill inputs (default to 0.0 if empty)
            txtCC.setText(String.valueOf(noteSelectionnee.getNoteCC()));
            txtTP.setText(String.valueOf(noteSelectionnee.getNoteTP()));
            txtExam.setText(String.valueOf(noteSelectionnee.getNoteExam()));
        }
    }

    @FXML
    public void onBtnEnregistrerClick() {
        if (noteSelectionnee == null) {
            alerte("Erreur", "Veuillez sélectionner un étudiant dans la liste.");
            return;
        }

        try {
            // 1. Get values from TextFields
            double cc = Double.parseDouble(txtCC.getText());
            double tp = Double.parseDouble(txtTP.getText());
            double exam = Double.parseDouble(txtExam.getText());

            // Check range 0-20
            if (cc < 0 || cc > 20 || tp < 0 || tp > 20 || exam < 0 || exam > 20) {
                alerte("Attention", "Les notes doivent être comprises entre 0 et 20.");
                return;
            }

            // 2. Create updated Note object
            // THIS FIXES YOUR RED ERROR: We pass ALL arguments including the CNE
            Note noteAJour = new Note(
                    noteSelectionnee.getId(),        // Keep ID
                    noteSelectionnee.getEtudiantId(),
                    noteSelectionnee.getModuleId(),
                    cc, tp, exam,                    // New grades
                    0.0,                             // Moyenne (recalculated below)
                    noteSelectionnee.getNomEtudiant(),
                    "",                              // Module Name (optional here)
                    noteSelectionnee.getCneEtudiant() // <--- PASSING THE CNE
            );

            noteAJour.calculerMoyenne(); // Recalculate average immediately

            // 3. Save to DB
            noteDAO.saveOrUpdate(noteAJour);

            // 4. Refresh Table
            Module m = comboModule.getValue();
            chargerTableau(m.getId());

            // Clear inputs
            lblEtudiant.setText("Saved!");

        } catch (NumberFormatException e) {
            alerte("Erreur de format", "Veuillez entrer des chiffres valides (ex: 14.5).");
        }
    }

    private void alerte(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}