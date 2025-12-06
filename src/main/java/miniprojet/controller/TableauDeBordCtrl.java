package miniprojet.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import miniprojet.bd.BdCon;
import java.sql.*;

public class TableauDeBordCtrl {

    // --- 1. Éléments FXML (Doivent correspondre aux fx:id dans le FXML) ---
    @FXML private Label lblTotalEtudiants;
    @FXML private Label lblTotalModules;
    @FXML private Label lblMeilleureNote;
    @FXML private Label lblMeilleurEtudiant;

    // --- 2. Initialisation ---
    @FXML
    public void initialize() {
        // Récupérer et afficher les compteurs
        int countEtudiants = getCount("etudiants");
        int countModules = getCount("modules");

        lblTotalEtudiants.setText(String.valueOf(countEtudiants));
        lblTotalModules.setText(String.valueOf(countModules));

        // Récupérer et afficher la meilleure note
        chargerMeilleureNote();
    }

    // --- 3. Méthode pour compter les lignes (Étudiants ou Modules) ---
    private int getCount(String tableName) {
        String sql = "SELECT COUNT(*) FROM " + tableName;

        try (Connection conn = BdCon.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Erreur comptage " + tableName + ": " + e.getMessage());
        }
        return 0;
    }

    // --- 4. Méthode pour trouver la meilleure note et l'étudiant ---
    private void chargerMeilleureNote() {
        // Requête : On cherche la meilleure moyenne et le nom de l'étudiant associé
        String sql = "SELECT n.moyenne_module, e.nom, e.prenom " +
                "FROM notes n " +
                "JOIN etudiants e ON n.etudiant_id = e.id " +
                "ORDER BY n.moyenne_module DESC LIMIT 1";

        try (Connection conn = BdCon.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                double note = rs.getDouble("moyenne_module");
                String nom = rs.getString("nom");
                String prenom = rs.getString("prenom");

                // Mise à jour des Labels
                lblMeilleureNote.setText(note + " / 20");
                lblMeilleurEtudiant.setText(nom + " " + prenom);
            } else {
                // Si aucune note n'existe encore
                lblMeilleureNote.setText("--");
                lblMeilleurEtudiant.setText("Aucune note");
            }

        } catch (SQLException e) {
            System.err.println("Erreur chargement meilleure note : " + e.getMessage());
            e.printStackTrace();
        }
    }
}