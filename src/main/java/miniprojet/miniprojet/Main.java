package miniprojet.miniprojet;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // CHARGEMENT DU FXML PRINCIPAL
            // Le chemin doit commencer par "/" et suivre votre structure 'resources'
            // D'après votre image : resources > miniprojet > miniprojet > MainView.fxml
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/miniprojet/miniprojet/MainView.fxml"));

            Parent root = loader.load();
            Scene scene = new Scene(root);

            // TITRE ET AFFICHAGE
            primaryStage.setTitle("Cursus - Gestion Scolaire");
            primaryStage.setScene(scene);

            // Optionnel : Empêcher la fenêtre d'être trop petite
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(600);

            primaryStage.show();

        } catch (IOException e) {
            System.err.println("❌ ERREUR FATALE : Impossible de charger MainView.fxml");
            System.err.println("Vérifiez que le fichier est bien dans : src/main/resources/miniprojet/miniprojet/");
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}