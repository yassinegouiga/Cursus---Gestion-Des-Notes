package miniprojet.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;
import miniprojet.bd.BilanDAO;
import miniprojet.bd.ModuleDAO;
import miniprojet.model.BilanEtudiant;
import miniprojet.model.Module; // Attention à importer ton modèle Module

import java.util.List;

public class BilanCtrl {


    @FXML private TableView<BilanEtudiant> tableBilan;


    @FXML private TableColumn<BilanEtudiant, String> colCne;
    @FXML private TableColumn<BilanEtudiant, String> colNom;
    @FXML private TableColumn<BilanEtudiant, String> colPrenom;
    @FXML private TableColumn<BilanEtudiant, Double> colMoyenne;
    @FXML private TableColumn<BilanEtudiant, String> colMention;
    @FXML private TableColumn<BilanEtudiant, String> colResultat;


    private BilanDAO bilanDAO = new BilanDAO();
    private ModuleDAO moduleDAO = new ModuleDAO();

    @FXML
    public void initialize() {

        colCne.setCellValueFactory(new PropertyValueFactory<>("cne"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colMoyenne.setCellValueFactory(new PropertyValueFactory<>("moyenneGenerale"));
        colMention.setCellValueFactory(new PropertyValueFactory<>("mention"));
        colResultat.setCellValueFactory(new PropertyValueFactory<>("resultat"));

        setupCouleurResultat();

        creerColonnesModules();

        chargerDonnees();
    }

    private void creerColonnesModules() {

        List<Module> modules = moduleDAO.getAllModules();

        for (Module m : modules) {
            TableColumn<BilanEtudiant, Double> col = new TableColumn<>(m.getNomModule());

            col.setPrefWidth(80);
            col.setStyle("-fx-alignment: CENTER;");
            col.setCellValueFactory(cellData -> {
                BilanEtudiant etudiant = cellData.getValue();
                Double note = etudiant.getNoteByModule(m.getNomModule());
                return new SimpleObjectProperty<>(note);
            });

            int indexMoyenne = tableBilan.getColumns().indexOf(colMoyenne);
            tableBilan.getColumns().add(indexMoyenne, col);
        }
    }

    private void setupCouleurResultat() {

        colResultat.setCellFactory(column -> new TableCell<BilanEtudiant, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);

                    if (item.equals("Admis")) {
                        setTextFill(Color.GREEN);
                        setStyle("-fx-font-weight: bold;");
                    } else if (item.equals("Non Admis") || item.equals("Ajourné")) {
                        setTextFill(Color.RED);
                        setStyle("-fx-font-weight: bold;");
                    } else {
                        setTextFill(Color.BLACK);
                    }
                }
            }
        });
    }

    private void chargerDonnees() {
        ObservableList<BilanEtudiant> data = FXCollections.observableArrayList(bilanDAO.getBilanGeneral());
        tableBilan.setItems(data);
    }



    @FXML
    public void onBtnRefreshClick() {

        chargerDonnees();
    }

    @FXML
    public void onBtnExportClick() {
        System.out.println("Export PDF à implémenter avec la librairie iText (Bonus)");
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Export PDF");
        alert.setHeaderText(null);
        alert.setContentText("Fonctionnalité bonus à venir !");
        alert.showAndWait();
    }
}