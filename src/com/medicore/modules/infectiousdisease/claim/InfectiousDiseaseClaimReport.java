package com.medicore.modules.infectiousdisease.claim;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for insurance claims. */
public record InfectiousDiseaseClaimReport(
        int count,
        Map<String, Long> filedOnByMonth,
        BigDecimal claimedTotal,
        BigDecimal claimedAverage,
        BigDecimal claimedHighest,
        BigDecimal approvedTotal,
        BigDecimal approvedAverage,
        BigDecimal approvedHighest,
        Map<String, Long> stageCounts) {

    public static InfectiousDiseaseClaimReport of(List<InfectiousDiseaseClaim> rows) {
        Map<String, Long> filedOnByMonth = new TreeMap<>();
        for (InfectiousDiseaseClaim row : rows) {
            filedOnByMonth.merge(row.filedOn().substring(0, 7), 1L, Long::sum);
        }
        BigDecimal claimedTotal = BigDecimal.ZERO;
        BigDecimal claimedHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseClaim row : rows) {
            BigDecimal value = Validate.amount(row.claimed());
            claimedTotal = claimedTotal.add(value);
            claimedHighest = claimedHighest.max(value);
        }
        BigDecimal claimedAverage = average(claimedTotal, rows.size());
        BigDecimal approvedTotal = BigDecimal.ZERO;
        BigDecimal approvedHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseClaim row : rows) {
            BigDecimal value = Validate.amount(row.approved());
            approvedTotal = approvedTotal.add(value);
            approvedHighest = approvedHighest.max(value);
        }
        BigDecimal approvedAverage = average(approvedTotal, rows.size());
        Map<String, Long> stageCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseClaimService.STAGE_OPTIONS) {
            stageCounts.put(option, 0L);
        }
        for (InfectiousDiseaseClaim row : rows) {
            stageCounts.merge(row.stage(), 1L, Long::sum);
        }
        return new InfectiousDiseaseClaimReport(
                rows.size(),
                filedOnByMonth,
                claimedTotal,
                claimedAverage,
                claimedHighest,
                approvedTotal,
                approvedAverage,
                approvedHighest,
                stageCounts);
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
        html.append("<h1>Insurance claims report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Filed on by month",
                filedOnByMonth));
        html.append("<h2>Claimed amount</h2><dl class=\"card\">");
        html.append(Html.row("Total", claimedTotal));
        html.append(Html.row("Average", claimedAverage));
        html.append(Html.row("Highest", claimedHighest));
        html.append("</dl>");
        html.append("<h2>Approved amount</h2><dl class=\"card\">");
        html.append(Html.row("Total", approvedTotal));
        html.append(Html.row("Average", approvedAverage));
        html.append(Html.row("Highest", approvedHighest));
        html.append("</dl>");
        html.append(table("Stage",
                stageCounts));
        return html.toString();
    }
}
