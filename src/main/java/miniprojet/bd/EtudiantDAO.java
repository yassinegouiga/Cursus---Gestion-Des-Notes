package miniprojet.bd;

import miniprojet.model.Etudiant;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EtudiantDAO {
    public void addEtudiant(Etudiant etudiant) {
        String sql = "INSERT INTO etudiants (nom, prenom, cne, date_naissance) VALUES (?, ?, ?, ?)";

        try (Connection conn = BdCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, etudiant.getNom());
            pstmt.setString(2, etudiant.getPrenom());
            pstmt.setString(3, etudiant.getCne());
            // Conversion de LocalDate (Java) vers SQL Date
            pstmt.setDate(4, Date.valueOf(etudiant.getDateNaissance()));

            pstmt.executeUpdate(); // Exécute l'insertion
            System.out.println("Succès : Étudiant ajouté !");

        } catch (SQLException e) {
            System.err.println("Erreur lors de l'ajout de l'étudiant : " + e.getMessage());
        }
    }

    // 2. Méthode pour RÉCUPÉRER tous les étudiants (SELECT)
    public List<Etudiant> getAllEtudiants() {
        List<Etudiant> liste = new ArrayList<>();
        String sql = "SELECT * FROM etudiants";

        try (Connection conn = BdCon.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Boucle sur les résultats de la base de données
            while (rs.next()) {
                Etudiant e = new Etudiant(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("cne"),
                        rs.getDate("date_naissance").toLocalDate() // Conversion SQL -> Java
                );
                liste.add(e);
            }

        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des étudiants : " + e.getMessage());
        }
        return liste;
    }

    // 3. Méthode pour SUPPRIMER un étudiant (DELETE)
    public void deleteEtudiant(int id) {
        String sql = "DELETE FROM etudiants WHERE id = ?";

        try (Connection conn = BdCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("Succès : Étudiant supprimé !");

        } catch (SQLException e) {
            System.err.println("Erreur lors de la suppression : " + e.getMessage());
        }
    }

    // 4. (Optionnel) Méthode pour MODIFIER un étudiant (UPDATE)
    public void updateEtudiant(Etudiant etudiant) {
        String sql = "UPDATE etudiants SET nom=?, prenom=?, cne=?, date_naissance=? WHERE id=?";

        try (Connection conn = BdCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, etudiant.getNom());
            pstmt.setString(2, etudiant.getPrenom());
            pstmt.setString(3, etudiant.getCne());
            pstmt.setDate(4, Date.valueOf(etudiant.getDateNaissance()));
            pstmt.setInt(5, etudiant.getId());

            pstmt.executeUpdate();
            System.out.println("Succès : Étudiant modifié !");

        } catch (SQLException e) {
            System.err.println("Erreur lors de la modification : " + e.getMessage());
        }
    }
}