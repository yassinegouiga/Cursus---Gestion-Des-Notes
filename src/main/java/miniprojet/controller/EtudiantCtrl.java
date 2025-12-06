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

    // --- 1. Éléments de l'interface (Liés au FXML) ---
    @FXML private TextField txtRecherche;
    @FXML private TableView<Etudiant> tableEtudiants;
    @FXML private TableColumn<Etudiant, Integer> colId;
    @FXML private TableColumn<Etudiant, String> colCne;
    @FXML private TableColumn<Etudiant, String> colNom;
    @FXML private TableColumn<Etudiant, String> colPrenom;
    @FXML private TableColumn<Etudiant, LocalDate> colDate;

    // --- 2. Données et DAO ---
    private EtudiantDAO etudiantDAO = new EtudiantDAO();
    private ObservableList<Etudiant> masterData = FXCollections.observableArrayList();

    // --- 3. Initialisation (Démarrage) ---
    @FXML
    public void initialize() {
        // A. Configurer les colonnes
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCne.setCellValueFactory(new PropertyValueFactory<>("cne"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateNaissance"));

        // B. Charger les données depuis la BDD
        chargerDonnees();

        // C. Configurer la barre de recherche
        setupRecherche();
    }

    private void chargerDonnees() {
        masterData.clear();
        masterData.addAll(etudiantDAO.getAllEtudiants());
        tableEtudiants.setItems(masterData);
    }

    // --- 4. Gestion de la Recherche Dynamique ---
    private void setupRecherche() {
        // 1. Envelopper la liste dans une FilteredList
        FilteredList<Etudiant> filteredData = new FilteredList<>(masterData, p -> true);

        // 2. Écouter les changements dans le champ de texte
        txtRecherche.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(etudiant -> {
                // Si la recherche est vide, on affiche tout
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                // On compare (en minuscules pour ignorer la casse)
                String lowerCaseFilter = newValue.toLowerCase();

                if (etudiant.getNom().toLowerCase().contains(lowerCaseFilter)) return true;
                else if (etudiant.getPrenom().toLowerCase().contains(lowerCaseFilter)) return true;
                else if (etudiant.getCne().toLowerCase().contains(lowerCaseFilter)) return true;
                return false; // Pas de correspondance
            });
        });

        // 3. Envelopper dans une SortedList (pour pouvoir trier en cliquant sur les colonnes)
        SortedList<Etudiant> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tableEtudiants.comparatorProperty());

        // 4. Mettre la liste triée et filtrée dans le tableau
        tableEtudiants.setItems(sortedData);
    }

    // --- 5. Actions des Boutons ---

    @FXML
    public void onBtnAjouterClick() {
        // Ouvre le formulaire en mode "Création" (null)
        afficherFormulaire(null);
    }

    @FXML
    public void onBtnModifierClick() {
        Etudiant selected = tableEtudiants.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alerte("Erreur", "Veuillez sélectionner un étudiant à modifier.");
            return;
        }
        // Ouvre le formulaire en mode "Édition"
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
            chargerDonnees(); // Rafraîchir
        }
    }

    // --- 6. Le Formulaire (Boîte de Dialogue) ---
    private void afficherFormulaire(Etudiant etudiantExistant) {
        Dialog<Etudiant> dialog = new Dialog<>();
        dialog.setTitle(etudiantExistant == null ? "Nouvel Étudiant" : "Modifier Étudiant");
        dialog.setHeaderText("Saisissez les informations de l'étudiant");

        // Boutons OK / Annuler
        ButtonType btnValiderType = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnValiderType, ButtonType.CANCEL);

        // Champs du formulaire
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

        // Pré-remplir si modification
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

        // Conversion du résultat quand on clique sur Valider
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnValiderType) {
                // Vérification basique
                if(txtNom.getText().isEmpty() || datePick.getValue() == null) return null;

                if (etudiantExistant == null) {
                    // Mode Création
                    return new Etudiant(0, txtNom.getText(), txtPrenom.getText(), txtCne.getText(), datePick.getValue());
                } else {
                    // Mode Modification (on garde l'ID)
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
            chargerDonnees(); // Recharger le tableau
            setupRecherche(); // Réappliquer le filtre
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