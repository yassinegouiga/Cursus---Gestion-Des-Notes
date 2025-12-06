package miniprojet.bd;

import miniprojet.model.Note;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NoteDAO {

    // 1. method to GET notes for the grid (The one you are using in NoteView)
    public List<Note> getNotesForGrille(int moduleId) {
        List<Note> liste = new ArrayList<>();

        // We select e.cne here to display it
        String sql = "SELECT e.id as e_id, e.cne, e.nom, e.prenom, n.id as n_id, n.note_cc, n.note_tp, n.note_examen, n.moyenne_module " +
                "FROM etudiants e " +
                "LEFT JOIN notes n ON e.id = n.etudiant_id AND n.module_id = ?";

        try (Connection conn = BdCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, moduleId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                // We create the Note object using the constructor updated with CNE
                Note n = new Note(
                        rs.getInt("n_id"),       // ID of the note (0 if null)
                        rs.getInt("e_id"),       // ID of the student
                        moduleId,                // ID of the module
                        rs.getDouble("note_cc"),
                        rs.getDouble("note_tp"),
                        rs.getDouble("note_examen"),
                        rs.getDouble("moyenne_module"),
                        rs.getString("nom") + " " + rs.getString("prenom"), // Full Name
                        "", // Module name (not strictly needed here as we selected it)
                        rs.getString("cne") // <--- HERE IS THE CNE
                );

                // Safety: calculate average if it wasn't stored properly
                n.calculerMoyenne();

                liste.add(n);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error fetching notes: " + e.getMessage());
            e.printStackTrace();
        }
        return liste;
    }

    // 2. Smart method to SAVE or UPDATE
    public void saveOrUpdate(Note note) {
        if (note.getId() > 0) {
            updateNote(note);
        } else {
            addNote(note);
        }
    }

    // 3. Helper: INSERT (New Note)
    public void addNote(Note note) {
        String sql = "INSERT INTO notes (etudiant_id, module_id, note_cc, note_tp, note_examen, moyenne_module) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = BdCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, note.getEtudiantId());
            pstmt.setInt(2, note.getModuleId());
            pstmt.setDouble(3, note.getNoteCC());
            pstmt.setDouble(4, note.getNoteTP());
            pstmt.setDouble(5, note.getNoteExam());
            pstmt.setDouble(6, note.getMoyenneModule());

            pstmt.executeUpdate();
            System.out.println("✅ Note added for student ID: " + note.getEtudiantId());

        } catch (SQLException e) {
            System.err.println("❌ Error adding note: " + e.getMessage());
        }
    }

    // 4. Helper: UPDATE (Existing Note)
    public void updateNote(Note note) {
        String sql = "UPDATE notes SET note_cc=?, note_tp=?, note_examen=?, moyenne_module=? WHERE id=?";

        try (Connection conn = BdCon.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, note.getNoteCC());
            pstmt.setDouble(2, note.getNoteTP());
            pstmt.setDouble(3, note.getNoteExam());
            pstmt.setDouble(4, note.getMoyenneModule());
            pstmt.setInt(5, note.getId());

            pstmt.executeUpdate();
            System.out.println("✅ Note updated for ID: " + note.getId());

        } catch (SQLException e) {
            System.err.println("❌ Error updating note: " + e.getMessage());
        }
    }
}