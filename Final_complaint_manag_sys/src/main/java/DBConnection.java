import java.sql.*;

public class DBConnection {
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception ignore) {}
    }

    public static Connection getConnection() throws SQLException {
        System.out.println("✅ DB connected");
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/cms", "root", "Ranchi1245");
    }
}

