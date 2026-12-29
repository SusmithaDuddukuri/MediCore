package com.medicore.modules.infectiousdisease.vitalsign;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for vital signs. */
public record InfectiousDiseaseVitalSignReport(
        int count,
        Map<String, Long> recordedOnByMonth,
        BigDecimal pulseTotal,
        BigDecimal pulseAverage,
        BigDecimal pulseHighest,
        BigDecimal systolicTotal,
        BigDecimal systolicAverage,
        BigDecimal systolicHighest,
        BigDecimal diastolicTotal,
        BigDecimal diastolicAverage,
        BigDecimal diastolicHighest,
        BigDecimal oxygenTotal,
        BigDecimal oxygenAverage,
        BigDecimal oxygenHighest) {

    public static InfectiousDiseaseVitalSignReport of(List<InfectiousDiseaseVitalSign> rows) {
        Map<String, Long> recordedOnByMonth = new TreeMap<>();
        for (InfectiousDiseaseVitalSign row : rows) {
            recordedOnByMonth.merge(row.recordedOn().substring(0, 7), 1L, Long::sum);
        }
        BigDecimal pulseTotal = BigDecimal.ZERO;
        BigDecimal pulseHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseVitalSign row : rows) {
            BigDecimal value = Validate.amount(row.pulse());
            pulseTotal = pulseTotal.add(value);
            pulseHighest = pulseHighest.max(value);
        }
        BigDecimal pulseAverage = average(pulseTotal, rows.size());
        BigDecimal systolicTotal = BigDecimal.ZERO;
        BigDecimal systolicHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseVitalSign row : rows) {
            BigDecimal value = Validate.amount(row.systolic());
            systolicTotal = systolicTotal.add(value);
            systolicHighest = systolicHighest.max(value);
        }
        BigDecimal systolicAverage = average(systolicTotal, rows.size());
        BigDecimal diastolicTotal = BigDecimal.ZERO;
        BigDecimal diastolicHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseVitalSign row : rows) {
            BigDecimal value = Validate.amount(row.diastolic());
            diastolicTotal = diastolicTotal.add(value);
            diastolicHighest = diastolicHighest.max(value);
        }
        BigDecimal diastolicAverage = average(diastolicTotal, rows.size());
        BigDecimal oxygenTotal = BigDecimal.ZERO;
        BigDecimal oxygenHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseVitalSign row : rows) {
            BigDecimal value = Validate.amount(row.oxygen());
            oxygenTotal = oxygenTotal.add(value);
            oxygenHighest = oxygenHighest.max(value);
        }
        BigDecimal oxygenAverage = average(oxygenTotal, rows.size());
        return new InfectiousDiseaseVitalSignReport(
                rows.size(),
                recordedOnByMonth,
                pulseTotal,
                pulseAverage,
                pulseHighest,
                systolicTotal,
                systolicAverage,
                systolicHighest,
                diastolicTotal,
                diastolicAverage,
                diastolicHighest,
                oxygenTotal,
                oxygenAverage,
                oxygenHighest);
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
        html.append("<h1>Vital signs report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Recorded on by month",
                recordedOnByMonth));
        html.append("<h2>Pulse</h2><dl class=\"card\">");
        html.append(Html.row("Total", pulseTotal));
        html.append(Html.row("Average", pulseAverage));
        html.append(Html.row("Highest", pulseHighest));
        html.append("</dl>");
        html.append("<h2>Systolic pressure</h2><dl class=\"card\">");
        html.append(Html.row("Total", systolicTotal));
        html.append(Html.row("Average", systolicAverage));
        html.append(Html.row("Highest", systolicHighest));
        html.append("</dl>");
        html.append("<h2>Diastolic pressure</h2><dl class=\"card\">");
        html.append(Html.row("Total", diastolicTotal));
        html.append(Html.row("Average", diastolicAverage));
        html.append(Html.row("Highest", diastolicHighest));
        html.append("</dl>");
        html.append("<h2>Oxygen percent</h2><dl class=\"card\">");
        html.append(Html.row("Total", oxygenTotal));
        html.append(Html.row("Average", oxygenAverage));
        html.append(Html.row("Highest", oxygenHighest));
        html.append("</dl>");
        return html.toString();
    }
}
