package com.medicore.modules.infectiousdisease.feedback;

import com.medicore.data.Validate;
import com.medicore.web.Html;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Totals and breakdowns for patient feedback. */
public record InfectiousDiseaseFeedbackReport(
        int count,
        Map<String, Long> receivedOnByMonth,
        BigDecimal ratingTotal,
        BigDecimal ratingAverage,
        BigDecimal ratingHighest,
        Map<String, Long> channelCounts) {

    public static InfectiousDiseaseFeedbackReport of(List<InfectiousDiseaseFeedback> rows) {
        Map<String, Long> receivedOnByMonth = new TreeMap<>();
        for (InfectiousDiseaseFeedback row : rows) {
            receivedOnByMonth.merge(row.receivedOn().substring(0, 7), 1L, Long::sum);
        }
        BigDecimal ratingTotal = BigDecimal.ZERO;
        BigDecimal ratingHighest = BigDecimal.ZERO;
        for (InfectiousDiseaseFeedback row : rows) {
            BigDecimal value = Validate.amount(row.rating());
            ratingTotal = ratingTotal.add(value);
            ratingHighest = ratingHighest.max(value);
        }
        BigDecimal ratingAverage = average(ratingTotal, rows.size());
        Map<String, Long> channelCounts = new LinkedHashMap<>();
        for (String option : InfectiousDiseaseFeedbackService.CHANNEL_OPTIONS) {
            channelCounts.put(option, 0L);
        }
        for (InfectiousDiseaseFeedback row : rows) {
            channelCounts.merge(row.channel(), 1L, Long::sum);
        }
        return new InfectiousDiseaseFeedbackReport(
                rows.size(),
                receivedOnByMonth,
                ratingTotal,
                ratingAverage,
                ratingHighest,
                channelCounts);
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
        html.append("<h1>Patient feedback report</h1>");
        html.append("<p>Total entries: <strong>").append(count).append("</strong></p>");
        html.append(table("Received on by month",
                receivedOnByMonth));
        html.append("<h2>Rating 1 to 5</h2><dl class=\"card\">");
        html.append(Html.row("Total", ratingTotal));
        html.append(Html.row("Average", ratingAverage));
        html.append(Html.row("Highest", ratingHighest));
        html.append("</dl>");
        html.append(table("Channel",
                channelCounts));
        return html.toString();
    }
}
