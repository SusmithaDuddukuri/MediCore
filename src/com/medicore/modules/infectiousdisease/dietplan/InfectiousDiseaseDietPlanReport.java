package com.medicore.modules.infectiousdisease.dietplan;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for diet plans. */
public record InfectiousDiseaseDietPlanReport(
        int count,
        Map<String, Long> startDateByMonth,
        Map<String, Long> dietTypeCounts,
        BigDecimal mealsPerDayTotal,
        BigDecimal mealsPerDayAverage,
        BigDecimal mealsPerDayHighest,
        BigDecimal costPerDayTotal,
        BigDecimal costPerDayAverage,
        BigDecimal costPerDayHighest,
        BigDecimal daysTotal,
        BigDecimal daysAverage,
        BigDecimal daysHighest) {

    public static InfectiousDiseaseDietPlanReport of(List<InfectiousDiseaseDietPlan> rows) {
        Map<String, Long> startDateByMonth = new TreeMap<>();
        for (InfectiousDiseaseDietPlan row : rows) {
            startDateByMonth.merge(row.startDate().substring(0, 7), 1L, Long::sum);
        }
        Map<String, Long> dietTypeCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseDietPlanService.DIETTYPE_OPTIONS) {
            dietTypeCounts.put(option, 0L);
        }
        for (InfectiousDiseaseDietPlan row : rows) {
            dietTypeCounts.merge(row.dietType(), 1L, Long::sum);
        }
        BigDecimal mealsPerDayTotal = BigDecimal.ZERO;
        BigDecimal mealsPerDayHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseDietPlan row : rows) {
            BigDecimal value = Validate.amount(row.mealsPerDay());
            mealsPerDayTotal = mealsPerDayTotal.add(value);
            mealsPerDayHighest = mealsPerDayHighest.max(value);
        }
        BigDecimal mealsPerDayAverage = average(mealsPerDayTotal, rows.size());
        BigDecimal costPerDayTotal = BigDecimal.ZERO;
        BigDecimal costPerDayHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseDietPlan row : rows) {
            BigDecimal value = Validate.amount(row.costPerDay());
            costPerDayTotal = costPerDayTotal.add(value);
            costPerDayHighest = costPerDayHighest.max(value);
        }
        BigDecimal costPerDayAverage = average(costPerDayTotal, rows.size());
        BigDecimal daysTotal = BigDecimal.ZERO;
        BigDecimal daysHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseDietPlan row : rows) {
            BigDecimal value = Validate.amount(row.days());
            daysTotal = daysTotal.add(value);
            daysHighest = daysHighest.max(value);
        }
        BigDecimal daysAverage = average(daysTotal, rows.size());
        return new InfectiousDiseaseDietPlanReport(
                rows.size(),
                startDateByMonth,
                dietTypeCounts,
                mealsPerDayTotal,
                mealsPerDayAverage,
                mealsPerDayHighest,
                costPerDayTotal,
                costPerDayAverage,
                costPerDayHighest,
                daysTotal,
                daysAverage,
                daysHighest);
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
        html.append("<h1>Diet plans report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Start date by month",
                startDateByMonth));
        html.append(table("Diet type",
                dietTypeCounts));
        html.append("<h2>Meals per day</h2><dl class=\"card\">");
        html.append(Html.row("Total", mealsPerDayTotal));
        html.append(Html.row("Average", mealsPerDayAverage));
        html.append(Html.row("Highest", mealsPerDayHighest));
        html.append("</dl>");
        html.append("<h2>Cost per day</h2><dl class=\"card\">");
        html.append(Html.row("Total", costPerDayTotal));
        html.append(Html.row("Average", costPerDayAverage));
        html.append(Html.row("Highest", costPerDayHighest));
        html.append("</dl>");
        html.append("<h2>Days</h2><dl class=\"card\">");
        html.append(Html.row("Total", daysTotal));
        html.append(Html.row("Average", daysAverage));
        html.append(Html.row("Highest", daysHighest));
        html.append("</dl>");
        return html.toString();
    }
}
