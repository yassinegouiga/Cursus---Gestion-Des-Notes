package miniprojet.bd;

import miniprojet.model.Etudiant;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EtudiantDAO {

    // 1. AJOUTER UN ÉTUDIANT
    public void addEtudiant(Etudiant etudiant) {
        String sql = "INSERT INTO etudiants (nom, prenom, cne, date_naissance) VALUES (?, ?, ?, ?)";

        try (Connection conn = BdCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            System.out.println("Tentative d'ajout : " + etudiant.getNom()); // Debug

            pstmt.setString(1, etudiant.getNom());
            pstmt.setString(2, etudiant.getPrenom());
            pstmt.setString(3, etudiant.getCne());

            // Gestion sécurisée de la date
            if (etudiant.getDateNaissance() != null) {
                pstmt.setDate(4, Date.valueOf(etudiant.getDateNaissance()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }

            pstmt.executeUpdate();
            System.out.println("✅ Succès : Étudiant " + etudiant.getNom() + " ajouté !");

        } catch (SQLException e) {
            System.err.println("❌ Erreur SQL lors de l'ajout : " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 2. RÉCUPÉRER TOUS LES ÉTUDIANTS
    public List<Etudiant> getAllEtudiants() {
        List<Etudiant> liste = new ArrayList<>();
        String sql = "SELECT * FROM etudiants";

        try (Connection conn = BdCon.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // Conversion sécurisée de SQL Date vers Java LocalDate
                Date sqlDate = rs.getDate("date_naissance");
                java.time.LocalDate localDate = (sqlDate != null) ? sqlDate.toLocalDate() : null;

                Etudiant e = new Etudiant(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("cne"),
                        localDate
                );
                liste.add(e);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur lecture étudiants : " + e.getMessage());
        }
        return liste;
    }

    // 3. MODIFIER UN ÉTUDIANT
    public void updateEtudiant(Etudiant etudiant) {
        String sql = "UPDATE etudiants SET nom=?, prenom=?, cne=?, date_naissance=? WHERE id=?";

        try (Connection conn = BdCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, etudiant.getNom());
            pstmt.setString(2, etudiant.getPrenom());
            pstmt.setString(3, etudiant.getCne());

            if (etudiant.getDateNaissance() != null) {
                pstmt.setDate(4, Date.valueOf(etudiant.getDateNaissance()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }

            pstmt.setInt(5, etudiant.getId());

            pstmt.executeUpdate();
            System.out.println("✅ Succès : Étudiant modifié !");

        } catch (SQLException e) {
            System.err.println("❌ Erreur modification : " + e.getMessage());
        }
    }

    // 4. SUPPRIMER UN ÉTUDIANT
    public void deleteEtudiant(int id) {
        String sql = "DELETE FROM etudiants WHERE id = ?";

        try (Connection conn = BdCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("✅ Succès : Étudiant supprimé !");

        } catch (SQLException e) {
            System.err.println("❌ Erreur suppression : " + e.getMessage());
        }
    }
}