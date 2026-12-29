package com.medicore.core;

import com.medicore.web.Session;

import java.util.List;
import java.util.Map;

/**
 * The single place that decides who may see or change what. The server checks every request here,
 * and the screens ask the same questions to decide which links and buttons to show.
 */
public final class Access {
    private Access() { }

    public enum Level { NONE, VIEW, EDIT }

    private static final List<String> PERSONAL = List.of("profile", "settings", "notifications", "about");

    public static final List<String> ROLES = List.of("ADMIN", "RECEPTIONIST", "DOCTOR", "NURSE");

    /** Register type to "receptionist, doctor, nurse" rights: E edit, V view, - none. */
    private static final Map<String, String> REGISTERS = Map.ofEntries(
            Map.entry("admissions", "EVV"), Map.entry("lab-orders", "-EV"), Map.entry("prescriptions", "-EV"),
            Map.entry("procedures", "-EV"), Map.entry("referrals", "-EV"), Map.entry("staff-roster", "-VV"),
            Map.entry("equipment", "-VV"), Map.entry("maintenance", "-VE"), Map.entry("inventory", "-VV"),
            Map.entry("incidents", "EEE"), Map.entry("discharges", "-EV"), Map.entry("follow-ups", "EEE"),
            Map.entry("vitals", "-VE"), Map.entry("diet-plans", "-VE"), Map.entry("trainings", "VVV"),
            Map.entry("feedback", "E--"), Map.entry("purchases", "---"), Map.entry("insurance-claims", "E--"));

    private static Level level(char code) {
        return code == 'E' ? Level.EDIT : code == 'V' ? Level.VIEW : Level.NONE;
    }

    private static int column(String role) {
        return role.equals("RECEPTIONIST") ? 0 : role.equals("DOCTOR") ? 1 : 2;
    }

    /** Doctors and nurses work only inside their own department. */
    public static boolean inDepartment(Session s, String departmentSlug) {
        if (s.isAdmin() || s.role().equals("RECEPTIONIST")) return true;
        return s.user().department().toLowerCase().replace(' ', '-').equals(departmentSlug);
    }

    public static Level register(Session s, String departmentSlug, String kind) {
        if (s.isAdmin()) return Level.EDIT;
        String codes = REGISTERS.get(kind);
        if (codes == null || !inDepartment(s, departmentSlug)) return Level.NONE;
        return level(codes.charAt(column(s.role())));
    }

    private static Level section(Session s, String section) {
        if (s.isAdmin()) return Level.EDIT;
        boolean desk = s.role().equals("RECEPTIONIST");
        return switch (section) {
            case "patients", "appointments" -> desk ? Level.EDIT : Level.VIEW;
            case "doctors" -> desk ? Level.VIEW : Level.NONE;
            case "bills" -> desk ? Level.EDIT : Level.NONE;
            case "users" -> Level.NONE;
            default -> Level.VIEW;
        };
    }

    /** Level for a list address such as /patients or /departments/cardiology/vitals. */
    public static Level of(Session s, String base) {
        String[] p = base.split("/");
        if (p.length >= 4 && p[1].equals("departments")) return register(s, p[2], p[3]);
        return section(s, p.length > 1 ? p[1] : "");
    }

    public static boolean canSee(Session s, String base) { return of(s, base) != Level.NONE; }
    public static boolean canCreate(Session s, String base) { return of(s, base) == Level.EDIT; }

    /** Changing an existing record. Issued bills can be changed only by an administrator. */
    public static boolean canChange(Session s, String base) {
        return canCreate(s, base) && (s.isAdmin() || !base.equals("/bills"));
    }

    public static boolean allowed(Session s, String method, String path) {
        String[] p = (path.startsWith("/api/") ? path.substring(4) : path).split("/");
        if (s.isAdmin() || p.length < 2 || PERSONAL.contains(p[1])) return true;
        String base;
        int next;
        if (p[1].equals("departments")) {
            if (p.length == 2) return true;
            if (p.length == 3) return inDepartment(s, p[2]);
            base = "/departments/" + p[2] + "/" + p[3];
            next = 4;
        } else {
            base = "/" + p[1];
            next = 2;
        }
        if (!canSee(s, base) || method.equals("DELETE")) return false;
        String first = p.length > next ? p[next] : "";
        String action = p.length > next + 1 ? p[next + 1] : "";
        if (action.equals("delete")) return false;
        if (action.equals("complete")) return s.role().equals("DOCTOR") || canChange(s, base);
        if (action.equals("edit") || method.equals("PUT")) return canChange(s, base);
        if (first.equals("new") || first.equals("import") || method.equals("POST")) return canCreate(s, base);
        return true;
    }
}
