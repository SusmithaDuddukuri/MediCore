package com.medicore.modules.infectiousdisease.purchaseorder;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for purchase orders. */
final class InfectiousDiseasePurchaseOrderViews {
    static final String BASE = "/departments/infectious-disease/purchases";

    private InfectiousDiseasePurchaseOrderViews() { }

    static String list(Request request, Page<InfectiousDiseasePurchaseOrder> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease purchase orders</h1>");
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
        html.append("<div class=\"field\"><label>Approval</label><select name=\"approval\"><option value=\"\">All</option>");
        for (String option : InfectiousDiseasePurchaseOrderService.APPROVAL_OPTIONS) {
            html.append("<option")
                    .append(option.equals(request.query("approval")) ? " selected" : "")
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
                "supplier",
                "Supplier"));
        html.append(Html.sortHeader(BASE, request,
                "orderedOn",
                "Ordered on"));
        html.append(Html.sortHeader(BASE, request,
                "quantity",
                "Quantity"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseasePurchaseOrder row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.itemName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.supplier()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.orderedOn()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.quantity()))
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
        return Html.page(request, "Purchase orders", html.toString());
    }

    static String detail(Request request, InfectiousDiseasePurchaseOrder row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Purchase orders #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Item name",
                row.itemName()));
        html.append(Html.row("Supplier",
                row.supplier()));
        html.append(Html.row("Ordered on",
                row.orderedOn()));
        html.append(Html.row("Quantity",
                row.quantity()));
        html.append(Html.row("Unit price",
                row.unitPrice()));
        html.append(Html.row("Approval",
                row.approval()));
        html.append(Html.row("Requested by",
                row.requestedBy()));
        html.append(Html.row("Justification",
                row.justification()));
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
        return Html.page(request, "Purchase orders", html.toString());
    }

    static String print(Request request, InfectiousDiseasePurchaseOrder row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Purchase orders, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Item name</th><td>")
                .append(Html.esc(row.itemName()))
                .append("</td></tr>");
        html.append("<tr><th>Supplier</th><td>")
                .append(Html.esc(row.supplier()))
                .append("</td></tr>");
        html.append("<tr><th>Ordered on</th><td>")
                .append(Html.esc(row.orderedOn()))
                .append("</td></tr>");
        html.append("<tr><th>Quantity</th><td>")
                .append(Html.esc(row.quantity()))
                .append("</td></tr>");
        html.append("<tr><th>Unit price</th><td>")
                .append(Html.esc(row.unitPrice()))
                .append("</td></tr>");
        html.append("<tr><th>Approval</th><td>")
                .append(Html.esc(row.approval()))
                .append("</td></tr>");
        html.append("<tr><th>Requested by</th><td>")
                .append(Html.esc(row.requestedBy()))
                .append("</td></tr>");
        html.append("<tr><th>Justification</th><td>")
                .append(Html.esc(row.justification()))
                .append("</td></tr>");
        html.append("</tbody></table><p>Signature: ____________________</p>");
        html.append("<p class=\"noprint\">Use your browser's Print command (Ctrl+P).</p>");
        return Html.page(request, "Print", html.toString());
    }

    static String form(Request request, long id, Map<String, String> values, Map<String, String> errors) {
        String title = id == 0 ? "New entry" : "Edit entry";
        String action = id == 0 ? BASE + "/new" : BASE + "/" + id + "/edit";
        StringBuilder html = new StringBuilder();
        html.append("<h1>").append(title).append(" - Purchase orders</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("itemName",
                "Item name",
                "text",
                values.getOrDefault("itemName", ""),
                errors.get("itemName"),
                true));
        html.append(Html.field("supplier",
                "Supplier",
                "text",
                values.getOrDefault("supplier", ""),
                errors.get("supplier"),
                true));
        html.append(Html.field("orderedOn",
                "Ordered on",
                "date",
                values.getOrDefault("orderedOn", ""),
                errors.get("orderedOn"),
                true));
        html.append(Html.field("quantity",
                "Quantity",
                "number",
                values.getOrDefault("quantity", ""),
                errors.get("quantity"),
                true));
        html.append(Html.field("unitPrice",
                "Unit price",
                "number",
                values.getOrDefault("unitPrice", ""),
                errors.get("unitPrice"),
                true));
        html.append(Html.select("approval", "Approval",
                InfectiousDiseasePurchaseOrderService.APPROVAL_OPTIONS,
                values.getOrDefault("approval", ""),
                errors.get("approval")));
        html.append(Html.field("requestedBy",
                "Requested by",
                "text",
                values.getOrDefault("requestedBy", ""),
                errors.get("requestedBy"),
                true));
        html.append(Html.field("justification",
                "Justification",
                "textarea",
                values.getOrDefault("justification", ""),
                errors.get("justification"),
                true));
        html.append("<button>Save</button> ");
        html.append("<a class=\"button ghost\" href=\"").append(BASE).append("\">Cancel</a></form>");
        return Html.page(request, title, html.toString());
    }
}
