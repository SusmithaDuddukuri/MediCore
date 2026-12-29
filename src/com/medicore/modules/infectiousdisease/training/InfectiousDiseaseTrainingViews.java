package com.medicore.modules.infectiousdisease.training;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for staff trainings. */
final class InfectiousDiseaseTrainingViews {
    static final String BASE = "/departments/infectious-disease/trainings";

    private InfectiousDiseaseTrainingViews() { }

    static String list(Request request, Page<InfectiousDiseaseTraining> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease staff trainings</h1>");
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
        for (String option : InfectiousDiseaseTrainingService.MODE_OPTIONS) {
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
                "topic",
                "Topic"));
        html.append(Html.sortHeader(BASE, request,
                "trainer",
                "Trainer"));
        html.append(Html.sortHeader(BASE, request,
                "heldOn",
                "Held on"));
        html.append(Html.sortHeader(BASE, request,
                "seats",
                "Seats"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseTraining row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.topic()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.trainer()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.heldOn()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.seats()))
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
        return Html.page(request, "Staff trainings", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseTraining row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Staff trainings #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Topic",
                row.topic()));
        html.append(Html.row("Trainer",
                row.trainer()));
        html.append(Html.row("Held on",
                row.heldOn()));
        html.append(Html.row("Seats",
                row.seats()));
        html.append(Html.row("Mode",
                row.mode()));
        html.append(Html.row("Budget",
                row.budget()));
        html.append(Html.row("Contact email",
                row.contactEmail()));
        html.append(Html.row("Agenda",
                row.agenda()));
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
        return Html.page(request, "Staff trainings", html.toString());
    }

    static String print(Request request, InfectiousDiseaseTraining row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Staff trainings, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Topic</th><td>")
                .append(Html.esc(row.topic()))
                .append("</td></tr>");
        html.append("<tr><th>Trainer</th><td>")
                .append(Html.esc(row.trainer()))
                .append("</td></tr>");
        html.append("<tr><th>Held on</th><td>")
                .append(Html.esc(row.heldOn()))
                .append("</td></tr>");
        html.append("<tr><th>Seats</th><td>")
                .append(Html.esc(row.seats()))
                .append("</td></tr>");
        html.append("<tr><th>Mode</th><td>")
                .append(Html.esc(row.mode()))
                .append("</td></tr>");
        html.append("<tr><th>Budget</th><td>")
                .append(Html.esc(row.budget()))
                .append("</td></tr>");
        html.append("<tr><th>Contact email</th><td>")
                .append(Html.esc(row.contactEmail()))
                .append("</td></tr>");
        html.append("<tr><th>Agenda</th><td>")
                .append(Html.esc(row.agenda()))
                .append("</td></tr>");
        html.append("</tbody></table><p>Signature: ____________________</p>");
        html.append("<p class=\"noprint\">Use your browser's Print command (Ctrl+P).</p>");
        return Html.page(request, "Print", html.toString());
    }

    static String form(Request request, long id, Map<String, String> values, Map<String, String> errors) {
        String title = id == 0 ? "New entry" : "Edit entry";
        String action = id == 0 ? BASE + "/new" : BASE + "/" + id + "/edit";
        StringBuilder html = new StringBuilder();
        html.append("<h1>").append(title).append(" - Staff trainings</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("topic",
                "Topic",
                "text",
                values.getOrDefault("topic", ""),
                errors.get("topic"),
                true));
        html.append(Html.field("trainer",
                "Trainer",
                "text",
                values.getOrDefault("trainer", ""),
                errors.get("trainer"),
                true));
        html.append(Html.field("heldOn",
                "Held on",
                "date",
                values.getOrDefault("heldOn", ""),
                errors.get("heldOn"),
                true));
        html.append(Html.field("seats",
                "Seats",
                "number",
                values.getOrDefault("seats", ""),
                errors.get("seats"),
                true));
        html.append(Html.select("mode", "Mode",
                InfectiousDiseaseTrainingService.MODE_OPTIONS,
                values.getOrDefault("mode", ""),
                errors.get("mode")));
        html.append(Html.field("budget",
                "Budget",
                "number",
                values.getOrDefault("budget", ""),
                errors.get("budget"),
                true));
        html.append(Html.field("contactEmail",
                "Contact email",
                "email",
                values.getOrDefault("contactEmail", ""),
                errors.get("contactEmail"),
                true));
        html.append(Html.field("agenda",
                "Agenda",
                "textarea",
                values.getOrDefault("agenda", ""),
                errors.get("agenda"),
                true));
        html.append("<button>Save</button> ");
        html.append("<a class=\"button ghost\" href=\"").append(BASE).append("\">Cancel</a></form>");
        return Html.page(request, title, html.toString());
    }
}
