package miniprojet.bd;


import miniprojet.model.Module;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ModuleDAO {

    // 1. AJOUTER un module
    public void addModule(Module module) {
        String sql = "INSERT INTO modules (nom_module, coefficient) VALUES (?, ?)";

        try (Connection conn = BdCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, module.getNomModule());
            pstmt.setInt(2, module.getCoefficient());

            pstmt.executeUpdate();
            System.out.println("Succès : Module ajouté !");

        } catch (SQLException e) {
            System.err.println("Erreur ajout module : " + e.getMessage());
        }
    }

    public List<Module> getAllModules() {
        List<Module> liste = new ArrayList<>();
        String sql = "SELECT * FROM modules";

        try (Connection conn = BdCon.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Module m = new Module(
                        rs.getInt("id"),
                        rs.getString("nom_module"),
                        rs.getInt("coefficient")
                );
                liste.add(m);
            }

        } catch (SQLException e) {
            System.err.println("Erreur lecture modules : " + e.getMessage());
        }
        return liste;
    }

    public void deleteModule(int id) {
        String sql = "DELETE FROM modules WHERE id = ?";

        try (Connection conn = BdCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("Succès : Module supprimé !");

        } catch (SQLException e) {
            System.err.println("Erreur suppression module : " + e.getMessage());
        }
    }
    public void updateModule(Module module) {
        String sql = "UPDATE modules SET nom_module = ?, coefficient = ? WHERE id = ?";

        try (Connection conn = BdCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, module.getNomModule());
            pstmt.setInt(2, module.getCoefficient());
            pstmt.setInt(3, module.getId());

            pstmt.executeUpdate();
            System.out.println("Succès : Module modifié !");

        } catch (SQLException e) {
            System.err.println("Erreur update module : " + e.getMessage());
        }
    }

}