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

    @FXML private ComboBox<Module> comboModule;

    @FXML private TableView<Note> tableNotes;
    @FXML private TableColumn<Note, String> colCne;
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

    private ModuleDAO moduleDAO = new ModuleDAO();
    private NoteDAO noteDAO = new NoteDAO();

    private ObservableList<Note> listeNotes = FXCollections.observableArrayList();
    private Note noteSelectionnee = null;

    @FXML
    public void initialize() {
        colCne.setCellValueFactory(new PropertyValueFactory<>("cneEtudiant"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomEtudiant"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("nomEtudiant"));

        colCC.setCellValueFactory(new PropertyValueFactory<>("noteCC"));
        colTP.setCellValueFactory(new PropertyValueFactory<>("noteTP"));
        colExam.setCellValueFactory(new PropertyValueFactory<>("noteExam"));
        colMoyenne.setCellValueFactory(new PropertyValueFactory<>("moyenneModule"));

        comboModule.getItems().addAll(moduleDAO.getAllModules());
    }

    @FXML
    public void onModuleSelect() {
        Module m = comboModule.getValue();
        if (m != null) {
            chargerTableau(m.getId());
        }
    }

    private void chargerTableau(int moduleId) {
        listeNotes.clear();
        listeNotes.addAll(noteDAO.getNotesForGrille(moduleId));
        tableNotes.setItems(listeNotes);
    }

    @FXML
    public void onTableClick() {
        noteSelectionnee = tableNotes.getSelectionModel().getSelectedItem();

        if (noteSelectionnee != null) {
            lblEtudiant.setText(noteSelectionnee.getNomEtudiant());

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
            double cc = Double.parseDouble(txtCC.getText());
            double tp = Double.parseDouble(txtTP.getText());
            double exam = Double.parseDouble(txtExam.getText());

            if (cc < 0 || cc > 20 || tp < 0 || tp > 20 || exam < 0 || exam > 20) {
                alerte("Attention", "Les notes doivent être comprises entre 0 et 20.");
                return;
            }

            Note noteAJour = new Note(
                    noteSelectionnee.getId(),
                    noteSelectionnee.getEtudiantId(),
                    noteSelectionnee.getModuleId(),
                    cc, tp, exam,
                    0.0,
                    noteSelectionnee.getNomEtudiant(),
                    "",
                    noteSelectionnee.getCneEtudiant()
            );

            noteAJour.calculerMoyenne();

            noteDAO.saveOrUpdate(noteAJour);

            Module m = comboModule.getValue();
            chargerTableau(m.getId());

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