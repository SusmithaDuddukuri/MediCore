package com.medicore.modules.infectiousdisease.incident;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for incident reports. */
final class InfectiousDiseaseIncidentViews {
    static final String BASE = "/departments/infectious-disease/incidents";

    private InfectiousDiseaseIncidentViews() { }

    static String list(Request request, Page<InfectiousDiseaseIncident> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease incident reports</h1>");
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
        for (String option : InfectiousDiseaseIncidentService.SEVERITY_OPTIONS) {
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
                "title",
                "Title"));
        html.append(Html.sortHeader(BASE, request,
                "occurredOn",
                "Occurred on"));
        html.append(Html.sortHeader(BASE, request,
                "place",
                "Place"));
        html.append(Html.sortHeader(BASE, request,
                "severity",
                "Severity"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseIncident row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.title()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.occurredOn()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.place()))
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
        return Html.page(request, "Incident reports", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseIncident row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Incident reports #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Title",
                row.title()));
        html.append(Html.row("Occurred on",
                row.occurredOn()));
        html.append(Html.row("Place",
                row.place()));
        html.append(Html.row("Severity",
                row.severity()));
        html.append(Html.row("Reported by",
                row.reportedBy()));
        html.append(Html.row("Contact phone",
                row.contactPhone()));
        html.append(Html.row("People involved",
                row.peopleInvolved()));
        html.append(Html.row("Description",
                row.description()));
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
        return Html.page(request, "Incident reports", html.toString());
    }

    static String print(Request request, InfectiousDiseaseIncident row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Incident reports, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Title</th><td>")
                .append(Html.esc(row.title()))
                .append("</td></tr>");
        html.append("<tr><th>Occurred on</th><td>")
                .append(Html.esc(row.occurredOn()))
                .append("</td></tr>");
        html.append("<tr><th>Place</th><td>")
                .append(Html.esc(row.place()))
                .append("</td></tr>");
        html.append("<tr><th>Severity</th><td>")
                .append(Html.esc(row.severity()))
                .append("</td></tr>");
        html.append("<tr><th>Reported by</th><td>")
                .append(Html.esc(row.reportedBy()))
                .append("</td></tr>");
        html.append("<tr><th>Contact phone</th><td>")
                .append(Html.esc(row.contactPhone()))
                .append("</td></tr>");
        html.append("<tr><th>People involved</th><td>")
                .append(Html.esc(row.peopleInvolved()))
                .append("</td></tr>");
        html.append("<tr><th>Description</th><td>")
                .append(Html.esc(row.description()))
                .append("</td></tr>");
        html.append("</tbody></table><p>Signature: ____________________</p>");
        html.append("<p class=\"noprint\">Use your browser's Print command (Ctrl+P).</p>");
        return Html.page(request, "Print", html.toString());
    }

    static String form(Request request, long id, Map<String, String> values, Map<String, String> errors) {
        String title = id == 0 ? "New entry" : "Edit entry";
        String action = id == 0 ? BASE + "/new" : BASE + "/" + id + "/edit";
        StringBuilder html = new StringBuilder();
        html.append("<h1>").append(title).append(" - Incident reports</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("title",
                "Title",
                "text",
                values.getOrDefault("title", ""),
                errors.get("title"),
                true));
        html.append(Html.field("occurredOn",
                "Occurred on",
                "date",
                values.getOrDefault("occurredOn", ""),
                errors.get("occurredOn"),
                true));
        html.append(Html.field("place",
                "Place",
                "text",
                values.getOrDefault("place", ""),
                errors.get("place"),
                true));
        html.append(Html.select("severity", "Severity",
                InfectiousDiseaseIncidentService.SEVERITY_OPTIONS,
                values.getOrDefault("severity", ""),
                errors.get("severity")));
        html.append(Html.field("reportedBy",
                "Reported by",
                "text",
                values.getOrDefault("reportedBy", ""),
                errors.get("reportedBy"),
                true));
        html.append(Html.field("contactPhone",
                "Contact phone",
                "tel",
                values.getOrDefault("contactPhone", ""),
                errors.get("contactPhone"),
                true));
        html.append(Html.field("peopleInvolved",
                "People involved",
                "number",
                values.getOrDefault("peopleInvolved", ""),
                errors.get("peopleInvolved"),
                true));
        html.append(Html.field("description",
                "Description",
                "textarea",
                values.getOrDefault("description", ""),
                errors.get("description"),
                true));
        html.append("<button>Save</button> ");
        html.append("<a class=\"button ghost\" href=\"").append(BASE).append("\">Cancel</a></form>");
        return Html.page(request, title, html.toString());
    }
}
