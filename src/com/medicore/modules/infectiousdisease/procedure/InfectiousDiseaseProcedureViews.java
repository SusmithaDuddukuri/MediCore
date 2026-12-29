package com.medicore.modules.infectiousdisease.procedure;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for procedures. */
final class InfectiousDiseaseProcedureViews {
    static final String BASE = "/departments/infectious-disease/procedures";

    private InfectiousDiseaseProcedureViews() { }

    static String list(Request request, Page<InfectiousDiseaseProcedure> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease procedures</h1>");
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
        html.append("<div class=\"field\"><label>Consent</label><select name=\"consent\"><option value=\"\">All</option>");
        for (String option : InfectiousDiseaseProcedureService.CONSENT_OPTIONS) {
            html.append("<option")
                    .append(option.equals(request.query("consent")) ? " selected" : "")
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
                "procedureName",
                "Procedure name"));
        html.append(Html.sortHeader(BASE, request,
                "scheduledOn",
                "Scheduled on"));
        html.append(Html.sortHeader(BASE, request,
                "surgeon",
                "Surgeon"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseProcedure row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.patientName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.procedureName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.scheduledOn()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.surgeon()))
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
        return Html.page(request, "Procedures", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseProcedure row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Procedures #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Patient name",
                row.patientName()));
        html.append(Html.row("Procedure name",
                row.procedureName()));
        html.append(Html.row("Scheduled on",
                row.scheduledOn()));
        html.append(Html.row("Surgeon",
                row.surgeon()));
        html.append(Html.row("Theatre number",
                row.theatre()));
        html.append(Html.row("Estimate",
                row.estimate()));
        html.append(Html.row("Consent",
                row.consent()));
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
        return Html.page(request, "Procedures", html.toString());
    }

    static String print(Request request, InfectiousDiseaseProcedure row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Procedures, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Patient name</th><td>")
                .append(Html.esc(row.patientName()))
                .append("</td></tr>");
        html.append("<tr><th>Procedure name</th><td>")
                .append(Html.esc(row.procedureName()))
                .append("</td></tr>");
        html.append("<tr><th>Scheduled on</th><td>")
                .append(Html.esc(row.scheduledOn()))
                .append("</td></tr>");
        html.append("<tr><th>Surgeon</th><td>")
                .append(Html.esc(row.surgeon()))
                .append("</td></tr>");
        html.append("<tr><th>Theatre number</th><td>")
                .append(Html.esc(row.theatre()))
                .append("</td></tr>");
        html.append("<tr><th>Estimate</th><td>")
                .append(Html.esc(row.estimate()))
                .append("</td></tr>");
        html.append("<tr><th>Consent</th><td>")
                .append(Html.esc(row.consent()))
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
        html.append("<h1>").append(title).append(" - Procedures</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("patientName",
                "Patient name",
                "text",
                values.getOrDefault("patientName", ""),
                errors.get("patientName"),
                true));
        html.append(Html.field("procedureName",
                "Procedure name",
                "text",
                values.getOrDefault("procedureName", ""),
                errors.get("procedureName"),
                true));
        html.append(Html.field("scheduledOn",
                "Scheduled on",
                "date",
                values.getOrDefault("scheduledOn", ""),
                errors.get("scheduledOn"),
                true));
        html.append(Html.field("surgeon",
                "Surgeon",
                "text",
                values.getOrDefault("surgeon", ""),
                errors.get("surgeon"),
                true));
        html.append(Html.field("theatre",
                "Theatre number",
                "number",
                values.getOrDefault("theatre", ""),
                errors.get("theatre"),
                true));
        html.append(Html.field("estimate",
                "Estimate",
                "number",
                values.getOrDefault("estimate", ""),
                errors.get("estimate"),
                true));
        html.append(Html.select("consent", "Consent",
                InfectiousDiseaseProcedureService.CONSENT_OPTIONS,
                values.getOrDefault("consent", ""),
                errors.get("consent")));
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
