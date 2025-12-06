package miniprojet.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import miniprojet.bd.ModuleDAO;
import miniprojet.model.Module;

import java.util.Optional;

public class ModuleCtrl {

    // --- 1. Éléments de l'interface (Liés au FXML) ---
    @FXML private TableView<Module> tableModules;
    @FXML private TableColumn<Module, Integer> colId;
    @FXML private TableColumn<Module, String> colNom;
    @FXML private TableColumn<Module, Integer> colCoeff;

    @FXML private TextField txtNom;
    @FXML private TextField txtCoeff;

    // --- 2. Données et DAO ---
    private ModuleDAO moduleDAO = new ModuleDAO();
    private ObservableList<Module> moduleList = FXCollections.observableArrayList();

    // Variable pour se souvenir quel module on est en train de modifier
    private Module moduleSelectionne = null;

    // --- 3. Initialisation ---
    @FXML
    public void initialize() {
        // Configuration des colonnes
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomModule"));
        colCoeff.setCellValueFactory(new PropertyValueFactory<>("coefficient"));

        // Chargement des données
        chargerDonnees();
    }

    private void chargerDonnees() {
        moduleList.clear();
        moduleList.addAll(moduleDAO.getAllModules());
        tableModules.setItems(moduleList);
    }

    // --- 4. Gestion du Clic sur le Tableau ---
    @FXML
    public void onTableClick() {
        // On récupère la ligne cliquée
        moduleSelectionne = tableModules.getSelectionModel().getSelectedItem();

        if (moduleSelectionne != null) {
            // On remplit le formulaire de droite avec les infos
            txtNom.setText(moduleSelectionne.getNomModule());
            txtCoeff.setText(String.valueOf(moduleSelectionne.getCoefficient()));
        }
    }

    // --- 5. Actions des Boutons ---

    @FXML
    public void onBtnAjouterClick() {
        if (!validerChamps()) return;

        String nom = txtNom.getText();
        int coeff = Integer.parseInt(txtCoeff.getText());

        // Création et sauvegarde
        Module m = new Module(nom, coeff);
        moduleDAO.addModule(m);

        // Rafraîchissement
        chargerDonnees();
        onBtnViderClick(); // On vide le formulaire après l'ajout
    }

    @FXML
    public void onBtnModifierClick() {
        if (moduleSelectionne == null) {
            alerte("Erreur", "Veuillez cliquer sur un module dans la liste pour le modifier.");
            return;
        }
        if (!validerChamps()) return;

        // Mise à jour de l'objet en mémoire
        moduleSelectionne.setNomModule(txtNom.getText());
        moduleSelectionne.setCoefficient(Integer.parseInt(txtCoeff.getText()));

        // Mise à jour en BDD
        moduleDAO.updateModule(moduleSelectionne);

        chargerDonnees();
        onBtnViderClick();
    }

    @FXML
    public void onBtnSupprimerClick() {
        if (moduleSelectionne == null) {
            alerte("Erreur", "Sélectionnez un module à supprimer.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Suppression");
        alert.setHeaderText("Supprimer ce module ?");
        alert.setContentText("Attention : Toutes les notes associées à ce module seront aussi supprimées !");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            moduleDAO.deleteModule(moduleSelectionne.getId());
            chargerDonnees();
            onBtnViderClick();
        }
    }

    @FXML
    public void onBtnViderClick() {
        txtNom.clear();
        txtCoeff.clear();
        moduleSelectionne = null; // On "oublie" la sélection
        tableModules.getSelectionModel().clearSelection(); // On désélectionne visuellement
    }

    // --- 6. Méthodes utilitaires ---

    private boolean validerChamps() {
        if (txtNom.getText().isEmpty() || txtCoeff.getText().isEmpty()) {
            alerte("Attention", "Veuillez remplir tous les champs.");
            return false;
        }
        try {
            Integer.parseInt(txtCoeff.getText());
        } catch (NumberFormatException e) {
            alerte("Erreur", "Le coefficient doit être un nombre entier (ex: 2, 4).");
            return false;
        }
        return true;
    }

    private void alerte(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}