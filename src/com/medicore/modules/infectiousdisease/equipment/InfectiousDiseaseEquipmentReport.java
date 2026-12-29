package com.medicore.modules.infectiousdisease.equipment;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for equipment. */
public record InfectiousDiseaseEquipmentReport(
        int count,
        Map<String, Long> purchasedOnByMonth,
        BigDecimal costTotal,
        BigDecimal costAverage,
        BigDecimal costHighest,
        Map<String, Long> conditionCounts,
        BigDecimal warrantyMonthsTotal,
        BigDecimal warrantyMonthsAverage,
        BigDecimal warrantyMonthsHighest) {

    public static InfectiousDiseaseEquipmentReport of(List<InfectiousDiseaseEquipment> rows) {
        Map<String, Long> purchasedOnByMonth = new TreeMap<>();
        for (InfectiousDiseaseEquipment row : rows) {
            purchasedOnByMonth.merge(row.purchasedOn().substring(0, 7), 1L, Long::sum);
        }
        BigDecimal costTotal = BigDecimal.ZERO;
        BigDecimal costHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseEquipment row : rows) {
            BigDecimal value = Validate.amount(row.cost());
            costTotal = costTotal.add(value);
            costHighest = costHighest.max(value);
        }
        BigDecimal costAverage = average(costTotal, rows.size());
        Map<String, Long> conditionCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseEquipmentService.CONDITION_OPTIONS) {
            conditionCounts.put(option, 0L);
        }
        for (InfectiousDiseaseEquipment row : rows) {
            conditionCounts.merge(row.condition(), 1L, Long::sum);
        }
        BigDecimal warrantyMonthsTotal = BigDecimal.ZERO;
        BigDecimal warrantyMonthsHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseEquipment row : rows) {
            BigDecimal value = Validate.amount(row.warrantyMonths());
            warrantyMonthsTotal = warrantyMonthsTotal.add(value);
            warrantyMonthsHighest = warrantyMonthsHighest.max(value);
        }
        BigDecimal warrantyMonthsAverage = average(warrantyMonthsTotal, rows.size());
        return new InfectiousDiseaseEquipmentReport(
                rows.size(),
                purchasedOnByMonth,
                costTotal,
                costAverage,
                costHighest,
                conditionCounts,
                warrantyMonthsTotal,
                warrantyMonthsAverage,
                warrantyMonthsHighest);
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
        html.append("<h1>Equipment report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Purchased on by month",
                purchasedOnByMonth));
        html.append("<h2>Cost</h2><dl class=\"card\">");
        html.append(Html.row("Total", costTotal));
        html.append(Html.row("Average", costAverage));
        html.append(Html.row("Highest", costHighest));
        html.append("</dl>");
        html.append(table("Condition",
                conditionCounts));
        html.append("<h2>Warranty months</h2><dl class=\"card\">");
        html.append(Html.row("Total", warrantyMonthsTotal));
        html.append(Html.row("Average", warrantyMonthsAverage));
        html.append(Html.row("Highest", warrantyMonthsHighest));
        html.append("</dl>");
        return html.toString();
    }
}
