package com.medicore.modules.infectiousdisease.admission;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for admissions. */
public record InfectiousDiseaseAdmissionReport(
        int count,
        Map<String, Long> admittedOnByMonth,
        BigDecimal bedNumberTotal,
        BigDecimal bedNumberAverage,
        BigDecimal bedNumberHighest,
        Map<String, Long> priorityCounts,
        BigDecimal depositTotal,
        BigDecimal depositAverage,
        BigDecimal depositHighest) {

    public static InfectiousDiseaseAdmissionReport of(List<InfectiousDiseaseAdmission> rows) {
        Map<String, Long> admittedOnByMonth = new TreeMap<>();
        for (InfectiousDiseaseAdmission row : rows) {
            admittedOnByMonth.merge(row.admittedOn().substring(0, 7), 1L, Long::sum);
        }
        BigDecimal bedNumberTotal = BigDecimal.ZERO;
        BigDecimal bedNumberHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseAdmission row : rows) {
            BigDecimal value = Validate.amount(row.bedNumber());
            bedNumberTotal = bedNumberTotal.add(value);
            bedNumberHighest = bedNumberHighest.max(value);
        }
        BigDecimal bedNumberAverage = average(bedNumberTotal, rows.size());
        Map<String, Long> priorityCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseAdmissionService.PRIORITY_OPTIONS) {
            priorityCounts.put(option, 0L);
        }
        for (InfectiousDiseaseAdmission row : rows) {
            priorityCounts.merge(row.priority(), 1L, Long::sum);
        }
        BigDecimal depositTotal = BigDecimal.ZERO;
        BigDecimal depositHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseAdmission row : rows) {
            BigDecimal value = Validate.amount(row.deposit());
            depositTotal = depositTotal.add(value);
            depositHighest = depositHighest.max(value);
        }
        BigDecimal depositAverage = average(depositTotal, rows.size());
        return new InfectiousDiseaseAdmissionReport(
                rows.size(),
                admittedOnByMonth,
                bedNumberTotal,
                bedNumberAverage,
                bedNumberHighest,
                priorityCounts,
                depositTotal,
                depositAverage,
                depositHighest);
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
        html.append("<h1>Admissions report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Admitted on by month",
                admittedOnByMonth));
        html.append("<h2>Bed number</h2><dl class=\"card\">");
        html.append(Html.row("Total", bedNumberTotal));
        html.append(Html.row("Average", bedNumberAverage));
        html.append(Html.row("Highest", bedNumberHighest));
        html.append("</dl>");
        html.append(table("Priority",
                priorityCounts));
        html.append("<h2>Deposit</h2><dl class=\"card\">");
        html.append(Html.row("Total", depositTotal));
        html.append(Html.row("Average", depositAverage));
        html.append(Html.row("Highest", depositHighest));
        html.append("</dl>");
        return html.toString();
    }
}
