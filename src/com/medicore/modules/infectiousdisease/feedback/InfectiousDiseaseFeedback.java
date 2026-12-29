package com.medicore.modules.infectiousdisease.feedback;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the patient feedback register. */
public record InfectiousDiseaseFeedback(
        long id,
        String patientName,
        String receivedOn,
        String rating,
        String channel,
        String phone,
        String email,
        String assignedTo,
        String comments) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                patientName,
                receivedOn,
                rating,
                channel,
                phone,
                email,
                assignedTo,
                comments};
    }

    public static InfectiousDiseaseFeedback decode(String[] cells) {
        return new InfectiousDiseaseFeedback(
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

    public static InfectiousDiseaseFeedback fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseFeedback(
                id,
                form.getOrDefault("patientName", "").trim(),
                form.getOrDefault("receivedOn", "").trim(),
                form.getOrDefault("rating", "").trim(),
                form.getOrDefault("channel", "").trim(),
                form.getOrDefault("phone", "").trim(),
                form.getOrDefault("email", "").trim(),
                form.getOrDefault("assignedTo", "").trim(),
                form.getOrDefault("comments", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"patientName\":")
                .append(Json.quote(patientName));
        json.append(",\"receivedOn\":")
                .append(Json.quote(receivedOn));
        json.append(",\"rating\":")
                .append(Json.quote(rating));
        json.append(",\"channel\":")
                .append(Json.quote(channel));
        json.append(",\"phone\":")
                .append(Json.quote(phone));
        json.append(",\"email\":")
                .append(Json.quote(email));
        json.append(",\"assignedTo\":")
                .append(Json.quote(assignedTo));
        json.append(",\"comments\":")
                .append(Json.quote(comments));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", patientName);
        form.put("receivedOn", receivedOn);
        form.put("rating", rating);
        form.put("channel", channel);
        form.put("phone", phone);
        form.put("email", email);
        form.put("assignedTo", assignedTo);
        form.put("comments", comments);
        return form;
    }
}
