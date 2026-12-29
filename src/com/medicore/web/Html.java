package com.medicore.web;

import com.medicore.core.Access;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Page layout and small HTML building blocks. Every value is escaped here. */
public final class Html {
    private Html() { }

    public static String esc(Object value) {
        if (value == null) return "";
        return value.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    public static String url(String value) { return URLEncoder.encode(value, StandardCharsets.UTF_8); }

    public static String page(Request request, String title, String body) {
        Session s = request.session();
        StringBuilder out = new StringBuilder("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"utf-8\">")
                .append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
                .append("<title>").append(esc(title)).append(" | MediCore</title>")
                .append("<link rel=\"stylesheet\" href=\"/static/app.css\"></head>");
        if (s == null) {
            out.append("<body class=\"signin\"><main>");
        } else {
            out.append("<body class=\"").append(s.look()).append(" role-").append(s.role().toLowerCase()).append("\">");
            sidebar(out, request, s);
            topbar(out, request, s);
            out.append("<main>");
            String flash = s.takeFlash();
            if (flash != null) out.append("<p class=\"flash\">").append(esc(flash)).append("</p>");
        }
        return out.append(body).append("</main><script src=\"/static/app.js\"></script></body></html>").toString();
    }

    private static void sidebar(StringBuilder out, Request r, Session s) {
        boolean doctor = s.role().equals("DOCTOR"), nurse = s.role().equals("NURSE");
        String own = "/departments/" + s.user().department().toLowerCase().replace(' ', '-');
        out.append("<aside><a class=\"brand\" href=\"/\">&#10010; MediCore</a><nav>").append(nav(r, "/", "Dashboard"))
           .append(nav(r, "/patients", doctor ? "My patients" : "Patients"));
        if (Access.canSee(s, "/doctors")) out.append(nav(r, "/doctors", "Doctors"));
        out.append(nav(r, "/appointments", doctor ? "My appointments" : nurse ? "Ward visits" : "Appointments"));
        if (Access.canSee(s, "/bills")) out.append(nav(r, "/bills", "Billing"));
        if (doctor) out.append(nav(r, own, "My department"));
        else if (nurse) out.append(nav(r, own, "My ward"));
        else out.append(nav(r, "/departments", s.isAdmin() ? "Departments" : "Front-desk registers"));
        if (s.isAdmin()) out.append(nav(r, "/users", "Users"));
        out.append(nav(r, "/about", "About")).append("</nav></aside>");
    }

    private static void topbar(StringBuilder out, Request r, Session s) {
        out.append("<header><a class=\"icon\" href=\"/notifications\" title=\"Notifications\" aria-label=\"Notifications\">")
           .append("<svg viewBox=\"0 0 24 24\"><path d=\"M6 16V10a6 6 0 0 1 12 0v6l2 2H4zM10 21h4\"/></svg>");
        if (s.unread() > 0) out.append("<span class=\"badge\">").append(s.unread()).append("</span>");
        out.append("</a><a class=\"icon\" href=\"/settings\" title=\"Settings\" aria-label=\"Settings\">")
           .append("<svg viewBox=\"0 0 24 24\"><circle cx=\"12\" cy=\"12\" r=\"3.5\"/><path d=\"M12 2v4M12 18v4M2 12h4M18 12h4")
           .append("M5 5l3 3M16 16l3 3M19 5l-3 3M8 16l-3 3\"/></svg></a>")
           .append("<a class=\"who\" href=\"/profile\" title=\"My profile\"><span class=\"avatar\">")
           .append(esc(s.user().fullName().substring(0, 1).toUpperCase())).append("</span><span>")
           .append(esc(s.user().fullName())).append("<small>").append(esc(s.role())).append("</small></span></a>")
           .append("<form method=\"post\" action=\"/logout\">").append(csrf(r))
           .append("<button class=\"ghost\">Log out</button></form></header>");
    }

    private static String nav(Request request, String href, String label) {
        boolean active = href.equals("/") ? request.path().equals("/") : request.path().startsWith(href);
        return "<a href=\"" + href + "\"" + (active ? " class=\"active\"" : "") + ">" + label + "</a>";
    }

    public static String csrf(Request request) {
        return "<input type=\"hidden\" name=\"_csrf\" value=\"" + esc(request.session().csrf()) + "\">";
    }

    public static String field(String name, String label, String type, String value, String error, boolean required) {
        String req = required ? " required" : "";
        String step = type.equals("number") ? " step=\"any\"" : "";
        String control = type.equals("textarea")
                ? "<textarea id=\"" + name + "\" name=\"" + name + "\" rows=\"3\"" + req + ">" + esc(value) + "</textarea>"
                : "<input id=\"" + name + "\" name=\"" + name + "\" type=\"" + type + "\"" + step
                        + " value=\"" + esc(value) + "\"" + req + ">";
        return wrap(name, label, control, error);
    }

    public static String select(String name, String label, List<String> options, String value, String error) {
        StringBuilder control = new StringBuilder("<select id=\"" + name + "\" name=\"" + name + "\" required>")
                .append("<option value=\"\">Choose...</option>");
        for (String option : options) {
            control.append("<option value=\"").append(esc(option)).append('"')
                   .append(option.equals(value) ? " selected" : "").append('>').append(esc(option)).append("</option>");
        }
        return wrap(name, label, control.append("</select>").toString(), error);
    }

    /** Select whose stored value differs from the label shown (for example a patient id). */
    public static String selectPairs(String name, String label, List<String[]> options, String value, String error) {
        StringBuilder control = new StringBuilder("<select id=\"" + name + "\" name=\"" + name + "\" required>")
                .append("<option value=\"\">Choose...</option>");
        for (String[] option : options) {
            control.append("<option value=\"").append(esc(option[0])).append('"')
                   .append(option[0].equals(value) ? " selected" : "").append('>').append(esc(option[1])).append("</option>");
        }
        return wrap(name, label, control.append("</select>").toString(), error);
    }

    private static String wrap(String name, String label, String control, String error) {
        return "<div class=\"field\"><label for=\"" + name + "\">" + esc(label) + "</label>" + control
                + (error == null ? "" : "<small class=\"error\">" + esc(error) + "</small>") + "</div>";
    }

    public static String row(String label, Object value) {
        return "<dt>" + esc(label) + "</dt><dd>" + esc(value) + "</dd>";
    }

    public static String postButton(Request request, String action, String label, String cssClass, String confirm) {
        return "<form class=\"inline\" method=\"post\" action=\"" + esc(action) + "\""
                + (confirm == null ? "" : " data-confirm=\"" + esc(confirm) + "\"") + ">" + csrf(request)
                + "<button class=\"" + cssClass + "\">" + esc(label) + "</button></form>";
    }

    public static String sortHeader(String base, Request request, String key, String label) {
        boolean current = key.equals(request.query("sort"));
        boolean descending = current && "desc".equals(request.query("dir"));
        String next = current && !descending ? "desc" : "asc";
        String arrow = current ? (descending ? " \u2193" : " \u2191") : "";
        return "<th><a href=\"" + base + "?" + keep(request, "sort", "dir", "page") + "sort=" + key + "&amp;dir=" + next
                + "\">" + esc(label) + arrow + "</a></th>";
    }

    /** Current query parameters, minus the ones about to be replaced. */
    private static String keep(Request request, String... drop) {
        StringBuilder out = new StringBuilder();
        List<String> dropped = List.of(drop);
        request.query().forEach((key, value) -> {
            if (!dropped.contains(key)) out.append(url(key)).append('=').append(url(value)).append("&amp;");
        });
        return out.toString();
    }

    public static String toolbar(String base, Request request, String newLabel, boolean export) {
        return "<div class=\"toolbar\"><form method=\"get\" action=\"" + base + "\">"
                + "<input name=\"q\" placeholder=\"Search\" value=\"" + esc(request.query("q")) + "\">"
                + "<button>Search</button> <a class=\"button ghost\" href=\"" + base + "\">Clear</a></form><span>"
                + (export ? "<a class=\"button ghost\" href=\"" + base + "/export.csv\">Export CSV</a> " : "")
                + (Access.canCreate(request.session(), base)
                        ? "<a class=\"button\" href=\"" + base + "/new\">" + esc(newLabel) + "</a>" : "")
                + "</span></div>";
    }

    public static String pager(String base, Request request, int page, int pages, int total) {
        String common = base + "?" + keep(request, "page") + "page=";
        return "<div class=\"pager\">" + total + " record(s). Page " + page + " of " + pages + " "
                + (page > 1 ? "<a href=\"" + common + (page - 1) + "\">Previous</a> " : "")
                + (page < pages ? "<a href=\"" + common + (page + 1) + "\">Next</a>" : "") + "</div>";
    }
}
