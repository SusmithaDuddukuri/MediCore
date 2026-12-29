package com.medicore.modules.infectiousdisease.referral;

import com.medicore.core.Access;
import com.medicore.data.Page;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.Map;

/** HTML screens for referrals. */
final class InfectiousDiseaseReferralViews {
    static final String BASE = "/departments/infectious-disease/referrals";

    private InfectiousDiseaseReferralViews() { }

    static String list(Request request, Page<InfectiousDiseaseReferral> page) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"/departments/infectious-disease\">Infectious Disease</a></p>");
        html.append("<h1>Infectious Disease referrals</h1>");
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
        html.append("<div class=\"field\"><label>Urgency</label><select name=\"urgency\"><option value=\"\">All</option>");
        for (String option : InfectiousDiseaseReferralService.URGENCY_OPTIONS) {
            html.append("<option")
                    .append(option.equals(request.query("urgency")) ? " selected" : "")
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
                "referredTo",
                "Referred to"));
        html.append(Html.sortHeader(BASE, request,
                "referredOn",
                "Referred on"));
        html.append(Html.sortHeader(BASE, request,
                "urgency",
                "Urgency"));
        html.append("<th>Actions</th></tr></thead><tbody>");
        for (InfectiousDiseaseReferral row : page.items()) {
            html.append("<tr>");
            html.append("<td>")
                    .append(Html.esc(row.patientName()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.referredTo()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.referredOn()))
                    .append("</td>");
            html.append("<td>")
                    .append(Html.esc(row.urgency()))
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
        return Html.page(request, "Referrals", html.toString());
    }

    static String detail(Request request, InfectiousDiseaseReferral row) {
        StringBuilder html = new StringBuilder();
        html.append("<h1>Referrals #").append(row.id()).append("</h1><dl class=\"card\">");
        html.append(Html.row("Patient name",
                row.patientName()));
        html.append(Html.row("Referred to",
                row.referredTo()));
        html.append(Html.row("Referred on",
                row.referredOn()));
        html.append(Html.row("Urgency",
                row.urgency()));
        html.append(Html.row("Referrer",
                row.referrer()));
        html.append(Html.row("Reply email",
                row.replyEmail()));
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
        return Html.page(request, "Referrals", html.toString());
    }

    static String print(Request request, InfectiousDiseaseReferral row) {
        StringBuilder html = new StringBuilder();
        html.append("<p class=\"noprint\"><a href=\"").append(BASE).append('/').append(row.id()).append("\">Back to entry</a></p>");
        html.append("<h1>Infectious Disease</h1><h2>Referrals, entry #").append(row.id()).append("</h2>");
        html.append("<table><tbody>");
        html.append("<tr><th>Patient name</th><td>")
                .append(Html.esc(row.patientName()))
                .append("</td></tr>");
        html.append("<tr><th>Referred to</th><td>")
                .append(Html.esc(row.referredTo()))
                .append("</td></tr>");
        html.append("<tr><th>Referred on</th><td>")
                .append(Html.esc(row.referredOn()))
                .append("</td></tr>");
        html.append("<tr><th>Urgency</th><td>")
                .append(Html.esc(row.urgency()))
                .append("</td></tr>");
        html.append("<tr><th>Referrer</th><td>")
                .append(Html.esc(row.referrer()))
                .append("</td></tr>");
        html.append("<tr><th>Reply email</th><td>")
                .append(Html.esc(row.replyEmail()))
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
        html.append("<h1>").append(title).append(" - Referrals</h1>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(action).append("\">");
        html.append(Html.csrf(request));
        html.append(Html.field("patientName",
                "Patient name",
                "text",
                values.getOrDefault("patientName", ""),
                errors.get("patientName"),
                true));
        html.append(Html.field("referredTo",
                "Referred to",
                "text",
                values.getOrDefault("referredTo", ""),
                errors.get("referredTo"),
                true));
        html.append(Html.field("referredOn",
                "Referred on",
                "date",
                values.getOrDefault("referredOn", ""),
                errors.get("referredOn"),
                true));
        html.append(Html.select("urgency", "Urgency",
                InfectiousDiseaseReferralService.URGENCY_OPTIONS,
                values.getOrDefault("urgency", ""),
                errors.get("urgency")));
        html.append(Html.field("referrer",
                "Referrer",
                "text",
                values.getOrDefault("referrer", ""),
                errors.get("referrer"),
                true));
        html.append(Html.field("replyEmail",
                "Reply email",
                "email",
                values.getOrDefault("replyEmail", ""),
                errors.get("replyEmail"),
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
