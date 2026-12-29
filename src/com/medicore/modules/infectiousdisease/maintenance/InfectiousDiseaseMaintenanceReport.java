package com.medicore.modules.infectiousdisease.maintenance;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for maintenance requests. */
public record InfectiousDiseaseMaintenanceReport(
        int count,
        Map<String, Long> reportedOnByMonth,
        Map<String, Long> severityCounts,
        BigDecimal estimateTotal,
        BigDecimal estimateAverage,
        BigDecimal estimateHighest,
        BigDecimal downtimeHoursTotal,
        BigDecimal downtimeHoursAverage,
        BigDecimal downtimeHoursHighest) {

    public static InfectiousDiseaseMaintenanceReport of(List<InfectiousDiseaseMaintenance> rows) {
        Map<String, Long> reportedOnByMonth = new TreeMap<>();
        for (InfectiousDiseaseMaintenance row : rows) {
            reportedOnByMonth.merge(row.reportedOn().substring(0, 7), 1L, Long::sum);
        }
        Map<String, Long> severityCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseMaintenanceService.SEVERITY_OPTIONS) {
            severityCounts.put(option, 0L);
        }
        for (InfectiousDiseaseMaintenance row : rows) {
            severityCounts.merge(row.severity(), 1L, Long::sum);
        }
        BigDecimal estimateTotal = BigDecimal.ZERO;
        BigDecimal estimateHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseMaintenance row : rows) {
            BigDecimal value = Validate.amount(row.estimate());
            estimateTotal = estimateTotal.add(value);
            estimateHighest = estimateHighest.max(value);
        }
        BigDecimal estimateAverage = average(estimateTotal, rows.size());
        BigDecimal downtimeHoursTotal = BigDecimal.ZERO;
        BigDecimal downtimeHoursHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseMaintenance row : rows) {
            BigDecimal value = Validate.amount(row.downtimeHours());
            downtimeHoursTotal = downtimeHoursTotal.add(value);
            downtimeHoursHighest = downtimeHoursHighest.max(value);
        }
        BigDecimal downtimeHoursAverage = average(downtimeHoursTotal, rows.size());
        return new InfectiousDiseaseMaintenanceReport(
                rows.size(),
                reportedOnByMonth,
                severityCounts,
                estimateTotal,
                estimateAverage,
                estimateHighest,
                downtimeHoursTotal,
                downtimeHoursAverage,
                downtimeHoursHighest);
    }

    private static BigDecimal average(BigDecimal total, int count) {
        return count == 0 ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    private static String table(String title, Map<String, Long> counts) {
        StringBuilder html = new StringBuilder("<h2>").append(Html.esc(title))
                .append("</h2><table><thead><tr><th>Value</th><th>Entries</th></tr></thead><tbody>");
        counts.forEach((key, value) -> html.append("<tr><td>").append(Html.esc(key))
                .append("</td><td>").append(value).append("</td></tr>"));
        return html.append("</tbody></table>").toString();
    }

    public String toHtml(String base) {
        StringBuilder html = new StringBuilder();
        html.append("<p><a href=\"").append(base).append("\">Back to list</a></p>");
        html.append("<h1>Maintenance requests report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Reported on by month",
                reportedOnByMonth));
        html.append(table("Severity",
                severityCounts));
        html.append("<h2>Estimate</h2><dl class=\"card\">");
        html.append(Html.row("Total", estimateTotal));
        html.append(Html.row("Average", estimateAverage));
        html.append(Html.row("Highest", estimateHighest));
        html.append("</dl>");
        html.append("<h2>Downtime hours</h2><dl class=\"card\">");
        html.append(Html.row("Total", downtimeHoursTotal));
        html.append(Html.row("Average", downtimeHoursAverage));
        html.append(Html.row("Highest", downtimeHoursHighest));
        html.append("</dl>");
        return html.toString();
    }
}
