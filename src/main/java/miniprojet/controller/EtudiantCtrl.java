package miniprojet.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import miniprojet.bd.EtudiantDAO;
import miniprojet.model.Etudiant;

import java.time.LocalDate;
import java.util.Optional;

public class EtudiantCtrl {

    @FXML private TextField txtRecherche;
    @FXML private TableView<Etudiant> tableEtudiants;
    @FXML private TableColumn<Etudiant, Integer> colId;
    @FXML private TableColumn<Etudiant, String> colCne;
    @FXML private TableColumn<Etudiant, String> colNom;
    @FXML private TableColumn<Etudiant, String> colPrenom;
    @FXML private TableColumn<Etudiant, LocalDate> colDate;

    private EtudiantDAO etudiantDAO = new EtudiantDAO();
    private ObservableList<Etudiant> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCne.setCellValueFactory(new PropertyValueFactory<>("cne"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateNaissance"));

        chargerDonnees();

        setupRecherche();
    }

    private void chargerDonnees() {
        masterData.clear();
        masterData.addAll(etudiantDAO.getAllEtudiants());
        tableEtudiants.setItems(masterData);
    }

    private void setupRecherche() {
        FilteredList<Etudiant> filteredData = new FilteredList<>(masterData, p -> true);

        txtRecherche.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(etudiant -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (etudiant.getNom().toLowerCase().contains(lowerCaseFilter)) return true;
                else if (etudiant.getPrenom().toLowerCase().contains(lowerCaseFilter)) return true;
                else if (etudiant.getCne().toLowerCase().contains(lowerCaseFilter)) return true;
                return false;
            });
        });

        SortedList<Etudiant> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tableEtudiants.comparatorProperty());

        tableEtudiants.setItems(sortedData);
    }

    @FXML
    public void onBtnAjouterClick() {
        afficherFormulaire(null);
    }

    @FXML
    public void onBtnModifierClick() {
        Etudiant selected = tableEtudiants.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alerte("Erreur", "Veuillez sélectionner un étudiant à modifier.");
            return;
        }
        afficherFormulaire(selected);
    }

    @FXML
    public void onBtnSupprimerClick() {
        Etudiant selected = tableEtudiants.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alerte("Erreur", "Veuillez sélectionner un étudiant à supprimer.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer l'étudiant ?");
        alert.setContentText("Êtes-vous sûr de vouloir supprimer " + selected.getNom() + " ?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            etudiantDAO.deleteEtudiant(selected.getId());
            chargerDonnees();
        }
    }

    private void afficherFormulaire(Etudiant etudiantExistant) {
        Dialog<Etudiant> dialog = new Dialog<>();
        dialog.setTitle(etudiantExistant == null ? "Nouvel Étudiant" : "Modifier Étudiant");
        dialog.setHeaderText("Saisissez les informations de l'étudiant");

        ButtonType btnValiderType = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValiderType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField txtCne = new TextField();
        txtCne.setPromptText("CNE");
        TextField txtNom = new TextField();
        txtNom.setPromptText("Nom");
        TextField txtPrenom = new TextField();
        txtPrenom.setPromptText("Prénom");
        DatePicker datePick = new DatePicker();

        if (etudiantExistant != null) {
            txtCne.setText(etudiantExistant.getCne());
            txtNom.setText(etudiantExistant.getNom());
            txtPrenom.setText(etudiantExistant.getPrenom());
            datePick.setValue(etudiantExistant.getDateNaissance());
        }

        grid.add(new Label("CNE:"), 0, 0);
        grid.add(txtCne, 1, 0);
        grid.add(new Label("Nom:"), 0, 1);
        grid.add(txtNom, 1, 1);
        grid.add(new Label("Prénom:"), 0, 2);
        grid.add(txtPrenom, 1, 2);
        grid.add(new Label("Date Naissance:"), 0, 3);
        grid.add(datePick, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnValiderType) {
                if(txtNom.getText().isEmpty() || datePick.getValue() == null) return null;

                if (etudiantExistant == null) {
                    return new Etudiant(0, txtNom.getText(), txtPrenom.getText(), txtCne.getText(), datePick.getValue());
                } else {
                    etudiantExistant.setCne(txtCne.getText());
                    etudiantExistant.setNom(txtNom.getText());
                    etudiantExistant.setPrenom(txtPrenom.getText());
                    etudiantExistant.setDateNaissance(datePick.getValue());
                    return etudiantExistant;
                }
            }
            return null;
        });

        Optional<Etudiant> result = dialog.showAndWait();

        result.ifPresent(etudiant -> {
            if (etudiantExistant == null) {
                etudiantDAO.addEtudiant(etudiant);
            } else {
                etudiantDAO.updateEtudiant(etudiant);
            }
            chargerDonnees();
            setupRecherche();
        });
    }

    private void alerte(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}