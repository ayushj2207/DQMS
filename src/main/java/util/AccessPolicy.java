package util;

import java.util.*;
import model.Role;

/** Server-side rules. Anything not listed here is denied. */
public final class AccessPolicy {
    private static final Map<String, String> PAGES = Map.of("/dashboard.html", "Dashboard",
            "/registration.html", "Patient Registration", "/queue.html", "Patient Queue",
            "/doctor.html", "Doctor Dashboard", "/reports.html", "Reports");
    private static final Set<String> PUBLIC = Set.of("/login.html", "/display.html", "/css/style.css",
            "/js/app.js", "/api/login");

    public static boolean isPublic(String path) { return PUBLIC.contains(path); }

    public static boolean allows(Role role, String path) {
        if (path.equals("/api/me") || path.equals("/api/logout")) return true;
        String module = PAGES.get(path);
        return module != null && role.canOpen(module);
    }

    public static String home(Role role) {
        return role == Role.DOCTOR ? "doctor.html" : "dashboard.html";
    }
}
