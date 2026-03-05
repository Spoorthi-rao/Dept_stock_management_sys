import java.sql.*;

public class DB {

    private static final String URL = "jdbc:mysql://localhost:3306/dept_stock";
    private static final String USER = "root";
    private static final String PASS = "Spoorthi@14";

    public static Connection connect() {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            System.out.println("Database Connection Error: " + e);
            return null;
        }
    }
}
