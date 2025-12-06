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

    // --- 1. Éléments FXML ---
    @FXML private TableView<BilanEtudiant> tableBilan;

    // Colonnes fixes
    @FXML private TableColumn<BilanEtudiant, String> colCne;
    @FXML private TableColumn<BilanEtudiant, String> colNom;
    @FXML private TableColumn<BilanEtudiant, String> colPrenom;
    @FXML private TableColumn<BilanEtudiant, Double> colMoyenne;
    @FXML private TableColumn<BilanEtudiant, String> colMention;
    @FXML private TableColumn<BilanEtudiant, String> colResultat;

    // --- 2. DAOs ---
    private BilanDAO bilanDAO = new BilanDAO();
    private ModuleDAO moduleDAO = new ModuleDAO();

    // --- 3. Initialisation ---
    @FXML
    public void initialize() {
        // A. Configurer les colonnes fixes (classique)
        colCne.setCellValueFactory(new PropertyValueFactory<>("cne"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colMoyenne.setCellValueFactory(new PropertyValueFactory<>("moyenneGenerale"));
        colMention.setCellValueFactory(new PropertyValueFactory<>("mention"));
        colResultat.setCellValueFactory(new PropertyValueFactory<>("resultat"));

        // B. Ajouter les couleurs (Vert/Rouge) pour la colonne Résultat
        setupCouleurResultat();

        // C. Créer les colonnes dynamiques pour chaque Module
        creerColonnesModules();

        // D. Charger les données
        chargerDonnees();
    }

    // --- 4. La Magie Dynamique ---
    private void creerColonnesModules() {
        // 1. On récupère la liste de tous les modules existants (Java, UML, etc.)
        List<Module> modules = moduleDAO.getAllModules();

        // 2. Pour chaque module, on crée une colonne
        for (Module m : modules) {
            TableColumn<BilanEtudiant, Double> col = new TableColumn<>(m.getNomModule());

            // Largeur fixe pour faire propre
            col.setPrefWidth(80);
            col.setStyle("-fx-alignment: CENTER;"); // Centrer le texte

            // 3. La ValueFactory "intelligente"
            // Elle va chercher dans la Map 'notes' de l'étudiant grâce au nom du module
            col.setCellValueFactory(cellData -> {
                BilanEtudiant etudiant = cellData.getValue();
                Double note = etudiant.getNoteByModule(m.getNomModule());
                return new SimpleObjectProperty<>(note);
            });

            // 4. On ajoute la colonne au tableau AVANT la colonne Moyenne
            // On trouve l'index de la colonne moyenne pour insérer juste avant
            int indexMoyenne = tableBilan.getColumns().indexOf(colMoyenne);
            tableBilan.getColumns().add(indexMoyenne, col);
        }
    }

    private void setupCouleurResultat() {
        // Personnalisation de l'affichage des cellules (CellFactory)
        colResultat.setCellFactory(column -> new TableCell<BilanEtudiant, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);

                    // Logique de couleur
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

    // --- 5. Chargement des données ---
    private void chargerDonnees() {
        ObservableList<BilanEtudiant> data = FXCollections.observableArrayList(bilanDAO.getBilanGeneral());
        tableBilan.setItems(data);
    }

    // --- 6. Actions des boutons ---

    @FXML
    public void onBtnRefreshClick() {
        // On efface les colonnes dynamiques pour éviter les doublons si on a ajouté un module
        // (On garde les colonnes fixes de base, on retire celles entre Prénom et Moyenne)
        // Pour faire simple ici : on recharge juste les données
        chargerDonnees();
    }

    @FXML
    public void onBtnExportClick() { // Si tu as mis un fx:id="btnExport" et onAction="#onBtnExportClick"
        System.out.println("Export PDF à implémenter avec la librairie iText (Bonus)");
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Export PDF");
        alert.setHeaderText(null);
        alert.setContentText("Fonctionnalité bonus à venir !");
        alert.showAndWait();
    }
}