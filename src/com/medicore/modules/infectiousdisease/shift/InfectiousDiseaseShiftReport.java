package com.medicore.modules.infectiousdisease.shift;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for staff roster. */
public record InfectiousDiseaseShiftReport(
        int count,
        Map<String, Long> roleCounts,
        Map<String, Long> shiftDateByMonth,
        Map<String, Long> shiftCounts,
        BigDecimal hoursTotal,
        BigDecimal hoursAverage,
        BigDecimal hoursHighest) {

    public static InfectiousDiseaseShiftReport of(List<InfectiousDiseaseShift> rows) {
        Map<String, Long> roleCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseShiftService.ROLE_OPTIONS) {
            roleCounts.put(option, 0L);
        }
        for (InfectiousDiseaseShift row : rows) {
            roleCounts.merge(row.role(), 1L, Long::sum);
        }
        Map<String, Long> shiftDateByMonth = new TreeMap<>();
        for (InfectiousDiseaseShift row : rows) {
            shiftDateByMonth.merge(row.shiftDate().substring(0, 7), 1L, Long::sum);
        }
        Map<String, Long> shiftCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseShiftService.SHIFT_OPTIONS) {
            shiftCounts.put(option, 0L);
        }
        for (InfectiousDiseaseShift row : rows) {
            shiftCounts.merge(row.shift(), 1L, Long::sum);
        }
        BigDecimal hoursTotal = BigDecimal.ZERO;
        BigDecimal hoursHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseShift row : rows) {
            BigDecimal value = Validate.amount(row.hours());
            hoursTotal = hoursTotal.add(value);
            hoursHighest = hoursHighest.max(value);
        }
        BigDecimal hoursAverage = average(hoursTotal, rows.size());
        return new InfectiousDiseaseShiftReport(
                rows.size(),
                roleCounts,
                shiftDateByMonth,
                shiftCounts,
                hoursTotal,
                hoursAverage,
                hoursHighest);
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
        html.append("<h1>Staff roster report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Role",
                roleCounts));
        html.append(table("Shift date by month",
                shiftDateByMonth));
        html.append(table("Shift",
                shiftCounts));
        html.append("<h2>Hours</h2><dl class=\"card\">");
        html.append(Html.row("Total", hoursTotal));
        html.append(Html.row("Average", hoursAverage));
        html.append(Html.row("Highest", hoursHighest));
        html.append("</dl>");
        return html.toString();
    }
}
