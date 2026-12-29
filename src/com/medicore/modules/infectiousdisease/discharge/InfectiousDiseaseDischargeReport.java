package com.medicore.modules.infectiousdisease.discharge;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for discharges. */
public record InfectiousDiseaseDischargeReport(
        int count,
        Map<String, Long> dischargedOnByMonth,
        Map<String, Long> outcomeCounts,
        BigDecimal followUpDaysTotal,
        BigDecimal followUpDaysAverage,
        BigDecimal followUpDaysHighest,
        BigDecimal finalAmountTotal,
        BigDecimal finalAmountAverage,
        BigDecimal finalAmountHighest) {

    public static InfectiousDiseaseDischargeReport of(List<InfectiousDiseaseDischarge> rows) {
        Map<String, Long> dischargedOnByMonth = new TreeMap<>();
        for (InfectiousDiseaseDischarge row : rows) {
            dischargedOnByMonth.merge(row.dischargedOn().substring(0, 7), 1L, Long::sum);
        }
        Map<String, Long> outcomeCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseDischargeService.OUTCOME_OPTIONS) {
            outcomeCounts.put(option, 0L);
        }
        for (InfectiousDiseaseDischarge row : rows) {
            outcomeCounts.merge(row.outcome(), 1L, Long::sum);
        }
        BigDecimal followUpDaysTotal = BigDecimal.ZERO;
        BigDecimal followUpDaysHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseDischarge row : rows) {
            BigDecimal value = Validate.amount(row.followUpDays());
            followUpDaysTotal = followUpDaysTotal.add(value);
            followUpDaysHighest = followUpDaysHighest.max(value);
        }
        BigDecimal followUpDaysAverage = average(followUpDaysTotal, rows.size());
        BigDecimal finalAmountTotal = BigDecimal.ZERO;
        BigDecimal finalAmountHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseDischarge row : rows) {
            BigDecimal value = Validate.amount(row.finalAmount());
            finalAmountTotal = finalAmountTotal.add(value);
            finalAmountHighest = finalAmountHighest.max(value);
        }
        BigDecimal finalAmountAverage = average(finalAmountTotal, rows.size());
        return new InfectiousDiseaseDischargeReport(
                rows.size(),
                dischargedOnByMonth,
                outcomeCounts,
                followUpDaysTotal,
                followUpDaysAverage,
                followUpDaysHighest,
                finalAmountTotal,
                finalAmountAverage,
                finalAmountHighest);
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
        html.append("<h1>Discharges report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Discharged on by month",
                dischargedOnByMonth));
        html.append(table("Outcome",
                outcomeCounts));
        html.append("<h2>Follow-up in days</h2><dl class=\"card\">");
        html.append(Html.row("Total", followUpDaysTotal));
        html.append(Html.row("Average", followUpDaysAverage));
        html.append(Html.row("Highest", followUpDaysHighest));
        html.append("</dl>");
        html.append("<h2>Final amount</h2><dl class=\"card\">");
        html.append(Html.row("Total", finalAmountTotal));
        html.append(Html.row("Average", finalAmountAverage));
        html.append(Html.row("Highest", finalAmountHighest));
        html.append("</dl>");
        return html.toString();
    }
}
