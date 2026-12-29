package com.medicore.modules.infectiousdisease.dietplan;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for diet plans. */
final class InfectiousDiseaseDietPlanViews {
    static final String BASE = "/departments/infectious-disease/diet-plans";

    private InfectiousDiseaseDietPlanViews() { }

    static String list(Request request, Page<InfectiousDiseaseDietPlan> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease diet plans</h1>");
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
        html.append("<div class=\"field\"><label>Diet type</label><select name=\"dietType\"><option value=\"\">All</option>");
        for (String option : InfectiousDiseaseDietPlanService.DIETTYPE_OPTIONS) {
            html.append("<option")
                    .append(option.equals(request.query("dietType")) ? " selected" : "")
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
                "startDate",
                "Start date"));
        html.append(Html.sortHeader(BASE, request,
                "dietType",
                "Diet type"));
        html.append(Html.sortHeader(BASE, request,
                "mealsPerDay",
                "Meals per day"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseDietPlan row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.patientName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.startDate()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.dietType()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.mealsPerDay()))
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
        return Html.page(request, "Diet plans", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseDietPlan row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Diet plans #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Patient name",
                row.patientName()));
        html.append(Html.row("Start date",
                row.startDate()));
        html.append(Html.row("Diet type",
                row.dietType()));
        html.append(Html.row("Meals per day",
                row.mealsPerDay()));
        html.append(Html.row("Dietitian",
                row.dietitian()));
        html.append(Html.row("Cost per day",
                row.costPerDay()));
        html.append(Html.row("Days",
                row.days()));
        html.append(Html.row("Instructions",
                row.instructions()));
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
        return Html.page(request, "Diet plans", html.toString());
    }

    static String print(Request request, InfectiousDiseaseDietPlan row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Diet plans, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Patient name</th><td>")
                .append(Html.esc(row.patientName()))
                .append("</td></tr>");
        html.append("<tr><th>Start date</th><td>")
                .append(Html.esc(row.startDate()))
                .append("</td></tr>");
        html.append("<tr><th>Diet type</th><td>")
                .append(Html.esc(row.dietType()))
                .append("</td></tr>");
        html.append("<tr><th>Meals per day</th><td>")
                .append(Html.esc(row.mealsPerDay()))
                .append("</td></tr>");
        html.append("<tr><th>Dietitian</th><td>")
                .append(Html.esc(row.dietitian()))
                .append("</td></tr>");
        html.append("<tr><th>Cost per day</th><td>")
                .append(Html.esc(row.costPerDay()))
                .append("</td></tr>");
        html.append("<tr><th>Days</th><td>")
                .append(Html.esc(row.days()))
                .append("</td></tr>");
        html.append("<tr><th>Instructions</th><td>")
                .append(Html.esc(row.instructions()))
                .append("</td></tr>");
        html.append("</tbody></table><p>Signature: ____________________</p>");
        html.append("<p class=\"noprint\">Use your browser's Print command (Ctrl+P).</p>");
        return Html.page(request, "Print", html.toString());
    }

    static String form(Request request, long id, Map<String, String> values, Map<String, String> errors) {
        String title = id == 0 ? "New entry" : "Edit entry";
        String action = id == 0 ? BASE + "/new" : BASE + "/" + id + "/edit";
        StringBuilder html = new StringBuilder();
        html.append("<h1>").append(title).append(" - Diet plans</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("patientName",
                "Patient name",
                "text",
                values.getOrDefault("patientName", ""),
                errors.get("patientName"),
                true));
        html.append(Html.field("startDate",
                "Start date",
                "date",
                values.getOrDefault("startDate", ""),
                errors.get("startDate"),
                true));
        html.append(Html.select("dietType", "Diet type",
                InfectiousDiseaseDietPlanService.DIETTYPE_OPTIONS,
                values.getOrDefault("dietType", ""),
                errors.get("dietType")));
        html.append(Html.field("mealsPerDay",
                "Meals per day",
                "number",
                values.getOrDefault("mealsPerDay", ""),
                errors.get("mealsPerDay"),
                true));
        html.append(Html.field("dietitian",
                "Dietitian",
                "text",
                values.getOrDefault("dietitian", ""),
                errors.get("dietitian"),
                true));
        html.append(Html.field("costPerDay",
                "Cost per day",
                "number",
                values.getOrDefault("costPerDay", ""),
                errors.get("costPerDay"),
                true));
        html.append(Html.field("days",
                "Days",
                "number",
                values.getOrDefault("days", ""),
                errors.get("days"),
                true));
        html.append(Html.field("instructions",
                "Instructions",
                "textarea",
                values.getOrDefault("instructions", ""),
                errors.get("instructions"),
                true));
        html.append("<button>Save</button> ");
        html.append("<a class=\"button ghost\" href=\"").append(BASE).append("\">Cancel</a></form>");
        return Html.page(request, title, html.toString());
    }
}
