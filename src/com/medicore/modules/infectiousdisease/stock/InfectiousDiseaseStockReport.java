package com.medicore.modules.infectiousdisease.stock;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for inventory. */
public record InfectiousDiseaseStockReport(
        int count,
        BigDecimal quantityTotal,
        BigDecimal quantityAverage,
        BigDecimal quantityHighest,
        BigDecimal reorderLevelTotal,
        BigDecimal reorderLevelAverage,
        BigDecimal reorderLevelHighest,
        BigDecimal unitPriceTotal,
        BigDecimal unitPriceAverage,
        BigDecimal unitPriceHighest,
        Map<String, Long> expiresOnByMonth) {

    public static InfectiousDiseaseStockReport of(List<InfectiousDiseaseStock> rows) {
        BigDecimal quantityTotal = BigDecimal.ZERO;
        BigDecimal quantityHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseStock row : rows) {
            BigDecimal value = Validate.amount(row.quantity());
            quantityTotal = quantityTotal.add(value);
            quantityHighest = quantityHighest.max(value);
        }
        BigDecimal quantityAverage = average(quantityTotal, rows.size());
        BigDecimal reorderLevelTotal = BigDecimal.ZERO;
        BigDecimal reorderLevelHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseStock row : rows) {
            BigDecimal value = Validate.amount(row.reorderLevel());
            reorderLevelTotal = reorderLevelTotal.add(value);
            reorderLevelHighest = reorderLevelHighest.max(value);
        }
        BigDecimal reorderLevelAverage = average(reorderLevelTotal, rows.size());
        BigDecimal unitPriceTotal = BigDecimal.ZERO;
        BigDecimal unitPriceHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseStock row : rows) {
            BigDecimal value = Validate.amount(row.unitPrice());
            unitPriceTotal = unitPriceTotal.add(value);
            unitPriceHighest = unitPriceHighest.max(value);
        }
        BigDecimal unitPriceAverage = average(unitPriceTotal, rows.size());
        Map<String, Long> expiresOnByMonth = new TreeMap<>();
        for (InfectiousDiseaseStock row : rows) {
            expiresOnByMonth.merge(row.expiresOn().substring(0, 7), 1L, Long::sum);
        }
        return new InfectiousDiseaseStockReport(
                rows.size(),
                quantityTotal,
                quantityAverage,
                quantityHighest,
                reorderLevelTotal,
                reorderLevelAverage,
                reorderLevelHighest,
                unitPriceTotal,
                unitPriceAverage,
                unitPriceHighest,
                expiresOnByMonth);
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
        html.append("<h1>Inventory report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append("<h2>Quantity</h2><dl class=\"card\">");
        html.append(Html.row("Total", quantityTotal));
        html.append(Html.row("Average", quantityAverage));
        html.append(Html.row("Highest", quantityHighest));
        html.append("</dl>");
        html.append("<h2>Reorder level</h2><dl class=\"card\">");
        html.append(Html.row("Total", reorderLevelTotal));
        html.append(Html.row("Average", reorderLevelAverage));
        html.append(Html.row("Highest", reorderLevelHighest));
        html.append("</dl>");
        html.append("<h2>Unit price</h2><dl class=\"card\">");
        html.append(Html.row("Total", unitPriceTotal));
        html.append(Html.row("Average", unitPriceAverage));
        html.append(Html.row("Highest", unitPriceHighest));
        html.append("</dl>");
        html.append(table("Expires on by month",
                expiresOnByMonth));
        return html.toString();
    }
}
