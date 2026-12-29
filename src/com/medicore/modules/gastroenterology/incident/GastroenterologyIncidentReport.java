package com.medicore.modules.gastroenterology.incident;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for incident reports. */
public record GastroenterologyIncidentReport(
        int count,
        Map<String, Long> occurredOnByMonth,
        Map<String, Long> severityCounts,
        BigDecimal peopleInvolvedTotal,
        BigDecimal peopleInvolvedAverage,
        BigDecimal peopleInvolvedHighest) {

    public static GastroenterologyIncidentReport of(List<GastroenterologyIncident> rows) {
        Map<String, Long> occurredOnByMonth = new TreeMap<>();
        for (GastroenterologyIncident row : rows) {
            occurredOnByMonth.merge(row.occurredOn().substring(0, 7), 1L, Long::sum);
        }
        Map<String, Long> severityCounts = new LinkedHashMap<>();
        for (String option : GastroenterologyIncidentService.SEVERITY_OPTIONS) {
            severityCounts.put(option, 0L);
        }
        for (GastroenterologyIncident row : rows) {
            severityCounts.merge(row.severity(), 1L, Long::sum);
        }
        BigDecimal peopleInvolvedTotal = BigDecimal.ZERO;
        BigDecimal peopleInvolvedHighest = BigDecimal.ZERO;
        for (GastroenterologyIncident row : rows) {
            BigDecimal value = Validate.amount(row.peopleInvolved());
            peopleInvolvedTotal = peopleInvolvedTotal.add(value);
            peopleInvolvedHighest = peopleInvolvedHighest.max(value);
        }
        BigDecimal peopleInvolvedAverage = average(peopleInvolvedTotal, rows.size());
        return new GastroenterologyIncidentReport(
                rows.size(),
                occurredOnByMonth,
                severityCounts,
                peopleInvolvedTotal,
                peopleInvolvedAverage,
                peopleInvolvedHighest);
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
        html.append("<h1>Incident reports report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Occurred on by month",
                occurredOnByMonth));
        html.append(table("Severity",
                severityCounts));
        html.append("<h2>People involved</h2><dl class=\"card\">");
        html.append(Html.row("Total", peopleInvolvedTotal));
        html.append(Html.row("Average", peopleInvolvedAverage));
        html.append(Html.row("Highest", peopleInvolvedHighest));
        html.append("</dl>");
        return html.toString();
    }
}
