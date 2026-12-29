package com.medicore.modules.infectiousdisease.maintenance;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for maintenance requests. */
final class InfectiousDiseaseMaintenanceViews {
    static final String BASE = "/departments/infectious-disease/maintenance";

    private InfectiousDiseaseMaintenanceViews() { }

    static String list(Request request, Page<InfectiousDiseaseMaintenance> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease maintenance requests</h1>");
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
        html.append("<div class=\"field\"><label>Severity</label><select name=\"severity\"><option value=\"\">All</option>");
        for (String option : InfectiousDiseaseMaintenanceService.SEVERITY_OPTIONS) {
            html.append("<option")
                    .append(option.equals(request.query("severity")) ? " selected" : "")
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
                "itemName",
                "Item name"));
        html.append(Html.sortHeader(BASE, request,
                "reportedOn",
                "Reported on"));
        html.append(Html.sortHeader(BASE, request,
                "reportedBy",
                "Reported by"));
        html.append(Html.sortHeader(BASE, request,
                "severity",
                "Severity"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseMaintenance row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.itemName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.reportedOn()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.reportedBy()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.severity()))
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
        return Html.page(request, "Maintenance requests", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseMaintenance row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Maintenance requests #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Item name",
                row.itemName()));
        html.append(Html.row("Reported on",
                row.reportedOn()));
        html.append(Html.row("Reported by",
                row.reportedBy()));
        html.append(Html.row("Severity",
                row.severity()));
        html.append(Html.row("Technician",
                row.technician()));
        html.append(Html.row("Estimate",
                row.estimate()));
        html.append(Html.row("Downtime hours",
                row.downtimeHours()));
        html.append(Html.row("Problem",
                row.problem()));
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
        return Html.page(request, "Maintenance requests", html.toString());
    }

    static String print(Request request, InfectiousDiseaseMaintenance row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Maintenance requests, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Item name</th><td>")
                .append(Html.esc(row.itemName()))
                .append("</td></tr>");
        html.append("<tr><th>Reported on</th><td>")
                .append(Html.esc(row.reportedOn()))
                .append("</td></tr>");
        html.append("<tr><th>Reported by</th><td>")
                .append(Html.esc(row.reportedBy()))
                .append("</td></tr>");
        html.append("<tr><th>Severity</th><td>")
                .append(Html.esc(row.severity()))
                .append("</td></tr>");
        html.append("<tr><th>Technician</th><td>")
                .append(Html.esc(row.technician()))
                .append("</td></tr>");
        html.append("<tr><th>Estimate</th><td>")
                .append(Html.esc(row.estimate()))
                .append("</td></tr>");
        html.append("<tr><th>Downtime hours</th><td>")
                .append(Html.esc(row.downtimeHours()))
                .append("</td></tr>");
        html.append("<tr><th>Problem</th><td>")
                .append(Html.esc(row.problem()))
                .append("</td></tr>");
        html.append("</tbody></table><p>Signature: ____________________</p>");
        html.append("<p class=\"noprint\">Use your browser's Print command (Ctrl+P).</p>");
        return Html.page(request, "Print", html.toString());
    }

    static String form(Request request, long id, Map<String, String> values, Map<String, String> errors) {
        String title = id == 0 ? "New entry" : "Edit entry";
        String action = id == 0 ? BASE + "/new" : BASE + "/" + id + "/edit";
        StringBuilder html = new StringBuilder();
        html.append("<h1>").append(title).append(" - Maintenance requests</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("itemName",
                "Item name",
                "text",
                values.getOrDefault("itemName", ""),
                errors.get("itemName"),
                true));
        html.append(Html.field("reportedOn",
                "Reported on",
                "date",
                values.getOrDefault("reportedOn", ""),
                errors.get("reportedOn"),
                true));
        html.append(Html.field("reportedBy",
                "Reported by",
                "text",
                values.getOrDefault("reportedBy", ""),
                errors.get("reportedBy"),
                true));
        html.append(Html.select("severity", "Severity",
                InfectiousDiseaseMaintenanceService.SEVERITY_OPTIONS,
                values.getOrDefault("severity", ""),
                errors.get("severity")));
        html.append(Html.field("technician",
                "Technician",
                "text",
                values.getOrDefault("technician", ""),
                errors.get("technician"),
                true));
        html.append(Html.field("estimate",
                "Estimate",
                "number",
                values.getOrDefault("estimate", ""),
                errors.get("estimate"),
                true));
        html.append(Html.field("downtimeHours",
                "Downtime hours",
                "number",
                values.getOrDefault("downtimeHours", ""),
                errors.get("downtimeHours"),
                true));
        html.append(Html.field("problem",
                "Problem",
                "textarea",
                values.getOrDefault("problem", ""),
                errors.get("problem"),
                true));
        html.append("<button>Save</button> ");
        html.append("<a class=\"button ghost\" href=\"").append(BASE).append("\">Cancel</a></form>");
        return Html.page(request, title, html.toString());
    }
}
