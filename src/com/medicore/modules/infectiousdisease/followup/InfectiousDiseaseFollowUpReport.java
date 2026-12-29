package com.medicore.modules.infectiousdisease.followup;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for follow-ups. */
public record InfectiousDiseaseFollowUpReport(
        int count,
        Map<String, Long> dueOnByMonth,
        Map<String, Long> modeCounts,
        BigDecimal attemptsTotal,
        BigDecimal attemptsAverage,
        BigDecimal attemptsHighest) {

    public static InfectiousDiseaseFollowUpReport of(List<InfectiousDiseaseFollowUp> rows) {
        Map<String, Long> dueOnByMonth = new TreeMap<>();
        for (InfectiousDiseaseFollowUp row : rows) {
            dueOnByMonth.merge(row.dueOn().substring(0, 7), 1L, Long::sum);
        }
        Map<String, Long> modeCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseFollowUpService.MODE_OPTIONS) {
            modeCounts.put(option, 0L);
        }
        for (InfectiousDiseaseFollowUp row : rows) {
            modeCounts.merge(row.mode(), 1L, Long::sum);
        }
        BigDecimal attemptsTotal = BigDecimal.ZERO;
        BigDecimal attemptsHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseFollowUp row : rows) {
            BigDecimal value = Validate.amount(row.attempts());
            attemptsTotal = attemptsTotal.add(value);
            attemptsHighest = attemptsHighest.max(value);
        }
        BigDecimal attemptsAverage = average(attemptsTotal, rows.size());
        return new InfectiousDiseaseFollowUpReport(
                rows.size(),
                dueOnByMonth,
                modeCounts,
                attemptsTotal,
                attemptsAverage,
                attemptsHighest);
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
        html.append("<h1>Follow-ups report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Due on by month",
                dueOnByMonth));
        html.append(table("Mode",
                modeCounts));
        html.append("<h2>Contact attempts</h2><dl class=\"card\">");
        html.append(Html.row("Total", attemptsTotal));
        html.append(Html.row("Average", attemptsAverage));
        html.append(Html.row("Highest", attemptsHighest));
        html.append("</dl>");
        return html.toString();
    }
}
