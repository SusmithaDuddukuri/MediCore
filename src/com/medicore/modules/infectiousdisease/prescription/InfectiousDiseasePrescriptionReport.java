package com.medicore.modules.infectiousdisease.prescription;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for prescriptions. */
public record InfectiousDiseasePrescriptionReport(
        int count,
        BigDecimal timesPerDayTotal,
        BigDecimal timesPerDayAverage,
        BigDecimal timesPerDayHighest,
        BigDecimal daysTotal,
        BigDecimal daysAverage,
        BigDecimal daysHighest,
        Map<String, Long> startDateByMonth) {

    public static InfectiousDiseasePrescriptionReport of(List<InfectiousDiseasePrescription> rows) {
        BigDecimal timesPerDayTotal = BigDecimal.ZERO;
        BigDecimal timesPerDayHighest = BigDecimal.ZERO;
        for (InfectiousDiseasePrescription row : rows) {
            BigDecimal value = Validate.amount(row.timesPerDay());
            timesPerDayTotal = timesPerDayTotal.add(value);
            timesPerDayHighest = timesPerDayHighest.max(value);
        }
        BigDecimal timesPerDayAverage = average(timesPerDayTotal, rows.size());
        BigDecimal daysTotal = BigDecimal.ZERO;
        BigDecimal daysHighest = BigDecimal.ZERO;
        for (InfectiousDiseasePrescription row : rows) {
            BigDecimal value = Validate.amount(row.days());
            daysTotal = daysTotal.add(value);
            daysHighest = daysHighest.max(value);
        }
        BigDecimal daysAverage = average(daysTotal, rows.size());
        Map<String, Long> startDateByMonth = new TreeMap<>();
        for (InfectiousDiseasePrescription row : rows) {
            startDateByMonth.merge(row.startDate().substring(0, 7), 1L, Long::sum);
        }
        return new InfectiousDiseasePrescriptionReport(
                rows.size(),
                timesPerDayTotal,
                timesPerDayAverage,
                timesPerDayHighest,
                daysTotal,
                daysAverage,
                daysHighest,
                startDateByMonth);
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
        html.append("<h1>Prescriptions report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append("<h2>Times per day</h2><dl class=\"card\">");
        html.append(Html.row("Total", timesPerDayTotal));
        html.append(Html.row("Average", timesPerDayAverage));
        html.append(Html.row("Highest", timesPerDayHighest));
        html.append("</dl>");
        html.append("<h2>Days</h2><dl class=\"card\">");
        html.append(Html.row("Total", daysTotal));
        html.append(Html.row("Average", daysAverage));
        html.append(Html.row("Highest", daysHighest));
        html.append("</dl>");
        html.append(table("Start date by month",
                startDateByMonth));
        return html.toString();
    }
}
