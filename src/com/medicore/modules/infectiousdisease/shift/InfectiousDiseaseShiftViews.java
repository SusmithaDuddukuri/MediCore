package com.medicore.modules.infectiousdisease.shift;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for staff roster. */
final class InfectiousDiseaseShiftViews {
    static final String BASE = "/departments/infectious-disease/staff-roster";

    private InfectiousDiseaseShiftViews() { }

    static String list(Request request, Page<InfectiousDiseaseShift> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease staff roster</h1>");
        html.append(Html.toolbar(BASE, request, "New entry", true));
        html.append("<p><a href=\"").append(BASE).append("/report\">Report</a> | ");
        if (Access.canCreate(request.session(), BASE)) {
            html.append("<a href=\"").append(BASE).append("/import\">Import CSV</a>");
        }
        html.append("</p>");
        html.append("<form class=\"filters\" method=\"get\" action=\"").append(BASE).append("\">");
        html.append("<input type=\"hidden\" name=\"q\" value=\"")
                .append(Html.esc(request.query("q")))
                .append("\">");
        html.append("<div class=\"field\"><label>Role</label><select name=\"role\"><option value=\"\">All</option>");
        for (String option : InfectiousDiseaseShiftService.ROLE_OPTIONS) {
            html.append("<option")
                    .append(option.equals(request.query("role")) ? " selected" : "")
                    .append('>')
                    .append(Html.esc(option))
                    .append("</option>");
        }
        html.append("</select></div>");
        html.append("<div class=\"field\"><label>Shift</label><select name=\"shift\"><option value=\"\">All</option>");
        for (String option : InfectiousDiseaseShiftService.SHIFT_OPTIONS) {
            html.append("<option")
                    .append(option.equals(request.query("shift")) ? " selected" : "")
                    .append('>')
                    .append(Html.esc(option))
                    .append("</option>");
        }
        html.append("</select></div>");
        html.append("<div class=\"field\"><label>From date</label><input type=\"date\" name=\"from\" value=\"")
                .append(Html.esc(request.query("from")))
                .append("\"></div>");
        html.append("<div class=\"field\"><label>To date</label><input type=\"date\" name=\"to\" value=\"")
                .append(Html.esc(request.query("to")))
                .append("\"></div>");
        html.append("<button>Apply filters</button></form>");
        html.append("<table><thead><tr>");
        html.append(Html.sortHeader(BASE, request,
                "staffName",
                "Staff name"));
        html.append(Html.sortHeader(BASE, request,
                "role",
                "Role"));
        html.append(Html.sortHeader(BASE, request,
                "shiftDate",
                "Shift date"));
        html.append(Html.sortHeader(BASE, request,
                "shift",
                "Shift"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseShift row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.staffName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.role()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.shiftDate()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.shift()))
                    .append("</td>");
            html.append("<td><a href=\"").append(BASE).append('/').append(row.id()).append("\">View</a> ");
            if (Access.canChange(request.session(), BASE)) {
                html.append("<a href=\"").append(BASE).append('/').append(row.id()).append("/edit\">Edit</a>");
            }
            html.append("</td></tr>");
        }
        if (page.items().isEmpty()) {
            html.append("<tr><td colspan=\"5\">No records found</td></tr>");
        }
        html.append("</tbody></table>");
        html.append(Html.pager(BASE, request, page.number(), page.pages(), page.total()));
        return Html.page(request, "Staff roster", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseShift row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Staff roster #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Staff name",
                row.staffName()));
        html.append(Html.row("Role",
                row.role()));
        html.append(Html.row("Shift date",
                row.shiftDate()));
        html.append(Html.row("Shift",
                row.shift()));
        html.append(Html.row("Hours",
                row.hours()));
        html.append(Html.row("Phone",
                row.phone()));
        html.append(Html.row("Email",
                row.email()));
        html.append(Html.row("Remarks",
                row.remarks()));
        html.append("</dl><p>");
        if (Access.canChange(request.session(), BASE)) {
            html.append("<a class=\"button\" href=\"").append(BASE).append('/').append(row.id()).append("/edit\">Edit</a> ");
        }
        html.append("<a class=\"button ghost\" href=\"").append(BASE).append("\">Back to list</a> ");
        html.append("<a class=\"button ghost\" href=\"").append(BASE).append('/').append(row.id()).append("/print\">Print view</a> ");
        if (request.session().isAdmin()) {
            html.append(Html.postButton(request, BASE + "/" + row.id() + "/delete", "Delete", "danger",
                    "Delete this entry?"));
        }
        html.append("</p>");
        return Html.page(request, "Staff roster", html.toString());
    }

    static String print(Request request, InfectiousDiseaseShift row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Staff roster, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Staff name</th><td>")
                .append(Html.esc(row.staffName()))
                .append("</td></tr>");
        html.append("<tr><th>Role</th><td>")
                .append(Html.esc(row.role()))
                .append("</td></tr>");
        html.append("<tr><th>Shift date</th><td>")
                .append(Html.esc(row.shiftDate()))
                .append("</td></tr>");
        html.append("<tr><th>Shift</th><td>")
                .append(Html.esc(row.shift()))
                .append("</td></tr>");
        html.append("<tr><th>Hours</th><td>")
                .append(Html.esc(row.hours()))
                .append("</td></tr>");
        html.append("<tr><th>Phone</th><td>")
                .append(Html.esc(row.phone()))
                .append("</td></tr>");
        html.append("<tr><th>Email</th><td>")
                .append(Html.esc(row.email()))
                .append("</td></tr>");
        html.append("<tr><th>Remarks</th><td>")
                .append(Html.esc(row.remarks()))
                .append("</td></tr>");
        html.append("</tbody></table><p>Signature: ____________________</p>");
        html.append("<p class=\"noprint\">Use your browser's Print command (Ctrl+P).</p>");
        return Html.page(request, "Print", html.toString());
    }

    static String form(Request request, long id, Map<String, String> values, Map<String, String> errors) {
        String title = id == 0 ? "New entry" : "Edit entry";
        String action = id == 0 ? BASE + "/new" : BASE + "/" + id + "/edit";
        StringBuilder html = new StringBuilder();
        html.append("<h1>").append(title).append(" - Staff roster</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("staffName",
                "Staff name",
                "text",
                values.getOrDefault("staffName", ""),
                errors.get("staffName"),
                true));
        html.append(Html.select("role", "Role",
                InfectiousDiseaseShiftService.ROLE_OPTIONS,
                values.getOrDefault("role", ""),
                errors.get("role")));
        html.append(Html.field("shiftDate",
                "Shift date",
                "date",
                values.getOrDefault("shiftDate", ""),
                errors.get("shiftDate"),
                true));
        html.append(Html.select("shift", "Shift",
                InfectiousDiseaseShiftService.SHIFT_OPTIONS,
                values.getOrDefault("shift", ""),
                errors.get("shift")));
        html.append(Html.field("hours",
                "Hours",
                "number",
                values.getOrDefault("hours", ""),
                errors.get("hours"),
                true));
        html.append(Html.field("phone",
                "Phone",
                "tel",
                values.getOrDefault("phone", ""),
                errors.get("phone"),
                true));
        html.append(Html.field("email",
                "Email",
                "email",
                values.getOrDefault("email", ""),
                errors.get("email"),
                true));
        html.append(Html.field("remarks",
                "Remarks",
                "textarea",
                values.getOrDefault("remarks", ""),
                errors.get("remarks"),
                true));
        html.append("<button>Save</button> ");
        html.append("<a class=\"button ghost\" href=\"").append(BASE).append("\">Cancel</a></form>");
        return Html.page(request, title, html.toString());
    }
}
