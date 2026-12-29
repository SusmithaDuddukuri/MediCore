package com.medicore.modules.infectiousdisease.training;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for staff trainings. */
public record InfectiousDiseaseTrainingReport(
        int count,
        Map<String, Long> heldOnByMonth,
        BigDecimal seatsTotal,
        BigDecimal seatsAverage,
        BigDecimal seatsHighest,
        Map<String, Long> modeCounts,
        BigDecimal budgetTotal,
        BigDecimal budgetAverage,
        BigDecimal budgetHighest) {

    public static InfectiousDiseaseTrainingReport of(List<InfectiousDiseaseTraining> rows) {
        Map<String, Long> heldOnByMonth = new TreeMap<>();
        for (InfectiousDiseaseTraining row : rows) {
            heldOnByMonth.merge(row.heldOn().substring(0, 7), 1L, Long::sum);
        }
        BigDecimal seatsTotal = BigDecimal.ZERO;
        BigDecimal seatsHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseTraining row : rows) {
            BigDecimal value = Validate.amount(row.seats());
            seatsTotal = seatsTotal.add(value);
            seatsHighest = seatsHighest.max(value);
        }
        BigDecimal seatsAverage = average(seatsTotal, rows.size());
        Map<String, Long> modeCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseTrainingService.MODE_OPTIONS) {
            modeCounts.put(option, 0L);
        }
        for (InfectiousDiseaseTraining row : rows) {
            modeCounts.merge(row.mode(), 1L, Long::sum);
        }
        BigDecimal budgetTotal = BigDecimal.ZERO;
        BigDecimal budgetHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseTraining row : rows) {
            BigDecimal value = Validate.amount(row.budget());
            budgetTotal = budgetTotal.add(value);
            budgetHighest = budgetHighest.max(value);
        }
        BigDecimal budgetAverage = average(budgetTotal, rows.size());
        return new InfectiousDiseaseTrainingReport(
                rows.size(),
                heldOnByMonth,
                seatsTotal,
                seatsAverage,
                seatsHighest,
                modeCounts,
                budgetTotal,
                budgetAverage,
                budgetHighest);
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
        html.append("<h1>Staff trainings report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Held on by month",
                heldOnByMonth));
        html.append("<h2>Seats</h2><dl class=\"card\">");
        html.append(Html.row("Total", seatsTotal));
        html.append(Html.row("Average", seatsAverage));
        html.append(Html.row("Highest", seatsHighest));
        html.append("</dl>");
        html.append(table("Mode",
                modeCounts));
        html.append("<h2>Budget</h2><dl class=\"card\">");
        html.append(Html.row("Total", budgetTotal));
        html.append(Html.row("Average", budgetAverage));
        html.append(Html.row("Highest", budgetHighest));
        html.append("</dl>");
        return html.toString();
    }
}
