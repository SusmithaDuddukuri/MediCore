package com.medicore.modules.infectiousdisease.stock;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for inventory. */
final class InfectiousDiseaseStockViews {
    static final String BASE = "/departments/infectious-disease/inventory";

    private InfectiousDiseaseStockViews() { }

    static String list(Request request, Page<InfectiousDiseaseStock> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease inventory</h1>");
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
                "itemName",
                "Item name"));
        html.append(Html.sortHeader(BASE, request,
                "batch",
                "Batch"));
        html.append(Html.sortHeader(BASE, request,
                "quantity",
                "Quantity"));
        html.append(Html.sortHeader(BASE, request,
                "reorderLevel",
                "Reorder level"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseStock row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.itemName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.batch()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.quantity()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.reorderLevel()))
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
        return Html.page(request, "Inventory", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseStock row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Inventory #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Item name",
                row.itemName()));
        html.append(Html.row("Batch",
                row.batch()));
        html.append(Html.row("Quantity",
                row.quantity()));
        html.append(Html.row("Reorder level",
                row.reorderLevel()));
        html.append(Html.row("Unit price",
                row.unitPrice()));
        html.append(Html.row("Expires on",
                row.expiresOn()));
        html.append(Html.row("Supplier",
                row.supplier()));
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
        return Html.page(request, "Inventory", html.toString());
    }

    static String print(Request request, InfectiousDiseaseStock row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Inventory, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Item name</th><td>")
                .append(Html.esc(row.itemName()))
                .append("</td></tr>");
        html.append("<tr><th>Batch</th><td>")
                .append(Html.esc(row.batch()))
                .append("</td></tr>");
        html.append("<tr><th>Quantity</th><td>")
                .append(Html.esc(row.quantity()))
                .append("</td></tr>");
        html.append("<tr><th>Reorder level</th><td>")
                .append(Html.esc(row.reorderLevel()))
                .append("</td></tr>");
        html.append("<tr><th>Unit price</th><td>")
                .append(Html.esc(row.unitPrice()))
                .append("</td></tr>");
        html.append("<tr><th>Expires on</th><td>")
                .append(Html.esc(row.expiresOn()))
                .append("</td></tr>");
        html.append("<tr><th>Supplier</th><td>")
                .append(Html.esc(row.supplier()))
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
        html.append("<h1>").append(title).append(" - Inventory</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("itemName",
                "Item name",
                "text",
                values.getOrDefault("itemName", ""),
                errors.get("itemName"),
                true));
        html.append(Html.field("batch",
                "Batch",
                "text",
                values.getOrDefault("batch", ""),
                errors.get("batch"),
                true));
        html.append(Html.field("quantity",
                "Quantity",
                "number",
                values.getOrDefault("quantity", ""),
                errors.get("quantity"),
                true));
        html.append(Html.field("reorderLevel",
                "Reorder level",
                "number",
                values.getOrDefault("reorderLevel", ""),
                errors.get("reorderLevel"),
                true));
        html.append(Html.field("unitPrice",
                "Unit price",
                "number",
                values.getOrDefault("unitPrice", ""),
                errors.get("unitPrice"),
                true));
        html.append(Html.field("expiresOn",
                "Expires on",
                "date",
                values.getOrDefault("expiresOn", ""),
                errors.get("expiresOn"),
                true));
        html.append(Html.field("supplier",
                "Supplier",
                "text",
                values.getOrDefault("supplier", ""),
                errors.get("supplier"),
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
