package miniprojet.bd;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class BdCon {

    private static Connection connection = null;
    private static final String URL = "jdbc:mysql://localhost:3306/systeme_notes";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private BdCon() { }
    public static Connection getConnection() {
        if (connection == null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");

                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connected to the database");

            } catch (ClassNotFoundException e) {
                System.err.println("Erreur de Driver");
                e.printStackTrace();
            } catch (SQLException e) {
                System.err.println("Erreur de connexion");
                e.printStackTrace();
            }
        }
        return connection;
    }
}