package com.medicore.modules.infectiousdisease.admission;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for admissions. */
final class InfectiousDiseaseAdmissionViews {
    static final String BASE = "/departments/infectious-disease/admissions";

    private InfectiousDiseaseAdmissionViews() { }

    static String list(Request request, Page<InfectiousDiseaseAdmission> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease admissions</h1>");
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
        html.append("<div class=\"field\"><label>Priority</label><select name=\"priority\"><option value=\"\">All</option>");
        for (String option : InfectiousDiseaseAdmissionService.PRIORITY_OPTIONS) {
            html.append("<option")
                    .append(option.equals(request.query("priority")) ? " selected" : "")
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
                "admittedOn",
                "Admitted on"));
        html.append(Html.sortHeader(BASE, request,
                "ward",
                "Ward"));
        html.append(Html.sortHeader(BASE, request,
                "bedNumber",
                "Bed number"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseAdmission row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.patientName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.admittedOn()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.ward()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.bedNumber()))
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
        return Html.page(request, "Admissions", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseAdmission row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Admissions #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Patient name",
                row.patientName()));
        html.append(Html.row("Admitted on",
                row.admittedOn()));
        html.append(Html.row("Ward",
                row.ward()));
        html.append(Html.row("Bed number",
                row.bedNumber()));
        html.append(Html.row("Priority",
                row.priority()));
        html.append(Html.row("Contact phone",
                row.contactPhone()));
        html.append(Html.row("Reason",
                row.reason()));
        html.append(Html.row("Deposit",
                row.deposit()));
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
        return Html.page(request, "Admissions", html.toString());
    }

    static String print(Request request, InfectiousDiseaseAdmission row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Admissions, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Patient name</th><td>")
                .append(Html.esc(row.patientName()))
                .append("</td></tr>");
        html.append("<tr><th>Admitted on</th><td>")
                .append(Html.esc(row.admittedOn()))
                .append("</td></tr>");
        html.append("<tr><th>Ward</th><td>")
                .append(Html.esc(row.ward()))
                .append("</td></tr>");
        html.append("<tr><th>Bed number</th><td>")
                .append(Html.esc(row.bedNumber()))
                .append("</td></tr>");
        html.append("<tr><th>Priority</th><td>")
                .append(Html.esc(row.priority()))
                .append("</td></tr>");
        html.append("<tr><th>Contact phone</th><td>")
                .append(Html.esc(row.contactPhone()))
                .append("</td></tr>");
        html.append("<tr><th>Reason</th><td>")
                .append(Html.esc(row.reason()))
                .append("</td></tr>");
        html.append("<tr><th>Deposit</th><td>")
                .append(Html.esc(row.deposit()))
                .append("</td></tr>");
        html.append("</tbody></table><p>Signature: ____________________</p>");
        html.append("<p class=\"noprint\">Use your browser's Print command (Ctrl+P).</p>");
        return Html.page(request, "Print", html.toString());
    }

    static String form(Request request, long id, Map<String, String> values, Map<String, String> errors) {
        String title = id == 0 ? "New entry" : "Edit entry";
        String action = id == 0 ? BASE + "/new" : BASE + "/" + id + "/edit";
        StringBuilder html = new StringBuilder();
        html.append("<h1>").append(title).append(" - Admissions</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("patientName",
                "Patient name",
                "text",
                values.getOrDefault("patientName", ""),
                errors.get("patientName"),
                true));
        html.append(Html.field("admittedOn",
                "Admitted on",
                "date",
                values.getOrDefault("admittedOn", ""),
                errors.get("admittedOn"),
                true));
        html.append(Html.field("ward",
                "Ward",
                "text",
                values.getOrDefault("ward", ""),
                errors.get("ward"),
                true));
        html.append(Html.field("bedNumber",
                "Bed number",
                "number",
                values.getOrDefault("bedNumber", ""),
                errors.get("bedNumber"),
                true));
        html.append(Html.select("priority", "Priority",
                InfectiousDiseaseAdmissionService.PRIORITY_OPTIONS,
                values.getOrDefault("priority", ""),
                errors.get("priority")));
        html.append(Html.field("contactPhone",
                "Contact phone",
                "tel",
                values.getOrDefault("contactPhone", ""),
                errors.get("contactPhone"),
                true));
        html.append(Html.field("reason",
                "Reason",
                "textarea",
                values.getOrDefault("reason", ""),
                errors.get("reason"),
                true));
        html.append(Html.field("deposit",
                "Deposit",
                "number",
                values.getOrDefault("deposit", ""),
                errors.get("deposit"),
                true));
        html.append("<button>Save</button> ");
        html.append("<a class=\"button ghost\" href=\"").append(BASE).append("\">Cancel</a></form>");
        return Html.page(request, title, html.toString());
    }
}
