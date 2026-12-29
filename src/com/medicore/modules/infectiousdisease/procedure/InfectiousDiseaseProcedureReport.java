package com.medicore.modules.infectiousdisease.procedure;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for procedures. */
public record InfectiousDiseaseProcedureReport(
        int count,
        Map<String, Long> scheduledOnByMonth,
        BigDecimal theatreTotal,
        BigDecimal theatreAverage,
        BigDecimal theatreHighest,
        BigDecimal estimateTotal,
        BigDecimal estimateAverage,
        BigDecimal estimateHighest,
        Map<String, Long> consentCounts) {

    public static InfectiousDiseaseProcedureReport of(List<InfectiousDiseaseProcedure> rows) {
        Map<String, Long> scheduledOnByMonth = new TreeMap<>();
        for (InfectiousDiseaseProcedure row : rows) {
            scheduledOnByMonth.merge(row.scheduledOn().substring(0, 7), 1L, Long::sum);
        }
        BigDecimal theatreTotal = BigDecimal.ZERO;
        BigDecimal theatreHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseProcedure row : rows) {
            BigDecimal value = Validate.amount(row.theatre());
            theatreTotal = theatreTotal.add(value);
            theatreHighest = theatreHighest.max(value);
        }
        BigDecimal theatreAverage = average(theatreTotal, rows.size());
        BigDecimal estimateTotal = BigDecimal.ZERO;
        BigDecimal estimateHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseProcedure row : rows) {
            BigDecimal value = Validate.amount(row.estimate());
            estimateTotal = estimateTotal.add(value);
            estimateHighest = estimateHighest.max(value);
        }
        BigDecimal estimateAverage = average(estimateTotal, rows.size());
        Map<String, Long> consentCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseProcedureService.CONSENT_OPTIONS) {
            consentCounts.put(option, 0L);
        }
        for (InfectiousDiseaseProcedure row : rows) {
            consentCounts.merge(row.consent(), 1L, Long::sum);
        }
        return new InfectiousDiseaseProcedureReport(
                rows.size(),
                scheduledOnByMonth,
                theatreTotal,
                theatreAverage,
                theatreHighest,
                estimateTotal,
                estimateAverage,
                estimateHighest,
                consentCounts);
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
        html.append("<h1>Procedures report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Scheduled on by month",
                scheduledOnByMonth));
        html.append("<h2>Theatre number</h2><dl class=\"card\">");
        html.append(Html.row("Total", theatreTotal));
        html.append(Html.row("Average", theatreAverage));
        html.append(Html.row("Highest", theatreHighest));
        html.append("</dl>");
        html.append("<h2>Estimate</h2><dl class=\"card\">");
        html.append(Html.row("Total", estimateTotal));
        html.append(Html.row("Average", estimateAverage));
        html.append(Html.row("Highest", estimateHighest));
        html.append("</dl>");
        html.append(table("Consent",
                consentCounts));
        return html.toString();
    }
}
