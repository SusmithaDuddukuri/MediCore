package com.medicore.modules.infectiousdisease.procedure;

import com.medicore.web.Json;

import java.util.LinkedHashMap;
import java.util.Map;

/** One entry of the procedures register. */
public record InfectiousDiseaseProcedure(
        long id,
        String patientName,
        String procedureName,
        String scheduledOn,
        String surgeon,
        String theatre,
        String estimate,
        String consent,
        String notes) {

    /** Cells in the order they are stored on disk. */
    public String[] encode() {
        return new String[]{
                Long.toString(id),
                patientName,
                procedureName,
                scheduledOn,
                surgeon,
                theatre,
                estimate,
                consent,
                notes};
    }

    public static InfectiousDiseaseProcedure decode(String[] cells) {
        return new InfectiousDiseaseProcedure(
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

    public static InfectiousDiseaseProcedure fromForm(long id, Map<String, String> form) {
        return new InfectiousDiseaseProcedure(
                id,
                form.getOrDefault("patientName", "").trim(),
                form.getOrDefault("procedureName", "").trim(),
                form.getOrDefault("scheduledOn", "").trim(),
                form.getOrDefault("surgeon", "").trim(),
                form.getOrDefault("theatre", "").trim(),
                form.getOrDefault("estimate", "").trim(),
                form.getOrDefault("consent", "").trim(),
                form.getOrDefault("notes", "").trim());
    }

    public String toJson() {
        StringBuilder json = new StringBuilder("{");
        json.append("\"id\":").append(id);
        json.append(",\"patientName\":")
                .append(Json.quote(patientName));
        json.append(",\"procedureName\":")
                .append(Json.quote(procedureName));
        json.append(",\"scheduledOn\":")
                .append(Json.quote(scheduledOn));
        json.append(",\"surgeon\":")
                .append(Json.quote(surgeon));
        json.append(",\"theatre\":")
                .append(Json.quote(theatre));
        json.append(",\"estimate\":")
                .append(Json.quote(estimate));
        json.append(",\"consent\":")
                .append(Json.quote(consent));
        json.append(",\"notes\":")
                .append(Json.quote(notes));
        return json.append('}').toString();
    }

    public Map<String, String> toForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("patientName", patientName);
        form.put("procedureName", procedureName);
        form.put("scheduledOn", scheduledOn);
        form.put("surgeon", surgeon);
        form.put("theatre", theatre);
        form.put("estimate", estimate);
        form.put("consent", consent);
        form.put("notes", notes);
        return form;
    }
}
