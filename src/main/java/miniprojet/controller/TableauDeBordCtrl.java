package miniprojet.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import miniprojet.bd.BdCon;
import java.sql.*;

public class TableauDeBordCtrl {


    @FXML private Label lblTotalEtudiants;
    @FXML private Label lblTotalModules;
    @FXML private Label lblMeilleureNote;
    @FXML private Label lblMeilleurEtudiant;


    @FXML
    public void initialize() {

        int countEtudiants = getCount("etudiants");
        int countModules = getCount("modules");

        lblTotalEtudiants.setText(String.valueOf(countEtudiants));
        lblTotalModules.setText(String.valueOf(countModules));


        chargerMeilleureNote();
    }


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


    private void chargerMeilleureNote() {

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


                lblMeilleureNote.setText(note + " / 20");
                lblMeilleurEtudiant.setText(nom + " " + prenom);
            } else {

                lblMeilleureNote.setText("--");
                lblMeilleurEtudiant.setText("Aucune note");
            }

        } catch (SQLException e) {
            System.err.println("Erreur chargement meilleure note : " + e.getMessage());
            e.printStackTrace();
        }
    }
}