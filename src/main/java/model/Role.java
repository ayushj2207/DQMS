package model;

import java.util.*;

/** Each role lists the only modules it may open. */
public enum Role {
    ADMIN("Admin", "Dashboard", "Patient Registration", "Patient Queue", "Reports"),
    RECEPTIONIST("Receptionist", "Dashboard", "Patient Registration", "Patient Queue"),
    DOCTOR("Doctor", "Doctor Dashboard");

    private final String label;
    private final List<String> modules;

    Role(String label, String... modules) {
        this.label = label;
        this.modules = List.of(modules);
    }
    public List<String> modules() { return modules; }
    public boolean canOpen(String module) { return modules.contains(module); }
    @Override public String toString() { return label; }
}
