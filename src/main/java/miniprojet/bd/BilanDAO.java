package miniprojet.bd;

import miniprojet.model.BilanEtudiant;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BilanDAO {

    public List<BilanEtudiant> getBilanGeneral() {

        Map<Integer, BilanEtudiant> mapBilans = new HashMap<>();

        String sql = "SELECT e.id, e.cne, e.nom, e.prenom, m.nom_module, m.coefficient, n.moyenne_module " +
                "FROM etudiants e " +
                "LEFT JOIN notes n ON e.id = n.etudiant_id " +
                "LEFT JOIN modules m ON n.module_id = m.id";

        try (Connection conn = BdCon.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int idEtudiant = rs.getInt("id");

                if (!mapBilans.containsKey(idEtudiant)) {
                    BilanEtudiant b = new BilanEtudiant(
                            idEtudiant,
                            rs.getString("cne"),
                            rs.getString("nom"),
                            rs.getString("prenom")
                    );
                    mapBilans.put(idEtudiant, b);
                }

                String nomModule = rs.getString("nom_module");
                if (nomModule != null) {
                    double note = rs.getDouble("moyenne_module");
                    double coeff = rs.getInt("coefficient");

                    mapBilans.get(idEtudiant).ajouterNoteModule(nomModule, note, coeff);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        List<BilanEtudiant> resultats = new ArrayList<>(mapBilans.values());
        for (BilanEtudiant b : resultats) {
            b.calculerMoyenneGeneraleEtMention();
        }

        return resultats;
    }
}