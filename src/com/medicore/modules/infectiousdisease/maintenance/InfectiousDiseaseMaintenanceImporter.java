package com.medicore.modules.infectiousdisease.maintenance;

import com.medicore.web.Csv;
import com.medicore.web.Html;
import com.medicore.web.Request;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** All-or-nothing CSV import for maintenance requests. */
public final class InfectiousDiseaseMaintenanceImporter {
    public record Result(int imported, List<String> problems) { }

    private static final List<String> HEADER = List.of(
            "itemName",
            "reportedOn",
            "reportedBy",
            "severity",
            "technician",
            "estimate",
            "downtimeHours",
            "problem");

    private final InfectiousDiseaseMaintenanceService service;

    public InfectiousDiseaseMaintenanceImporter(InfectiousDiseaseMaintenanceService service) {
        this.service = service;
    }

    public String template() {
        return Csv.line(HEADER.toArray());
    }

    public Result run(String text) {
        List<List<String>> rows;
        try {
            rows = Csv.parse(text);
        } catch (IllegalArgumentException e) {
            return new Result(0, List.of(e.getMessage()));
        }
        if (rows.size() < 2 || !rows.get(0).equals(HEADER)) {
            return new Result(0, List.of("Start with this header line, then add rows: " + String.join(",", HEADER)));
        }
        List<Map<String, String>> forms = new ArrayList<>();
        List<String> problems = new ArrayList<>();
        for (int line = 1; line < rows.size(); line++) {
            List<String> cells = rows.get(line);
            if (cells.size() != HEADER.size()) {
                problems.add("Row " + line + ": expected " + HEADER.size() + " values");
                continue;
            }
            Map<String, String> form = new LinkedHashMap<>();
            form.put("itemName",
                    cells.get(0).trim());
            form.put("reportedOn",
                    cells.get(1).trim());
            form.put("reportedBy",
                    cells.get(2).trim());
            form.put("severity",
                    cells.get(3).trim());
            form.put("technician",
                    cells.get(4).trim());
            form.put("estimate",
                    cells.get(5).trim());
            form.put("downtimeHours",
                    cells.get(6).trim());
            form.put("problem",
                    cells.get(7).trim());
            Map<String, String> errors = service.validate(form);
            if (errors.isEmpty()) forms.add(form);
            else problems.add("Row " + line + ": " + errors);
        }
        if (!problems.isEmpty()) return new Result(0, problems);
        forms.forEach(service::create);
        return new Result(forms.size(), List.of());
    }

    static String page(Request request, String base, String csv, List<String> problems) {
        StringBuilder html = new StringBuilder("<h1>Import maintenance requests</h1>");
        problems.forEach(problem -> html.append("<p class=\"error\">").append(Html.esc(problem)).append("</p>"));
        html.append("<p class=\"hint\">Paste CSV text with this header: ")
                .append(Html.esc(String.join(",", HEADER))).append("</p>");
        html.append("<form class=\"card\" method=\"post\" action=\"").append(base).append("/import\">");
        html.append(Html.csrf(request));
        html.append(Html.field("csv", "CSV text", "textarea",
                csv.isEmpty() ? String.join(",", HEADER) + "\n" : csv, null, true));
        html.append("<button>Import</button> <a class=\"button ghost\" href=\"").append(base).append("\">Cancel</a></form>");
        return Html.page(request, "Import", html.toString());
    }
}
