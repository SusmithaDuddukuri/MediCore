package com.medicore.modules.infectiousdisease.claim;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for insurance claims. */
final class InfectiousDiseaseClaimViews {
    static final String BASE = "/departments/infectious-disease/insurance-claims";

    private InfectiousDiseaseClaimViews() { }

    static String list(Request request, Page<InfectiousDiseaseClaim> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease insurance claims</h1>");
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
        html.append("<div class=\"field\"><label>Stage</label><select name=\"stage\"><option value=\"\">All</option>");
        for (String option : InfectiousDiseaseClaimService.STAGE_OPTIONS) {
            html.append("<option")
                    .append(option.equals(request.query("stage")) ? " selected" : "")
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
                "insurer",
                "Insurer"));
        html.append(Html.sortHeader(BASE, request,
                "policyNumber",
                "Policy number"));
        html.append(Html.sortHeader(BASE, request,
                "filedOn",
                "Filed on"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseClaim row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.patientName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.insurer()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.policyNumber()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.filedOn()))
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
        return Html.page(request, "Insurance claims", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseClaim row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Insurance claims #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Patient name",
                row.patientName()));
        html.append(Html.row("Insurer",
                row.insurer()));
        html.append(Html.row("Policy number",
                row.policyNumber()));
        html.append(Html.row("Filed on",
                row.filedOn()));
        html.append(Html.row("Claimed amount",
                row.claimed()));
        html.append(Html.row("Approved amount",
                row.approved()));
        html.append(Html.row("Stage",
                row.stage()));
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
        return Html.page(request, "Insurance claims", html.toString());
    }

    static String print(Request request, InfectiousDiseaseClaim row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Insurance claims, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Patient name</th><td>")
                .append(Html.esc(row.patientName()))
                .append("</td></tr>");
        html.append("<tr><th>Insurer</th><td>")
                .append(Html.esc(row.insurer()))
                .append("</td></tr>");
        html.append("<tr><th>Policy number</th><td>")
                .append(Html.esc(row.policyNumber()))
                .append("</td></tr>");
        html.append("<tr><th>Filed on</th><td>")
                .append(Html.esc(row.filedOn()))
                .append("</td></tr>");
        html.append("<tr><th>Claimed amount</th><td>")
                .append(Html.esc(row.claimed()))
                .append("</td></tr>");
        html.append("<tr><th>Approved amount</th><td>")
                .append(Html.esc(row.approved()))
                .append("</td></tr>");
        html.append("<tr><th>Stage</th><td>")
                .append(Html.esc(row.stage()))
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
        html.append("<h1>").append(title).append(" - Insurance claims</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("patientName",
                "Patient name",
                "text",
                values.getOrDefault("patientName", ""),
                errors.get("patientName"),
                true));
        html.append(Html.field("insurer",
                "Insurer",
                "text",
                values.getOrDefault("insurer", ""),
                errors.get("insurer"),
                true));
        html.append(Html.field("policyNumber",
                "Policy number",
                "text",
                values.getOrDefault("policyNumber", ""),
                errors.get("policyNumber"),
                true));
        html.append(Html.field("filedOn",
                "Filed on",
                "date",
                values.getOrDefault("filedOn", ""),
                errors.get("filedOn"),
                true));
        html.append(Html.field("claimed",
                "Claimed amount",
                "number",
                values.getOrDefault("claimed", ""),
                errors.get("claimed"),
                true));
        html.append(Html.field("approved",
                "Approved amount",
                "number",
                values.getOrDefault("approved", ""),
                errors.get("approved"),
                true));
        html.append(Html.select("stage", "Stage",
                InfectiousDiseaseClaimService.STAGE_OPTIONS,
                values.getOrDefault("stage", ""),
                errors.get("stage")));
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
