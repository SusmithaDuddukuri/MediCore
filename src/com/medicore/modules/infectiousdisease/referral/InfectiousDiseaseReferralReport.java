package com.medicore.modules.infectiousdisease.referral;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for referrals. */
public record InfectiousDiseaseReferralReport(
        int count,
        Map<String, Long> referredOnByMonth,
        Map<String, Long> urgencyCounts) {

    public static InfectiousDiseaseReferralReport of(List<InfectiousDiseaseReferral> rows) {
        Map<String, Long> referredOnByMonth = new TreeMap<>();
        for (InfectiousDiseaseReferral row : rows) {
            referredOnByMonth.merge(row.referredOn().substring(0, 7), 1L, Long::sum);
        }
        Map<String, Long> urgencyCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseReferralService.URGENCY_OPTIONS) {
            urgencyCounts.put(option, 0L);
        }
        for (InfectiousDiseaseReferral row : rows) {
            urgencyCounts.merge(row.urgency(), 1L, Long::sum);
        }
        return new InfectiousDiseaseReferralReport(
                rows.size(),
                referredOnByMonth,
                urgencyCounts);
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
        html.append("<h1>Referrals report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Referred on by month",
                referredOnByMonth));
        html.append(table("Urgency",
                urgencyCounts));
        return html.toString();
    }
}
