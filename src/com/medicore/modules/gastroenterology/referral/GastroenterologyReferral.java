package com.medicore.modules.gastroenterology.referral;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the referrals register. */
public record GastroenterologyReferral(
        long id,
        String patientName,
        String referredTo,
        String referredOn,
        String urgency,
        String referrer,
        String replyEmail,
        String contactPhone,
        String summary) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                patientName,
                referredTo,
                referredOn,
                urgency,
                referrer,
                replyEmail,
                contactPhone,
                summary};
    }

    public static GastroenterologyReferral decode(String[] cells) {
        return new GastroenterologyReferral(
                Long.parseLong(cells[0]),
                cells[1],
                cells[2],
                cells[3],
                cells[4],
                cells[5],
                cells[6],
                cells[7],
                cells[8]);
    }

    public static GastroenterologyReferral fromForm(long id, Map<String, String> form) {
        return new GastroenterologyReferral(
                id,
                form.getOrDefault("patientName", "").trim(),
                form.getOrDefault("referredTo", "").trim(),
                form.getOrDefault("referredOn", "").trim(),
                form.getOrDefault("urgency", "").trim(),
                form.getOrDefault("referrer", "").trim(),
                form.getOrDefault("replyEmail", "").trim(),
                form.getOrDefault("contactPhone", "").trim(),
                form.getOrDefault("summary", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"patientName\":")
                .append(Json.quote(patientName));
        json.append(",\"referredTo\":")
                .append(Json.quote(referredTo));
        json.append(",\"referredOn\":")
                .append(Json.quote(referredOn));
        json.append(",\"urgency\":")
                .append(Json.quote(urgency));
        json.append(",\"referrer\":")
                .append(Json.quote(referrer));
        json.append(",\"replyEmail\":")
                .append(Json.quote(replyEmail));
        json.append(",\"contactPhone\":")
                .append(Json.quote(contactPhone));
        json.append(",\"summary\":")
                .append(Json.quote(summary));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", patientName);
        form.put("referredTo", referredTo);
        form.put("referredOn", referredOn);
        form.put("urgency", urgency);
        form.put("referrer", referrer);
        form.put("replyEmail", replyEmail);
        form.put("contactPhone", contactPhone);
        form.put("summary", summary);
        return form;
    }
}
