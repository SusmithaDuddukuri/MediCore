package com.medicore.core;

import com.medicore.data.Table;
import com.medicore.data.Validate;
import com.medicore.web.Html;
import com.medicore.web.Request;
import com.medicore.web.Response;
import com.medicore.web.Router;
import com.medicore.web.Session;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Notifications, settings and the About page. */
public final class Portal {
    private record Pref(long userId, String theme, String accent, String density, String badge, String seen) { }
    private record Notice(String key, String text, String link) { }

    private static final List<String> THEMES = List.of("Light", "Dark");
    private static final List<String> ACCENTS = List.of("Teal", "Blue", "Purple");
    private static final List<String> DENSITIES = List.of("Comfortable", "Compact");
    private static final List<String> BADGE = List.of("Show", "Hide");

    private final Hospital data;
    private final Users users;
    private final Table<Pref> prefs;
    private final Map<String, Boolean> demoCache = new ConcurrentHashMap<>();

    public Portal(Path dir, Hospital data, Users users) {
        this.data = data;
        this.users = users;
        prefs = new Table<>(dir, "core-settings",
                p -> new String[]{Long.toString(p.userId()), p.theme(), p.accent(), p.density(), p.badge(), p.seen()},
                c -> new Pref(Long.parseLong(c[0]), c[1], c[2], c[3], c[4], c[5]));
    }

    private Pref pref(Session s) {
        return prefs.find(s.user().id()).orElse(new Pref(s.user().id(), "Light", "Teal", "Comfortable", "Show", ""));
    }

    /** Called for every signed-in page so the top bar shows the right look and count. */
    public void decorate(Session s) {
        Pref p = pref(s);
        List<String> seen = Arrays.asList(p.seen().split(";"));
        long unread = p.badge().equals("Hide") ? 0 : notices(s).stream().filter(n -> !seen.contains(n.key())).count();
        String look = "theme-" + p.theme() + " accent-" + p.accent() + " density-" + p.density();
        s.chrome(look.toLowerCase(), (int) unread, users.all().size());
    }

    private List<Notice> notices(Session s) {
        List<Notice> list = new ArrayList<>();
        String today = LocalDate.now().toString();
        String tomorrow = LocalDate.now().plusDays(1).toString();
        User u = s.user();
        boolean demo = demoCache.computeIfAbsent(u.hash(), hash -> users.passwordMatches(u, u.username() + "123"));
        if (demo) list.add(new Notice("demo-password", "You are using a demo password. Change it.", "/profile"));
        for (Appointment a : data.appointments().all()) {
            boolean soon = a.date().equals(today) || a.date().equals(tomorrow);
            if (soon && a.status().equals("Booked") && data.sees(s, a)) {
                list.add(new Notice("visit-" + a.id() + "-" + a.date() + a.time(),
                        (a.date().equals(today) ? "Today " : "Tomorrow ") + a.time() + ": " + data.patientLabel(a.patientId())
                                + " with " + data.doctorLabel(a.doctorId()), "/appointments/" + a.id()));
            }
        }
        if (Access.canSee(s, "/bills")) {
            for (Bill b : data.bills().all()) {
                if (b.status().equals("Unpaid")) list.add(new Notice("bill-" + b.id(), "Unpaid bill of " + b.total() + " for "
                        + data.patientLabel(b.patientId()), "/bills/" + b.id()));
            }
        }
        if (s.isAdmin()) {
            users.all().stream().filter(x -> !x.active()).forEach(x -> list.add(new Notice("disabled-" + x.id(),
                    "Account " + x.username() + " is disabled", "/users/" + x.id() + "/edit")));
        }
        return list;
    }

    public void register(Router router) {
        router.get("/notifications", this::inbox);
        router.post("/notifications/read", this::markRead);
        router.get("/settings", r -> settings(r, Map.of()));
        router.post("/settings", this::saveSettings);
        router.get("/about", this::about);
    }

    private Response inbox(Request r) {
        List<String> seen = Arrays.asList(pref(r.session()).seen().split(";"));
        List<Notice> list = notices(r.session());
        StringBuilder html = new StringBuilder("<h1>Notifications</h1>");
        if (list.isEmpty()) html.append("<p class=\"card\">You have no notifications.</p>");
        else html.append("<form method=\"post\" action=\"/notifications/read\">").append(Html.csrf(r))
                 .append("<button>Mark all as read</button></form>");
        for (Notice n : list) {
            html.append("<a class=\"card notice").append(seen.contains(n.key()) ? "" : " unread").append("\" href=\"")
                .append(n.link()).append("\">").append(Html.esc(n.text())).append("</a>");
        }
        return Response.html(Html.page(r, "Notifications", html.toString()));
    }

    private Response markRead(Request r) {
        synchronized (prefs) {
            Pref p = pref(r.session());
            String seen = String.join(";", notices(r.session()).stream().map(Notice::key).toList());
            prefs.save(p.userId(), new Pref(p.userId(), p.theme(), p.accent(), p.density(), p.badge(), seen));
        }
        return Response.redirect("/notifications");
    }

    private Response settings(Request r, Map<String, String> errors) {
        Pref p = pref(r.session());
        String body = "<h1>Settings</h1><form class=\"card narrow\" method=\"post\" action=\"/settings\">" + Html.csrf(r)
                + Html.select("theme", "Theme", THEMES, p.theme(), errors.get("theme"))
                + Html.select("accent", "Accent colour", ACCENTS, p.accent(), errors.get("accent"))
                + Html.select("density", "Table spacing", DENSITIES, p.density(), errors.get("density"))
                + Html.select("badge", "Notification count on the bell", BADGE, p.badge(), errors.get("badge"))
                + "<button>Save settings</button></form><p><a href=\"/profile\">Change your details or password</a></p>";
        return Response.html(errors.isEmpty() ? 200 : 422, Html.page(r, "Settings", body));
    }

    private Response saveSettings(Request r) {
        Map<String, String> errors = new LinkedHashMap<>();
        Validate.choice(errors, "theme", r.form("theme"), THEMES);
        Validate.choice(errors, "accent", r.form("accent"), ACCENTS);
        Validate.choice(errors, "density", r.form("density"), DENSITIES);
        Validate.choice(errors, "badge", r.form("badge"), BADGE);
        if (!errors.isEmpty()) return settings(r, errors);
        synchronized (prefs) {
            Pref p = pref(r.session());
            prefs.save(p.userId(), new Pref(p.userId(), r.form("theme"), r.form("accent"), r.form("density"),
                    r.form("badge"), p.seen()));
        }
        r.session().flash("Settings saved");
        return Response.redirect("/settings");
    }

    private Response about(Request r) {
        Session s = r.session();
        StringBuilder rows = new StringBuilder();
        for (String[] area : new String[][]{{"Patients", "/patients"}, {"Doctors", "/doctors"},
                {"Appointments", "/appointments"}, {"Billing", "/bills"}}) {
            String level = switch (Access.of(s, area[1])) {
                case EDIT -> "Add and change";
                case VIEW -> "View only";
                default -> "No access";
            };
            rows.append("<tr><td>").append(area[0]).append("</td><td>").append(level).append("</td></tr>");
        }
        String body = "<h1>About MediCore</h1><div class=\"card\"><p>MediCore is a hospital management system for patients, "
                + "appointments, billing and department records.</p><p>Built with plain Java. It is a demonstration project: "
                + "do not store real patient data in it.</p><p>Version 2.0</p></div><h2>Your access as " + Html.esc(s.role())
                + "</h2><table><thead><tr><th>Area</th><th>Rights</th></tr></thead><tbody>" + rows + "</tbody></table>";
        return Response.html(Html.page(r, "About", body));
    }
}
