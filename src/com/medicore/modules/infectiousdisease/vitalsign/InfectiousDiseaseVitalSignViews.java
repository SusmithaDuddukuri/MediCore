package com.medicore.modules.infectiousdisease.vitalsign;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for vital signs. */
final class InfectiousDiseaseVitalSignViews {
    static final String BASE = "/departments/infectious-disease/vitals";

    private InfectiousDiseaseVitalSignViews() { }

    static String list(Request request, Page<InfectiousDiseaseVitalSign> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease vital signs</h1>");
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
                "recordedOn",
                "Recorded on"));
        html.append(Html.sortHeader(BASE, request,
                "pulse",
                "Pulse"));
        html.append(Html.sortHeader(BASE, request,
                "systolic",
                "Systolic pressure"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseVitalSign row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.patientName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.recordedOn()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.pulse()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.systolic()))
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
        return Html.page(request, "Vital signs", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseVitalSign row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Vital signs #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Patient name",
                row.patientName()));
        html.append(Html.row("Recorded on",
                row.recordedOn()));
        html.append(Html.row("Pulse",
                row.pulse()));
        html.append(Html.row("Systolic pressure",
                row.systolic()));
        html.append(Html.row("Diastolic pressure",
                row.diastolic()));
        html.append(Html.row("Oxygen percent",
                row.oxygen()));
        html.append(Html.row("Recorded by",
                row.recordedBy()));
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
        return Html.page(request, "Vital signs", html.toString());
    }

    static String print(Request request, InfectiousDiseaseVitalSign row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Vital signs, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Patient name</th><td>")
                .append(Html.esc(row.patientName()))
                .append("</td></tr>");
        html.append("<tr><th>Recorded on</th><td>")
                .append(Html.esc(row.recordedOn()))
                .append("</td></tr>");
        html.append("<tr><th>Pulse</th><td>")
                .append(Html.esc(row.pulse()))
                .append("</td></tr>");
        html.append("<tr><th>Systolic pressure</th><td>")
                .append(Html.esc(row.systolic()))
                .append("</td></tr>");
        html.append("<tr><th>Diastolic pressure</th><td>")
                .append(Html.esc(row.diastolic()))
                .append("</td></tr>");
        html.append("<tr><th>Oxygen percent</th><td>")
                .append(Html.esc(row.oxygen()))
                .append("</td></tr>");
        html.append("<tr><th>Recorded by</th><td>")
                .append(Html.esc(row.recordedBy()))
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
        html.append("<h1>").append(title).append(" - Vital signs</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("patientName",
                "Patient name",
                "text",
                values.getOrDefault("patientName", ""),
                errors.get("patientName"),
                true));
        html.append(Html.field("recordedOn",
                "Recorded on",
                "date",
                values.getOrDefault("recordedOn", ""),
                errors.get("recordedOn"),
                true));
        html.append(Html.field("pulse",
                "Pulse",
                "number",
                values.getOrDefault("pulse", ""),
                errors.get("pulse"),
                true));
        html.append(Html.field("systolic",
                "Systolic pressure",
                "number",
                values.getOrDefault("systolic", ""),
                errors.get("systolic"),
                true));
        html.append(Html.field("diastolic",
                "Diastolic pressure",
                "number",
                values.getOrDefault("diastolic", ""),
                errors.get("diastolic"),
                true));
        html.append(Html.field("oxygen",
                "Oxygen percent",
                "number",
                values.getOrDefault("oxygen", ""),
                errors.get("oxygen"),
                true));
        html.append(Html.field("recordedBy",
                "Recorded by",
                "text",
                values.getOrDefault("recordedBy", ""),
                errors.get("recordedBy"),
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
