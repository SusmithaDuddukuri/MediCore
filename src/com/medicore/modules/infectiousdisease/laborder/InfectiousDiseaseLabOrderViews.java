package com.medicore.modules.infectiousdisease.laborder;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for lab orders. */
final class InfectiousDiseaseLabOrderViews {
    static final String BASE = "/departments/infectious-disease/lab-orders";

    private InfectiousDiseaseLabOrderViews() { }

    static String list(Request request, Page<InfectiousDiseaseLabOrder> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease lab orders</h1>");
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
        html.append("<div class=\"field\"><label>Sample</label><select name=\"sample\"><option value=\"\">All</option>");
        for (String option : InfectiousDiseaseLabOrderService.SAMPLE_OPTIONS) {
            html.append("<option")
                    .append(option.equals(request.query("sample")) ? " selected" : "")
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
                "testName",
                "Test name"));
        html.append(Html.sortHeader(BASE, request,
                "orderedOn",
                "Ordered on"));
        html.append(Html.sortHeader(BASE, request,
                "orderedBy",
                "Ordered by"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseLabOrder row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.patientName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.testName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.orderedOn()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.orderedBy()))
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
        return Html.page(request, "Lab orders", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseLabOrder row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Lab orders #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Patient name",
                row.patientName()));
        html.append(Html.row("Test name",
                row.testName()));
        html.append(Html.row("Ordered on",
                row.orderedOn()));
        html.append(Html.row("Ordered by",
                row.orderedBy()));
        html.append(Html.row("Sample",
                row.sample()));
        html.append(Html.row("Price",
                row.price()));
        html.append(Html.row("Turnaround hours",
                row.turnaroundHours()));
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
        return Html.page(request, "Lab orders", html.toString());
    }

    static String print(Request request, InfectiousDiseaseLabOrder row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Lab orders, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Patient name</th><td>")
                .append(Html.esc(row.patientName()))
                .append("</td></tr>");
        html.append("<tr><th>Test name</th><td>")
                .append(Html.esc(row.testName()))
                .append("</td></tr>");
        html.append("<tr><th>Ordered on</th><td>")
                .append(Html.esc(row.orderedOn()))
                .append("</td></tr>");
        html.append("<tr><th>Ordered by</th><td>")
                .append(Html.esc(row.orderedBy()))
                .append("</td></tr>");
        html.append("<tr><th>Sample</th><td>")
                .append(Html.esc(row.sample()))
                .append("</td></tr>");
        html.append("<tr><th>Price</th><td>")
                .append(Html.esc(row.price()))
                .append("</td></tr>");
        html.append("<tr><th>Turnaround hours</th><td>")
                .append(Html.esc(row.turnaroundHours()))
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
        html.append("<h1>").append(title).append(" - Lab orders</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("patientName",
                "Patient name",
                "text",
                values.getOrDefault("patientName", ""),
                errors.get("patientName"),
                true));
        html.append(Html.field("testName",
                "Test name",
                "text",
                values.getOrDefault("testName", ""),
                errors.get("testName"),
                true));
        html.append(Html.field("orderedOn",
                "Ordered on",
                "date",
                values.getOrDefault("orderedOn", ""),
                errors.get("orderedOn"),
                true));
        html.append(Html.field("orderedBy",
                "Ordered by",
                "text",
                values.getOrDefault("orderedBy", ""),
                errors.get("orderedBy"),
                true));
        html.append(Html.select("sample", "Sample",
                InfectiousDiseaseLabOrderService.SAMPLE_OPTIONS,
                values.getOrDefault("sample", ""),
                errors.get("sample")));
        html.append(Html.field("price",
                "Price",
                "number",
                values.getOrDefault("price", ""),
                errors.get("price"),
                true));
        html.append(Html.field("turnaroundHours",
                "Turnaround hours",
                "number",
                values.getOrDefault("turnaroundHours", ""),
                errors.get("turnaroundHours"),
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
