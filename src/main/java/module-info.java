module miniprojet.miniprojet {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;      // Pour corriger les erreurs dans BdCon.java
    requires java.desktop;  // Nécessaire si vous utilisez des classes SQL Date/Time

    // Autoriser JavaFX à lancer l'application principale
    opens miniprojet.miniprojet to javafx.fxml;

    // CORRECTION DE VOTRE ERREUR :
    // Autoriser JavaFX à accéder à vos Contrôleurs (MainCtrl, EtudiantCtrl...)
    opens miniprojet.controller to javafx.fxml;

    // Autoriser l'accès aux classes Modèles (pour les TableView)
    opens miniprojet.model to javafx.base;

    exports miniprojet.miniprojet;
}