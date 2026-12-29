package com.medicore.modules.infectiousdisease.followup;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for follow-ups. */
final class InfectiousDiseaseFollowUpViews {
    static final String BASE = "/departments/infectious-disease/follow-ups";

    private InfectiousDiseaseFollowUpViews() { }

    static String list(Request request, Page<InfectiousDiseaseFollowUp> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease follow-ups</h1>");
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
        html.append("<div class=\"field\"><label>Mode</label><select name=\"mode\"><option value=\"\">All</option>");
        for (String option : InfectiousDiseaseFollowUpService.MODE_OPTIONS) {
            html.append("<option")
                    .append(option.equals(request.query("mode")) ? " selected" : "")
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
                "patientName",
                "Patient name"));
        html.append(Html.sortHeader(BASE, request,
                "dueOn",
                "Due on"));
        html.append(Html.sortHeader(BASE, request,
                "doctor",
                "Doctor"));
        html.append(Html.sortHeader(BASE, request,
                "mode",
                "Mode"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseFollowUp row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.patientName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.dueOn()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.doctor()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.mode()))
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
        return Html.page(request, "Follow-ups", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseFollowUp row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Follow-ups #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Patient name",
                row.patientName()));
        html.append(Html.row("Due on",
                row.dueOn()));
        html.append(Html.row("Doctor",
                row.doctor()));
        html.append(Html.row("Mode",
                row.mode()));
        html.append(Html.row("Phone",
                row.phone()));
        html.append(Html.row("Email",
                row.email()));
        html.append(Html.row("Contact attempts",
                row.attempts()));
        html.append(Html.row("Notes",
                row.notes()));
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
        return Html.page(request, "Follow-ups", html.toString());
    }

    static String print(Request request, InfectiousDiseaseFollowUp row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Follow-ups, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Patient name</th><td>")
                .append(Html.esc(row.patientName()))
                .append("</td></tr>");
        html.append("<tr><th>Due on</th><td>")
                .append(Html.esc(row.dueOn()))
                .append("</td></tr>");
        html.append("<tr><th>Doctor</th><td>")
                .append(Html.esc(row.doctor()))
                .append("</td></tr>");
        html.append("<tr><th>Mode</th><td>")
                .append(Html.esc(row.mode()))
                .append("</td></tr>");
        html.append("<tr><th>Phone</th><td>")
                .append(Html.esc(row.phone()))
                .append("</td></tr>");
        html.append("<tr><th>Email</th><td>")
                .append(Html.esc(row.email()))
                .append("</td></tr>");
        html.append("<tr><th>Contact attempts</th><td>")
                .append(Html.esc(row.attempts()))
                .append("</td></tr>");
        html.append("<tr><th>Notes</th><td>")
                .append(Html.esc(row.notes()))
                .append("</td></tr>");
        html.append("</tbody></table><p>Signature: ____________________</p>");
        html.append("<p class=\"noprint\">Use your browser's Print command (Ctrl+P).</p>");
        return Html.page(request, "Print", html.toString());
    }

    static String form(Request request, long id, Map<String, String> values, Map<String, String> errors) {
        String title = id == 0 ? "New entry" : "Edit entry";
        String action = id == 0 ? BASE + "/new" : BASE + "/" + id + "/edit";
        StringBuilder html = new StringBuilder();
        html.append("<h1>").append(title).append(" - Follow-ups</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("patientName",
                "Patient name",
                "text",
                values.getOrDefault("patientName", ""),
                errors.get("patientName"),
                true));
        html.append(Html.field("dueOn",
                "Due on",
                "date",
                values.getOrDefault("dueOn", ""),
                errors.get("dueOn"),
                true));
        html.append(Html.field("doctor",
                "Doctor",
                "text",
                values.getOrDefault("doctor", ""),
                errors.get("doctor"),
                true));
        html.append(Html.select("mode", "Mode",
                InfectiousDiseaseFollowUpService.MODE_OPTIONS,
                values.getOrDefault("mode", ""),
                errors.get("mode")));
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
        html.append(Html.field("attempts",
                "Contact attempts",
                "number",
                values.getOrDefault("attempts", ""),
                errors.get("attempts"),
                true));
        html.append(Html.field("notes",
                "Notes",
                "textarea",
                values.getOrDefault("notes", ""),
                errors.get("notes"),
                true));
        html.append("<button>Save</button> ");
        html.append("<a class=\"button ghost\" href=\"").append(BASE).append("\">Cancel</a></form>");
        return Html.page(request, title, html.toString());
    }
}
