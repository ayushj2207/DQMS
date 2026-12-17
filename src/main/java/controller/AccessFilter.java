package controller;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import model.User;
import util.AccessPolicy;

@WebFilter("/*")
public class AccessFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        String path = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());
        if (path.equals("/")) { res.sendRedirect(req.getContextPath() + "/login.html"); return; }
        // Custom header blocks cross-site form posts
        if (req.getMethod().equals("POST") && !"fetch".equals(req.getHeader("X-Requested-With"))) {
            res.sendError(403); return;
        }
        if (!AccessPolicy.isPublic(path)) {
            res.setHeader("Cache-Control", "no-store"); // no back-button peeking after logout
            HttpSession s = req.getSession(false);
            User u = s == null ? null : (User) s.getAttribute("user");
            if (u == null) {
                if (path.startsWith("/api/")) res.sendError(401);
                else res.sendRedirect(req.getContextPath() + "/login.html");
                return;
            }
            if (!AccessPolicy.allows(u.role(), path)) { res.sendError(403); return; }
        }
        chain.doFilter(req, res);
    }
}
