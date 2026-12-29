package com.medicore.modules.infectiousdisease.equipment;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for equipment. */
final class InfectiousDiseaseEquipmentViews {
    static final String BASE = "/departments/infectious-disease/equipment";

    private InfectiousDiseaseEquipmentViews() { }

    static String list(Request request, Page<InfectiousDiseaseEquipment> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease equipment</h1>");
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
        html.append("<div class=\"field\"><label>Condition</label><select name=\"condition\"><option value=\"\">All</option>");
        for (String option : InfectiousDiseaseEquipmentService.CONDITION_OPTIONS) {
            html.append("<option")
                    .append(option.equals(request.query("condition")) ? " selected" : "")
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
                "serialNumber",
                "Serial number"));
        html.append(Html.sortHeader(BASE, request,
                "purchasedOn",
                "Purchased on"));
        html.append(Html.sortHeader(BASE, request,
                "cost",
                "Cost"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseEquipment row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.itemName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.serialNumber()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.purchasedOn()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.cost()))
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
        return Html.page(request, "Equipment", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseEquipment row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Equipment #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Item name",
                row.itemName()));
        html.append(Html.row("Serial number",
                row.serialNumber()));
        html.append(Html.row("Purchased on",
                row.purchasedOn()));
        html.append(Html.row("Cost",
                row.cost()));
        html.append(Html.row("Condition",
                row.condition()));
        html.append(Html.row("Location",
                row.location()));
        html.append(Html.row("Warranty months",
                row.warrantyMonths()));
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
        return Html.page(request, "Equipment", html.toString());
    }

    static String print(Request request, InfectiousDiseaseEquipment row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Equipment, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Item name</th><td>")
                .append(Html.esc(row.itemName()))
                .append("</td></tr>");
        html.append("<tr><th>Serial number</th><td>")
                .append(Html.esc(row.serialNumber()))
                .append("</td></tr>");
        html.append("<tr><th>Purchased on</th><td>")
                .append(Html.esc(row.purchasedOn()))
                .append("</td></tr>");
        html.append("<tr><th>Cost</th><td>")
                .append(Html.esc(row.cost()))
                .append("</td></tr>");
        html.append("<tr><th>Condition</th><td>")
                .append(Html.esc(row.condition()))
                .append("</td></tr>");
        html.append("<tr><th>Location</th><td>")
                .append(Html.esc(row.location()))
                .append("</td></tr>");
        html.append("<tr><th>Warranty months</th><td>")
                .append(Html.esc(row.warrantyMonths()))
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
        html.append("<h1>").append(title).append(" - Equipment</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("itemName",
                "Item name",
                "text",
                values.getOrDefault("itemName", ""),
                errors.get("itemName"),
                true));
        html.append(Html.field("serialNumber",
                "Serial number",
                "text",
                values.getOrDefault("serialNumber", ""),
                errors.get("serialNumber"),
                true));
        html.append(Html.field("purchasedOn",
                "Purchased on",
                "date",
                values.getOrDefault("purchasedOn", ""),
                errors.get("purchasedOn"),
                true));
        html.append(Html.field("cost",
                "Cost",
                "number",
                values.getOrDefault("cost", ""),
                errors.get("cost"),
                true));
        html.append(Html.select("condition", "Condition",
                InfectiousDiseaseEquipmentService.CONDITION_OPTIONS,
                values.getOrDefault("condition", ""),
                errors.get("condition")));
        html.append(Html.field("location",
                "Location",
                "text",
                values.getOrDefault("location", ""),
                errors.get("location"),
                true));
        html.append(Html.field("warrantyMonths",
                "Warranty months",
                "number",
                values.getOrDefault("warrantyMonths", ""),
                errors.get("warrantyMonths"),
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
