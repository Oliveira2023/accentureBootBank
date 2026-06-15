import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String url = System.getenv("DB_URL");
    private static final String user = System.getenv("DB_USER");
    private static final String password = System.getenv("DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        if (url == null || user == null || password == null) {
            throw  new IllegalStateException("Missing environment variables: DB_URL, DB_USER, DB_PASSWORD");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
