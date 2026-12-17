package database;

import java.io.InputStream;
import java.sql.*;
import java.util.Properties;

public final class Database {
    public static Connection connect() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = Database.class.getResourceAsStream("/db.properties")) {
            p.load(in);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            throw new SQLException("Check db.properties and the MySQL driver", e);
        }
        return DriverManager.getConnection(p.getProperty("url"), p.getProperty("user"), p.getProperty("password", ""));
    }
}
