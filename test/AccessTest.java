import model.Role;
import util.*;

public class AccessTest {
    static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS " + name);
    }
    public static void main(String[] args) {
        check(AccessPolicy.allows(Role.ADMIN, "/reports.html"), "admin opens reports");
        check(!AccessPolicy.allows(Role.ADMIN, "/doctor.html"), "admin blocked from doctor page");
        check(!AccessPolicy.allows(Role.RECEPTIONIST, "/reports.html"), "receptionist blocked from reports");
        check(!AccessPolicy.allows(Role.DOCTOR, "/queue.html"), "doctor blocked from queue");
        check(!AccessPolicy.isPublic("/dashboard.html"), "dashboard needs login");
        check(AccessPolicy.isPublic("/display.html"), "display is public");
        check(PasswordUtil.verify("x".toCharArray(), PasswordUtil.hash("x".toCharArray())), "password hashing");
    }
}
