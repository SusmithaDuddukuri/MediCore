package com.medicore.modules.infectiousdisease.laborder;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for lab orders. */
public record InfectiousDiseaseLabOrderReport(
        int count,
        Map<String, Long> orderedOnByMonth,
        Map<String, Long> sampleCounts,
        BigDecimal priceTotal,
        BigDecimal priceAverage,
        BigDecimal priceHighest,
        BigDecimal turnaroundHoursTotal,
        BigDecimal turnaroundHoursAverage,
        BigDecimal turnaroundHoursHighest) {

    public static InfectiousDiseaseLabOrderReport of(List<InfectiousDiseaseLabOrder> rows) {
        Map<String, Long> orderedOnByMonth = new TreeMap<>();
        for (InfectiousDiseaseLabOrder row : rows) {
            orderedOnByMonth.merge(row.orderedOn().substring(0, 7), 1L, Long::sum);
        }
        Map<String, Long> sampleCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseLabOrderService.SAMPLE_OPTIONS) {
            sampleCounts.put(option, 0L);
        }
        for (InfectiousDiseaseLabOrder row : rows) {
            sampleCounts.merge(row.sample(), 1L, Long::sum);
        }
        BigDecimal priceTotal = BigDecimal.ZERO;
        BigDecimal priceHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseLabOrder row : rows) {
            BigDecimal value = Validate.amount(row.price());
            priceTotal = priceTotal.add(value);
            priceHighest = priceHighest.max(value);
        }
        BigDecimal priceAverage = average(priceTotal, rows.size());
        BigDecimal turnaroundHoursTotal = BigDecimal.ZERO;
        BigDecimal turnaroundHoursHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseLabOrder row : rows) {
            BigDecimal value = Validate.amount(row.turnaroundHours());
            turnaroundHoursTotal = turnaroundHoursTotal.add(value);
            turnaroundHoursHighest = turnaroundHoursHighest.max(value);
        }
        BigDecimal turnaroundHoursAverage = average(turnaroundHoursTotal, rows.size());
        return new InfectiousDiseaseLabOrderReport(
                rows.size(),
                orderedOnByMonth,
                sampleCounts,
                priceTotal,
                priceAverage,
                priceHighest,
                turnaroundHoursTotal,
                turnaroundHoursAverage,
                turnaroundHoursHighest);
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
        html.append("<h1>Lab orders report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Ordered on by month",
                orderedOnByMonth));
        html.append(table("Sample",
                sampleCounts));
        html.append("<h2>Price</h2><dl class=\"card\">");
        html.append(Html.row("Total", priceTotal));
        html.append(Html.row("Average", priceAverage));
        html.append(Html.row("Highest", priceHighest));
        html.append("</dl>");
        html.append("<h2>Turnaround hours</h2><dl class=\"card\">");
        html.append(Html.row("Total", turnaroundHoursTotal));
        html.append(Html.row("Average", turnaroundHoursAverage));
        html.append(Html.row("Highest", turnaroundHoursHighest));
        html.append("</dl>");
        return html.toString();
    }
}
