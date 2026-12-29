package com.medicore.core;

import com.medicore.data.Table;
import com.medicore.data.Validate;
import com.medicore.web.Html;
import com.medicore.web.NotFoundException;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The "My profile" page for everyone and the "Users" pages for the administrator. */
public final class Accounts {
    private final Users users;
    private final Table<Doctor> doctors;
    private final List<String> departments;

    public Accounts(Users users, Table<Doctor> doctors, List<String> departments) {
        this.users = users;
        this.doctors = doctors;
        this.departments = departments;
    }

    public void register(Router router) {
        router.get("/profile", r -> profile(r, Map.of(), Map.of()));
        router.post("/profile", this::saveProfile);
        router.post("/profile/password", this::changePassword);
        router.get("/users", this::list);
        router.get("/users/new", r -> form(r, 0, Map.of("active", "Yes"), Map.of()));
        router.post("/users/new", r -> saveUser(r, 0));
        router.get("/users/{id}/edit", r -> form(r, r.id(), values(require(r.id())), Map.of()));
        router.post("/users/{id}/edit", r -> saveUser(r, require(r.id()).id()));
    }

    private User require(long id) { return users.find(id).orElseThrow(NotFoundException::new); }

    private static String v(Map<String, String> f, String key) { return f.getOrDefault(key, "").trim(); }

    private static void contact(Map<String, String> errors, Map<String, String> f) {
        Validate.text(errors, "fullName", v(f, "fullName"), 80);
        if (!v(f, "phone").isEmpty()) Validate.phone(errors, "phone", v(f, "phone"));
        if (!v(f, "email").isEmpty()) Validate.email(errors, "email", v(f, "email"));
    }

    private Response profile(Request r, Map<String, String> typed, Map<String, String> errors) {
        User u = r.session().user();
        Map<String, String> f = typed.containsKey("fullName") ? typed
                : Map.of("fullName", u.fullName(), "phone", u.phone(), "email", u.email());
        String body = "<h1>My profile</h1><dl class=\"card\">" + Html.row("Username", u.username())
                + Html.row("Role", u.role()) + (u.department().isEmpty() ? "" : Html.row("Department", u.department()))
                + "</dl><h2>My details</h2><form class=\"card\" method=\"post\" action=\"/profile\">" + Html.csrf(r)
                + Html.field("fullName", "Full name", "text", v(f, "fullName"), errors.get("fullName"), true)
                + Html.field("phone", "Phone", "tel", v(f, "phone"), errors.get("phone"), false)
                + Html.field("email", "Email", "email", v(f, "email"), errors.get("email"), false)
                + "<button>Save details</button></form><h2>Change password</h2>"
                + "<form class=\"card\" method=\"post\" action=\"/profile/password\">" + Html.csrf(r)
                + Html.field("current", "Current password", "password", "", errors.get("current"), true)
                + Html.field("password", "New password", "password", "", errors.get("password"), true)
                + Html.field("confirm", "Repeat new password", "password", "", errors.get("confirm"), true)
                + "<button>Change password</button></form>";
        return Response.html(errors.isEmpty() ? 200 : 422, Html.page(r, "My profile", body));
    }

    private Response saveProfile(Request r) {
        Map<String, String> errors = new LinkedHashMap<>();
        contact(errors, r.form());
        if (!errors.isEmpty()) return profile(r, r.form(), errors);
        User u = require(r.session().user().id());
        User changed = new User(u.id(), u.username(), u.role(), u.salt(), u.hash(), r.form("fullName"),
                r.form("phone"), r.form("email"), u.department(), u.doctorId(), u.active());
        users.save(changed);
        r.session().refresh(changed);
        r.session().flash("Profile saved");
        return Response.redirect("/profile");
    }

    private Response changePassword(Request r) {
        User u = require(r.session().user().id());
        Map<String, String> errors = new LinkedHashMap<>();
        String password = r.form().getOrDefault("password", "");
        if (!users.passwordMatches(u, r.form().getOrDefault("current", ""))) errors.put("current", "Wrong password");
        if (password.length() < 8) errors.put("password", "Use at least 8 characters");
        if (!password.equals(r.form().getOrDefault("confirm", ""))) errors.put("confirm", "Passwords do not match");
        if (!errors.isEmpty()) return profile(r, Map.of(), errors);
        User changed = users.withPassword(u, password);
        users.save(changed);
        r.session().passwordChanged(changed);
        r.session().flash("Password changed");
        return Response.redirect("/profile");
    }

    private Response list(Request r) {
        StringBuilder html = new StringBuilder("<h1>Users</h1><p><a class=\"button\" href=\"/users/new\">New user</a></p>"
                + "<table><thead><tr><th>Username</th><th>Full name</th><th>Role</th><th>Department</th><th>Active</th>"
                + "<th>Actions</th></tr></thead><tbody>");
        for (User u : users.all()) {
            html.append("<tr><td>").append(Html.esc(u.username())).append("</td><td>").append(Html.esc(u.fullName()))
                .append("</td><td>").append(Html.esc(u.role())).append("</td><td>").append(Html.esc(u.department()))
                .append("</td><td>").append(u.active() ? "Yes" : "No").append("</td><td><a href=\"/users/")
                .append(u.id()).append("/edit\">Edit</a></td></tr>");
        }
        return Response.html(Html.page(r, "Users", html.append("</tbody></table>").toString()));
    }

    private static Map<String, String> values(User u) {
        return Map.of("username", u.username(), "fullName", u.fullName(), "role", u.role(),
                "department", u.department(), "doctorId", u.doctorId() == 0 ? "" : Long.toString(u.doctorId()),
                "active", u.active() ? "Yes" : "No");
    }

    private static String optional(String name, String label, List<String[]> options, String value, String error) {
        return Html.selectPairs(name, label, options, value, error).replace(" required>", ">");
    }

    private Response form(Request r, long id, Map<String, String> f, Map<String, String> errors) {
        String title = id == 0 ? "New user" : "Edit user";
        String body = "<h1>" + title + "</h1><form class=\"card\" method=\"post\" action=\""
                + (id == 0 ? "/users/new" : "/users/" + id + "/edit") + "\">" + Html.csrf(r)
                + (id == 0 ? Html.field("username", "Username", "text", v(f, "username"), errors.get("username"), true)
                           : "<p>Username: <strong>" + Html.esc(require(id).username()) + "</strong></p>")
                + Html.field("fullName", "Full name", "text", v(f, "fullName"), errors.get("fullName"), true)
                + Html.field("password", id == 0 ? "Password" : "New password (leave blank to keep)", "password", "",
                        errors.get("password"), id == 0)
                + Html.select("role", "Role", Access.ROLES, v(f, "role"), errors.get("role"))
                + optional("department", "Department (doctors and nurses)",
                        departments.stream().map(d -> new String[]{d, d}).toList(), v(f, "department"), errors.get("department"))
                + optional("doctorId", "Linked doctor record (doctors)",
                        doctors.all().stream().map(d -> new String[]{Long.toString(d.id()), d.name()}).toList(),
                        v(f, "doctorId"), errors.get("doctorId"))
                + Html.select("active", "Can sign in", List.of("Yes", "No"), v(f, "active"), errors.get("active"))
                + "<button>Save</button> <a class=\"button ghost\" href=\"/users\">Cancel</a></form>";
        return Response.html(errors.isEmpty() ? 200 : 422, Html.page(r, title, body));
    }

    private Response saveUser(Request r, long id) {
        synchronized (users) {
            Map<String, String> f = r.form();
            Map<String, String> errors = new LinkedHashMap<>();
            String username = v(f, "username").toLowerCase();
            String password = f.getOrDefault("password", "");
            String role = v(f, "role");
            if (id == 0) {
                if (!username.matches("[a-z0-9._-]{3,30}")) errors.put("username", "Use 3 to 30 letters, numbers, . _ or -");
                else if (users.byName(username).isPresent()) errors.put("username", "Username already exists");
            }
            Validate.text(errors, "fullName", v(f, "fullName"), 80);
            if ((id == 0 || !password.isEmpty()) && password.length() < 8) errors.put("password", "Use at least 8 characters");
            Validate.choice(errors, "role", role, Access.ROLES);
            Validate.choice(errors, "active", v(f, "active"), List.of("Yes", "No"));
            boolean clinical = role.equals("DOCTOR") || role.equals("NURSE");
            String department = clinical ? v(f, "department") : "";
            if (clinical) Validate.choice(errors, "department", department, departments);
            long doctorId = 0;
            if (role.equals("DOCTOR")) {
                String chosen = v(f, "doctorId");
                if (chosen.matches("\\d{1,18}") && doctors.find(Long.parseLong(chosen)).isPresent())
                    doctorId = Long.parseLong(chosen);
                else errors.put("doctorId", "Choose the doctor record. Add one under Doctors first if needed");
            }
            if (id == r.session().user().id() && (!role.equals("ADMIN") || !v(f, "active").equals("Yes")))
                errors.put("role", "You cannot remove your own administrator access");
            if (!errors.isEmpty()) return form(r, id, f, errors);

            User u = id == 0 ? users.create(username, password, role, v(f, "fullName"), department, doctorId) : require(id);
            User changed = new User(u.id(), u.username(), role, u.salt(), u.hash(), v(f, "fullName"), u.phone(),
                    u.email(), department, doctorId, v(f, "active").equals("Yes"));
            if (id != 0 && !password.isEmpty()) changed = users.withPassword(changed, password);
            users.save(changed);
            if (id == r.session().user().id()) r.session().passwordChanged(changed);
            r.session().flash("User saved");
            return Response.redirect("/users");
        }
    }
}
