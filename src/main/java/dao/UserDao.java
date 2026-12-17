package dao;

import database.Database;
import java.sql.*;
import model.*;
import util.PasswordUtil;

public class UserDao {
    public User findByUsername(String username) throws SQLException {
        try (Connection c = Database.connect();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE username=?")) {
            ps.setString(1, username);
            try (ResultSet r = ps.executeQuery()) {
                return r.next() ? new User(r.getInt("id"), r.getString("username"), r.getString("password_hash"),
                        Role.valueOf(r.getString("role")), r.getString("full_name")) : null;
            }
        }
    }

    /** Creates any missing demo account. Safe to run on every start. */
    public void seedDemoAccounts() throws SQLException {
        seed("admin", "admin123", Role.ADMIN, "Administrator", null);
        seed("reception1", "rec123", Role.RECEPTIONIST, "Reception Desk 1", null);
        seed("doctor1", "doc123", Role.DOCTOR, "Dr. Asha Rao", "GP");
        seed("doctor2", "doc123", Role.DOCTOR, "Dr. Vikram Shetty", "GP");
        seed("doctor3", "doc123", Role.DOCTOR, "Dr. Meera Iyer", "CD");
    }

    private void seed(String name, String password, Role role, String fullName, String dept) throws SQLException {
        if (findByUsername(name) != null) return;
        try (Connection c = Database.connect()) {
            c.setAutoCommit(false); // closing without commit rolls back
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO users(username,password_hash,role,full_name) VALUES(?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, name);
                ps.setString(2, PasswordUtil.hash(password.toCharArray()));
                ps.setString(3, role.name());
                ps.setString(4, fullName);
                ps.executeUpdate();
                if (dept != null) {
                    try (ResultSet k = ps.getGeneratedKeys();
                         PreparedStatement d = c.prepareStatement(
                                 "INSERT INTO doctors(user_id,department_id) SELECT ?,id FROM departments WHERE code=?")) {
                        k.next();
                        d.setInt(1, k.getInt(1));
                        d.setString(2, dept);
                        d.executeUpdate();
                    }
                }
            }
            c.commit();
        }
    }
}
