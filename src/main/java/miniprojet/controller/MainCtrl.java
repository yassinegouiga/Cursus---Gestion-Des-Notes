package miniprojet.controller;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;

public class MainCtrl {

    @FXML private BorderPane mainBorderPane;
    @FXML private BorderPane centerPane;
    @FXML private VBox sideMenu;
    @FXML private Label lblTitre;
    @FXML private Label lblLogo; // The "EduTrack" text

    // Buttons
    @FXML private Button btnDashboard;
    @FXML private Button btnEtudiants;
    @FXML private Button btnModules;
    @FXML private Button btnNotes;
    @FXML private Button btnBilan;
    @FXML private Button btnMenu;

    private boolean isMenuOpen = true;

    @FXML
    public void initialize() {
        chargerPage("TableauDeBordView");
        updateActiveButton(btnDashboard);

        // CSS Trick: Hide the horizontal scrollbar if text gets cut off
        sideMenu.setStyle("-fx-background-color: #2D3447;");
    }

    // --- NEW: WIDTH ANIMATION (Gemini Style) ---
    @FXML
    public void onBtnMenuClick() {
        Timeline timeline = new Timeline();

        if (isMenuOpen) {
            // CLOSE MENU: Shrink Width 240 -> 65 (Small Blue Block)
            // 1. Hide the Logo immediately so it doesn't look ugly
            lblLogo.setVisible(false);

            // 2. Animate Width
            KeyValue kv = new KeyValue(sideMenu.prefWidthProperty(), 65);
            KeyFrame kf = new KeyFrame(Duration.millis(300), kv);
            timeline.getKeyFrames().add(kf);

            isMenuOpen = false;
        } else {
            // OPEN MENU: Expand Width 65 -> 240
            KeyValue kv = new KeyValue(sideMenu.prefWidthProperty(), 240);
            KeyFrame kf = new KeyFrame(Duration.millis(300), kv);
            timeline.getKeyFrames().add(kf);

            // Show Logo again after animation finishes
            timeline.setOnFinished(e -> lblLogo.setVisible(true));

            isMenuOpen = true;
        }
        timeline.play();
    }

    // --- Navigation Logic ---
    @FXML public void onBtnDashboardClick() { navigate("TableauDeBordView", "Tableau de bord", btnDashboard); }
    @FXML public void onBtnEtudiantsClick() { navigate("EtudiantView", "Gestion des Étudiants", btnEtudiants); }
    @FXML public void onBtnModulesClick() { navigate("ModuleView", "Gestion des Modules", btnModules); }
    @FXML public void onBtnNotesClick() { navigate("NoteView", "Saisie des Notes", btnNotes); }
    @FXML public void onBtnBilanClick() { navigate("BilanView", "Bilan & Résultats", btnBilan); }

    private void navigate(String fxml, String title, Button btn) {
        chargerPage(fxml);
        if(lblTitre != null) lblTitre.setText(title);
        updateActiveButton(btn);
    }

    private void updateActiveButton(Button clickedButton) {
        btnDashboard.getStyleClass().remove("menu-btn-active");
        btnEtudiants.getStyleClass().remove("menu-btn-active");
        btnModules.getStyleClass().remove("menu-btn-active");
        btnNotes.getStyleClass().remove("menu-btn-active");
        btnBilan.getStyleClass().remove("menu-btn-active");
        clickedButton.getStyleClass().add("menu-btn-active");
    }

    private void chargerPage(String nomFichierFxml) {
        try {
            URL fxmlUrl = getClass().getResource("/miniprojet/miniprojet/" + nomFichierFxml + ".fxml");
            if (fxmlUrl == null) return;
            Parent view = FXMLLoader.load(fxmlUrl);
            centerPane.setCenter(view);
        } catch (IOException e) { e.printStackTrace(); }
    }
}