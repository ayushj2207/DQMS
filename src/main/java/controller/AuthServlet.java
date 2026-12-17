package controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.stream.Collectors;
import model.*;
import service.AuthService;
import util.AccessPolicy;

@WebServlet({"/api/login", "/api/logout", "/api/me"})
public class AuthServlet extends HttpServlet {
    private final AuthService auth = new AuthService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (req.getServletPath().equals("/api/logout")) {
            HttpSession s = req.getSession(false);
            if (s != null) s.invalidate();
            res.setStatus(204);
            return;
        }
        if (!req.getServletPath().equals("/api/login")) { res.sendError(405); return; }
        String name = req.getParameter("username"), pass = req.getParameter("password"), role = req.getParameter("role");
        try {
            User u = name == null || pass == null || role == null ? null
                    : auth.login(name.trim(), pass.toCharArray(), Role.valueOf(role));
            if (u == null) { json(res, 401, "{\"error\":\"Incorrect username, password or role.\"}"); return; }
            req.getSession();
            req.changeSessionId();
            req.getSession().setAttribute("user", new User(u.id(), u.username(), "", u.role(), u.fullName()));
            json(res, 200, "{\"home\":\"" + AccessPolicy.home(u.role()) + "\"}");
        } catch (IllegalArgumentException e) {
            json(res, 400, "{\"error\":\"Choose a valid role.\"}");
        } catch (SQLException e) {
            log("Login failed", e);
            json(res, 500, "{\"error\":\"Database error. Check that MySQL is running.\"}");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (!req.getServletPath().equals("/api/me")) { res.sendError(405); return; }
        User u = (User) req.getSession().getAttribute("user");
        String modules = u.role().modules().stream().map(m -> "\"" + m + "\"").collect(Collectors.joining(","));
        String name = u.fullName().replace("\\", "\\\\").replace("\"", "\\\"");
        json(res, 200, "{\"name\":\"" + name + "\",\"modules\":[" + modules + "]}");
    }

    private void json(HttpServletResponse res, int status, String body) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write(body);
    }
}
