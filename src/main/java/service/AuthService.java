package service;

import dao.UserDao;
import java.sql.SQLException;
import model.*;
import util.PasswordUtil;

public class AuthService {
    private final UserDao users = new UserDao();

    /** Returns null unless password AND the database role both match. */
    public User login(String username, char[] password, Role selected) throws SQLException {
        User u = users.findByUsername(username);
        return u != null && PasswordUtil.verify(password, u.passwordHash()) && u.role() == selected ? u : null;
    }
}
