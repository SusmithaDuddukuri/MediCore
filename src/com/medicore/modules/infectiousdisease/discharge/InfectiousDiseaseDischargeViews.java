package com.medicore.modules.infectiousdisease.discharge;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for discharges. */
final class InfectiousDiseaseDischargeViews {
    static final String BASE = "/departments/infectious-disease/discharges";

    private InfectiousDiseaseDischargeViews() { }

    static String list(Request request, Page<InfectiousDiseaseDischarge> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease discharges</h1>");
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
        html.append("<div class=\"field\"><label>Outcome</label><select name=\"outcome\"><option value=\"\">All</option>");
        for (String option : InfectiousDiseaseDischargeService.OUTCOME_OPTIONS) {
            html.append("<option")
                    .append(option.equals(request.query("outcome")) ? " selected" : "")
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
                "dischargedOn",
                "Discharged on"));
        html.append(Html.sortHeader(BASE, request,
                "doctor",
                "Doctor"));
        html.append(Html.sortHeader(BASE, request,
                "outcome",
                "Outcome"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseDischarge row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.patientName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.dischargedOn()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.doctor()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.outcome()))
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
        return Html.page(request, "Discharges", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseDischarge row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Discharges #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Patient name",
                row.patientName()));
        html.append(Html.row("Discharged on",
                row.dischargedOn()));
        html.append(Html.row("Doctor",
                row.doctor()));
        html.append(Html.row("Outcome",
                row.outcome()));
        html.append(Html.row("Follow-up in days",
                row.followUpDays()));
        html.append(Html.row("Final amount",
                row.finalAmount()));
        html.append(Html.row("Contact phone",
                row.contactPhone()));
        html.append(Html.row("Summary",
                row.summary()));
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
        return Html.page(request, "Discharges", html.toString());
    }

    static String print(Request request, InfectiousDiseaseDischarge row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Discharges, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Patient name</th><td>")
                .append(Html.esc(row.patientName()))
                .append("</td></tr>");
        html.append("<tr><th>Discharged on</th><td>")
                .append(Html.esc(row.dischargedOn()))
                .append("</td></tr>");
        html.append("<tr><th>Doctor</th><td>")
                .append(Html.esc(row.doctor()))
                .append("</td></tr>");
        html.append("<tr><th>Outcome</th><td>")
                .append(Html.esc(row.outcome()))
                .append("</td></tr>");
        html.append("<tr><th>Follow-up in days</th><td>")
                .append(Html.esc(row.followUpDays()))
                .append("</td></tr>");
        html.append("<tr><th>Final amount</th><td>")
                .append(Html.esc(row.finalAmount()))
                .append("</td></tr>");
        html.append("<tr><th>Contact phone</th><td>")
                .append(Html.esc(row.contactPhone()))
                .append("</td></tr>");
        html.append("<tr><th>Summary</th><td>")
                .append(Html.esc(row.summary()))
                .append("</td></tr>");
        html.append("</tbody></table><p>Signature: ____________________</p>");
        html.append("<p class=\"noprint\">Use your browser's Print command (Ctrl+P).</p>");
        return Html.page(request, "Print", html.toString());
    }

    static String form(Request request, long id, Map<String, String> values, Map<String, String> errors) {
        String title = id == 0 ? "New entry" : "Edit entry";
        String action = id == 0 ? BASE + "/new" : BASE + "/" + id + "/edit";
        StringBuilder html = new StringBuilder();
        html.append("<h1>").append(title).append(" - Discharges</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("patientName",
                "Patient name",
                "text",
                values.getOrDefault("patientName", ""),
                errors.get("patientName"),
                true));
        html.append(Html.field("dischargedOn",
                "Discharged on",
                "date",
                values.getOrDefault("dischargedOn", ""),
                errors.get("dischargedOn"),
                true));
        html.append(Html.field("doctor",
                "Doctor",
                "text",
                values.getOrDefault("doctor", ""),
                errors.get("doctor"),
                true));
        html.append(Html.select("outcome", "Outcome",
                InfectiousDiseaseDischargeService.OUTCOME_OPTIONS,
                values.getOrDefault("outcome", ""),
                errors.get("outcome")));
        html.append(Html.field("followUpDays",
                "Follow-up in days",
                "number",
                values.getOrDefault("followUpDays", ""),
                errors.get("followUpDays"),
                true));
        html.append(Html.field("finalAmount",
                "Final amount",
                "number",
                values.getOrDefault("finalAmount", ""),
                errors.get("finalAmount"),
                true));
        html.append(Html.field("contactPhone",
                "Contact phone",
                "tel",
                values.getOrDefault("contactPhone", ""),
                errors.get("contactPhone"),
                true));
        html.append(Html.field("summary",
                "Summary",
                "textarea",
                values.getOrDefault("summary", ""),
                errors.get("summary"),
                true));
        html.append("<button>Save</button> ");
        html.append("<a class=\"button ghost\" href=\"").append(BASE).append("\">Cancel</a></form>");
        return Html.page(request, title, html.toString());
    }
}
