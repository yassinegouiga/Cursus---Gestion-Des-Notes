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

    @FXML private TableView<Module> tableModules;
    @FXML private TableColumn<Module, Integer> colId;
    @FXML private TableColumn<Module, String> colNom;
    @FXML private TableColumn<Module, Integer> colCoeff;

    @FXML private TextField txtNom;
    @FXML private TextField txtCoeff;

    private ModuleDAO moduleDAO = new ModuleDAO();
    private ObservableList<Module> moduleList = FXCollections.observableArrayList();

    private Module moduleSelectionne = null;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomModule"));
        colCoeff.setCellValueFactory(new PropertyValueFactory<>("coefficient"));

        chargerDonnees();
    }

    private void chargerDonnees() {
        moduleList.clear();
        moduleList.addAll(moduleDAO.getAllModules());
        tableModules.setItems(moduleList);
    }

    @FXML
    public void onTableClick() {
        moduleSelectionne = tableModules.getSelectionModel().getSelectedItem();

        if (moduleSelectionne != null) {
            txtNom.setText(moduleSelectionne.getNomModule());
            txtCoeff.setText(String.valueOf(moduleSelectionne.getCoefficient()));
        }
    }

    @FXML
    public void onBtnAjouterClick() {
        if (!validerChamps()) return;

        String nom = txtNom.getText();
        int coeff = Integer.parseInt(txtCoeff.getText());

        Module m = new Module(nom, coeff);
        moduleDAO.addModule(m);

        chargerDonnees();
        onBtnViderClick();
    }

    @FXML
    public void onBtnModifierClick() {
        if (moduleSelectionne == null) {
            alerte("Erreur", "Veuillez cliquer sur un module dans la liste pour le modifier.");
            return;
        }
        if (!validerChamps()) return;

        moduleSelectionne.setNomModule(txtNom.getText());
        moduleSelectionne.setCoefficient(Integer.parseInt(txtCoeff.getText()));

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
        moduleSelectionne = null;
        tableModules.getSelectionModel().clearSelection();
    }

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